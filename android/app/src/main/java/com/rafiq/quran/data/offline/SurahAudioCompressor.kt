package com.rafiq.quran.data.offline

import android.media.AudioFormat
import android.media.MediaCodec
import android.media.MediaCodecInfo
import android.media.MediaExtractor
import android.media.MediaFormat
import android.media.MediaMuxer
import java.io.File
import java.nio.ByteBuffer
import java.nio.ByteOrder

sealed interface CompressionResult {
    data class Compressed(val outputFile: File, val savedBytes: Long) : CompressionResult
    data object AlreadyCompact : CompressionResult
    data class Failed(val reason: String) : CompressionResult
}

/**
 * ضاغط الصوت المحلي لسور القرآن الكريم:
 * يحول تلاوات MP3 عالية الحجم (128-192 kbps ستيريو) إلى صيغة AAC-LC أحادية القناة (Mono 48 kbps M4A)
 * عبر محرك MediaCodec المدمج في أندرويد دون التأثير الملحوظ على صفاء الصوت البشري،
 * مما يوفر 55% إلى 65% من مساحة التخزين.
 */
object SurahAudioCompressor {

    private const val TARGET_BITRATE = 48_000
    private const val COMPACT_BITRATE_THRESHOLD = 68_000L
    private const val CODEC_TIMEOUT_US = 10_000L

    fun compressMp3ToMonoAac(sourceFile: File, targetM4aFile: File): CompressionResult {
        if (!sourceFile.exists() || sourceFile.length() <= 4_096L) {
            return CompressionResult.Failed("الملف الأصلي غير صالح")
        }

        val tempOut = File(targetM4aFile.parentFile, "${targetM4aFile.name}.compress.tmp")
        if (tempOut.exists()) tempOut.delete()

        val extractor = MediaExtractor()
        var decoder: MediaCodec? = null
        var encoder: MediaCodec? = null
        var muxer: MediaMuxer? = null
        var muxerStarted = false

        try {
            extractor.setDataSource(sourceFile.absolutePath)
            var audioTrackIndex = -1
            var inputFormat: MediaFormat? = null

            for (i in 0 until extractor.trackCount) {
                val fmt = extractor.getTrackFormat(i)
                val mime = fmt.getString(MediaFormat.KEY_MIME) ?: continue
                if (mime.startsWith("audio/")) {
                    audioTrackIndex = i
                    inputFormat = fmt
                    break
                }
            }

            if (audioTrackIndex < 0 || inputFormat == null) {
                return CompressionResult.Failed("لا يوجد مسار صوتي داخل الملف")
            }

            val inputMime = inputFormat.getString(MediaFormat.KEY_MIME)
                ?: return CompressionResult.Failed("صيغة الصوت غير مدعومة")

            val durationUs = if (inputFormat.containsKey(MediaFormat.KEY_DURATION)) {
                inputFormat.getLong(MediaFormat.KEY_DURATION)
            } else {
                0L
            }
            val declaredBitrate = if (inputFormat.containsKey(MediaFormat.KEY_BIT_RATE)) {
                inputFormat.getInteger(MediaFormat.KEY_BIT_RATE).toLong()
            } else {
                0L
            }
            val estimatedBitrate = if (durationUs > 1_000_000L) {
                (sourceFile.length() * 8_000_000L) / durationUs
            } else {
                declaredBitrate
            }
            if (estimatedBitrate in 1L..COMPACT_BITRATE_THRESHOLD) {
                return CompressionResult.AlreadyCompact
            }

            extractor.selectTrack(audioTrackIndex)

            decoder = MediaCodec.createDecoderByType(inputMime).apply {
                configure(inputFormat, null, null, 0)
                start()
            }

            var pcmSampleRate = if (inputFormat.containsKey(MediaFormat.KEY_SAMPLE_RATE)) {
                inputFormat.getInteger(MediaFormat.KEY_SAMPLE_RATE)
            } else {
                44_100
            }
            var pcmChannels = if (inputFormat.containsKey(MediaFormat.KEY_CHANNEL_COUNT)) {
                inputFormat.getInteger(MediaFormat.KEY_CHANNEL_COUNT).coerceAtLeast(1)
            } else {
                2
            }

            var muxerTrackIndex = -1
            var extractorDone = false
            var decoderDone = false
            var encoderDone = false
            var totalMonoSamples = 0L

            val decInfo = MediaCodec.BufferInfo()
            val encInfo = MediaCodec.BufferInfo()

            fun ensureEncoderAndMuxerStarted(): MediaCodec {
                encoder?.let { return it }
                val outFmt = MediaFormat.createAudioFormat(
                    MediaFormat.MIMETYPE_AUDIO_AAC,
                    pcmSampleRate,
                    1
                ).apply {
                    setInteger(
                        MediaFormat.KEY_AAC_PROFILE,
                        MediaCodecInfo.CodecProfileLevel.AACObjectLC
                    )
                    setInteger(MediaFormat.KEY_BIT_RATE, TARGET_BITRATE)
                    setInteger(MediaFormat.KEY_MAX_INPUT_SIZE, 32_768)
                }
                val newEncoder = MediaCodec.createEncoderByType(MediaFormat.MIMETYPE_AUDIO_AAC).apply {
                    configure(outFmt, null, null, MediaCodec.CONFIGURE_FLAG_ENCODE)
                    start()
                }
                encoder = newEncoder
                muxer = MediaMuxer(tempOut.absolutePath, MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4)
                return newEncoder
            }

            fun drainEncoder(enc: MediaCodec) {
                while (true) {
                    val outIdx = enc.dequeueOutputBuffer(encInfo, 0L)
                    when {
                        outIdx == MediaCodec.INFO_TRY_AGAIN_LATER -> break
                        outIdx == MediaCodec.INFO_OUTPUT_FORMAT_CHANGED -> {
                            val mx = muxer ?: break
                            if (!muxerStarted) {
                                muxerTrackIndex = mx.addTrack(enc.outputFormat)
                                mx.start()
                                muxerStarted = true
                            }
                        }
                        outIdx >= 0 -> {
                            val outBuf = enc.getOutputBuffer(outIdx)
                            if (outBuf != null &&
                                encInfo.size > 0 &&
                                (encInfo.flags and MediaCodec.BUFFER_FLAG_CODEC_CONFIG) == 0 &&
                                muxerStarted &&
                                muxerTrackIndex >= 0
                            ) {
                                outBuf.position(encInfo.offset)
                                outBuf.limit(encInfo.offset + encInfo.size)
                                muxer?.writeSampleData(muxerTrackIndex, outBuf, encInfo)
                            }
                            val eos = (encInfo.flags and MediaCodec.BUFFER_FLAG_END_OF_STREAM) != 0
                            enc.releaseOutputBuffer(outIdx, false)
                            if (eos) {
                                encoderDone = true
                                break
                            }
                        }
                    }
                }
            }

            fun feedMonoPcmToEncoder(enc: MediaCodec, monoBytes: ByteArray, length: Int) {
                var offset = 0
                while (offset < length) {
                    val inIdx = enc.dequeueInputBuffer(CODEC_TIMEOUT_US)
                    if (inIdx < 0) {
                        drainEncoder(enc)
                        continue
                    }
                    val inBuf = enc.getInputBuffer(inIdx) ?: continue
                    inBuf.clear()
                    val chunkSize = minOf(inBuf.remaining(), length - offset)
                    inBuf.put(monoBytes, offset, chunkSize)
                    val ptsUs = (totalMonoSamples * 1_000_000L) / pcmSampleRate
                    totalMonoSamples += (chunkSize / 2).toLong()
                    enc.queueInputBuffer(inIdx, 0, chunkSize, ptsUs, 0)
                    offset += chunkSize
                    drainEncoder(enc)
                }
            }

            var monoScratch = ByteArray(16_384)

            while (!encoderDone) {
                if (!extractorDone) {
                    val decInIdx = decoder.dequeueInputBuffer(CODEC_TIMEOUT_US)
                    if (decInIdx >= 0) {
                        val decInBuf = decoder.getInputBuffer(decInIdx)
                        if (decInBuf != null) {
                            val sampleSize = extractor.readSampleData(decInBuf, 0)
                            if (sampleSize < 0) {
                                decoder.queueInputBuffer(
                                    decInIdx,
                                    0,
                                    0,
                                    0L,
                                    MediaCodec.BUFFER_FLAG_END_OF_STREAM
                                )
                                extractorDone = true
                            } else {
                                val pts = extractor.sampleTime.coerceAtLeast(0L)
                                decoder.queueInputBuffer(decInIdx, 0, sampleSize, pts, 0)
                                extractor.advance()
                            }
                        }
                    }
                }

                if (!decoderDone) {
                    val decOutIdx = decoder.dequeueOutputBuffer(decInfo, CODEC_TIMEOUT_US)
                    when {
                        decOutIdx == MediaCodec.INFO_OUTPUT_FORMAT_CHANGED -> {
                            val newFmt = decoder.outputFormat
                            if (newFmt.containsKey(MediaFormat.KEY_SAMPLE_RATE)) {
                                pcmSampleRate = newFmt.getInteger(MediaFormat.KEY_SAMPLE_RATE)
                            }
                            if (newFmt.containsKey(MediaFormat.KEY_CHANNEL_COUNT)) {
                                pcmChannels = newFmt.getInteger(MediaFormat.KEY_CHANNEL_COUNT).coerceAtLeast(1)
                            }
                        }
                        decOutIdx >= 0 -> {
                            val enc = ensureEncoderAndMuxerStarted()
                            val outBuf = decoder.getOutputBuffer(decOutIdx)
                            val isEos = (decInfo.flags and MediaCodec.BUFFER_FLAG_END_OF_STREAM) != 0

                            if (outBuf != null && decInfo.size > 0) {
                                outBuf.position(decInfo.offset)
                                outBuf.limit(decInfo.offset + decInfo.size)
                                val pcmEncoding = if (decoder.outputFormat.containsKey(MediaFormat.KEY_PCM_ENCODING)) {
                                    decoder.outputFormat.getInteger(MediaFormat.KEY_PCM_ENCODING)
                                } else {
                                    AudioFormat.ENCODING_PCM_16BIT
                                }

                                if (pcmEncoding == AudioFormat.ENCODING_PCM_16BIT) {
                                    val frameCount = decInfo.size / (2 * pcmChannels)
                                    val monoLen = frameCount * 2
                                    if (monoLen > 0) {
                                        if (monoScratch.size < monoLen) {
                                            monoScratch = ByteArray(monoLen)
                                        }
                                        val shortView = outBuf.slice().order(ByteOrder.LITTLE_ENDIAN).asShortBuffer()
                                        if (pcmChannels == 1) {
                                            outBuf.get(monoScratch, 0, monoLen)
                                        } else {
                                            for (f in 0 until frameCount) {
                                                var sum = 0
                                                for (ch in 0 until pcmChannels) {
                                                    sum += shortView.get().toInt()
                                                }
                                                val avg = (sum / pcmChannels).coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                                                monoScratch[f * 2] = (avg and 0xFF).toByte()
                                                monoScratch[f * 2 + 1] = ((avg shr 8) and 0xFF).toByte()
                                            }
                                        }
                                        feedMonoPcmToEncoder(enc, monoScratch, monoLen)
                                    }
                                }
                            }

                            decoder.releaseOutputBuffer(decOutIdx, false)

                            if (isEos) {
                                decoderDone = true
                                val eosIdx = enc.dequeueInputBuffer(CODEC_TIMEOUT_US)
                                if (eosIdx >= 0) {
                                    val ptsUs = (totalMonoSamples * 1_000_000L) / pcmSampleRate
                                    enc.queueInputBuffer(
                                        eosIdx,
                                        0,
                                        0,
                                        ptsUs,
                                        MediaCodec.BUFFER_FLAG_END_OF_STREAM
                                    )
                                }
                            }
                        }
                    }
                } else {
                    val enc = encoder ?: break
                    val eosIdx = enc.dequeueInputBuffer(0L)
                    if (eosIdx >= 0) {
                        val ptsUs = (totalMonoSamples * 1_000_000L) / pcmSampleRate
                        enc.queueInputBuffer(eosIdx, 0, 0, ptsUs, MediaCodec.BUFFER_FLAG_END_OF_STREAM)
                    }
                    drainEncoder(enc)
                }
            }

            if (muxerStarted) {
                runCatching { muxer?.stop() }
                muxerStarted = false
            }
            runCatching { muxer?.release() }
            muxer = null

            if (tempOut.exists() && tempOut.length() > 4_096L && tempOut.length() < sourceFile.length()) {
                val saved = sourceFile.length() - tempOut.length()
                if (targetM4aFile.exists()) targetM4aFile.delete()
                if (tempOut.renameTo(targetM4aFile)) {
                    return CompressionResult.Compressed(targetM4aFile, saved)
                }
            }
            tempOut.delete()
            return CompressionResult.AlreadyCompact
        } catch (t: Throwable) {
            tempOut.delete()
            return CompressionResult.Failed(t.message ?: "تعذر ضغط الملف الصوتي")
        } finally {
            runCatching { extractor.release() }
            runCatching { decoder?.stop(); decoder?.release() }
            runCatching { encoder?.stop(); encoder?.release() }
            if (muxerStarted) {
                runCatching { muxer?.stop() }
            }
            runCatching { muxer?.release() }
        }
    }
}
