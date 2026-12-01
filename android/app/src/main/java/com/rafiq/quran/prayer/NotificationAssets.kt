package com.rafiq.quran.prayer

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import com.rafiq.quran.R
import java.util.concurrent.atomic.AtomicReference

/**
 * تحميل وتصغير شعار التطبيق للإشعارات بأمان لمنع أخطاء TransactionTooLargeException / OutOfMemoryError.
 */
object NotificationAssets {
    private val cachedLargeIcon = AtomicReference<Bitmap?>(null)

    fun decodeNotificationLargeIcon(context: Context): Bitmap? {
        cachedLargeIcon.get()?.let { existing ->
            if (!existing.isRecycled) return existing
        }
        return runCatching {
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeResource(context.resources, R.drawable.app_logo, bounds)

            var sampleSize = 1
            val maxDim = 128
            while (bounds.outWidth / sampleSize > maxDim || bounds.outHeight / sampleSize > maxDim) {
                sampleSize *= 2
            }

            val opts = BitmapFactory.Options().apply {
                inSampleSize = sampleSize.coerceAtLeast(1)
                inPreferredConfig = Bitmap.Config.RGB_565
            }
            val decoded = BitmapFactory.decodeResource(context.resources, R.drawable.app_logo, opts)
            if (decoded != null) {
                cachedLargeIcon.set(decoded)
            }
            decoded
        }.getOrNull()
    }
}
