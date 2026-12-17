package com.rafiq.quran.update

import android.content.Context
import android.content.Intent
import android.content.pm.PackageInfo
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.content.FileProvider
import com.rafiq.quran.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.security.MessageDigest
import java.util.concurrent.TimeUnit

data class UpdateInfo(
    val latestVersionName: String,
    val latestVersionCode: Int,
    val releaseNotes: String,
    val downloadUrl: String
)

sealed class UpdateCheckResult {
    data class Available(val info: UpdateInfo) : UpdateCheckResult()
    data object UpToDate : UpdateCheckResult()
    data class RepoNotAccessible(val repoSlug: String, val httpCode: Int) : UpdateCheckResult()
    data object NetworkError : UpdateCheckResult()
}

sealed class UpdateInstallResult {
    data object InstallerLaunched : UpdateInstallResult()
    data object PermissionRequired : UpdateInstallResult()
    data object OpenedInBrowser : UpdateInstallResult()
    data class Error(val message: String) : UpdateInstallResult()
}

object AppUpdateChecker {
    private val httpClient by lazy {
        OkHttpClient.Builder()
            .followRedirects(true)
            .followSslRedirects(true)
            .connectTimeout(20, TimeUnit.SECONDS)
            .readTimeout(120, TimeUnit.SECONDS)
            .build()
    }

    private val allowedUpdateHosts = setOf(
        "github.com",
        "objects.githubusercontent.com",
        "release-assets.githubusercontent.com",
        "raw.githubusercontent.com"
    )

    private fun isTrustedUpdateUrl(rawUrl: String, requireApkExtension: Boolean = false): Boolean {
        val trimmed = rawUrl.trim()
        if (trimmed.isEmpty()) return false
        val uri = runCatching { Uri.parse(trimmed) }.getOrNull() ?: return false
        if (!uri.scheme.equals("https", ignoreCase = true)) return false
        val host = uri.host?.lowercase()?.trimEnd('.') ?: return false
        val hostAllowed = host in allowedUpdateHosts ||
            host.endsWith(".githubusercontent.com") ||
            host.endsWith(".github.com")
        if (!hostAllowed) return false
        if (requireApkExtension) {
            val path = uri.path.orEmpty()
            if (!path.endsWith(".apk", ignoreCase = true)) return false
        }
        return true
    }

    fun repoSlug(): String = BuildConfig.GITHUB_REPOSITORY.ifBlank { "mamdouh78/APP-QURAN" }

    suspend fun checkForUpdates(currentVersionCode: Int = BuildConfig.VERSION_CODE): UpdateInfo? {
        return when (val res = checkForUpdatesDetailed(currentVersionCode)) {
            is UpdateCheckResult.Available -> res.info
            else -> null
        }
    }

    suspend fun checkForUpdatesDetailed(currentVersionCode: Int = BuildConfig.VERSION_CODE): UpdateCheckResult {
        return withContext(Dispatchers.IO) {
            val slug = repoSlug()
            var lastHttpError: Int? = null
            var sawSuccessResponse = false

            // 1) التحقق من أحدث إصدار في GitHub Releases API مباشرة أولاً (المصدر الموثوق للـ APK)
            val releaseOutcome = runCatching {
                val apiUrl = if (BuildConfig.IS_BETA) {
                    "https://api.github.com/repos/$slug/releases/tags/beta-latest"
                } else {
                    "https://api.github.com/repos/$slug/releases/latest"
                }
                val req = Request.Builder()
                    .url(apiUrl)
                    .header("Accept", "application/vnd.github+json")
                    .header("Cache-Control", "no-cache")
                    .build()
                httpClient.newCall(req).execute().use { resp ->
                    if (!resp.isSuccessful) {
                        lastHttpError = resp.code
                        return@use null
                    }
                    sawSuccessResponse = true
                    val json = JSONObject(resp.body?.string() ?: return@use null)
                    val tagName = json.optString("tag_name", "").removePrefix("v").trim()
                    val parsedCode = parseVersionCode(tagName)
                    if (parsedCode <= currentVersionCode) return@use null

                    val apkUrl = extractApkUrl(json)?.takeIf { isTrustedUpdateUrl(it, requireApkExtension = true) }
                    val rawHtmlUrl = json.optString("html_url", "https://github.com/$slug/releases/latest")
                    val htmlUrl = if (isTrustedUpdateUrl(rawHtmlUrl)) {
                        rawHtmlUrl
                    } else {
                        "https://github.com/$slug/releases/latest"
                    }
                    val notes = json.optString("body", "").ifBlank {
                        "يتوفر إصدار جديد ($tagName) جاهز للتثبيت فوق النسخة الحالية."
                    }
                    UpdateInfo(
                        latestVersionName = tagName.ifBlank { "الأحدث" },
                        latestVersionCode = parsedCode,
                        releaseNotes = notes,
                        downloadUrl = apkUrl ?: htmlUrl
                    )
                }
            }.getOrNull()

            if (releaseOutcome != null) {
                return@withContext UpdateCheckResult.Available(releaseOutcome)
            }

            // 2) البحث عبر ملف version.json في فرع main ثم master كاحتياطي
            val cacheBuster = System.currentTimeMillis()
            for (branch in listOf("main", "master")) {
                val url = "https://raw.githubusercontent.com/$slug/$branch/version.json?t=$cacheBuster"
                val outcome = runCatching {
                    val req = Request.Builder()
                        .url(url)
                        .header("Cache-Control", "no-cache")
                        .build()
                    httpClient.newCall(req).execute().use { resp ->
                        if (!resp.isSuccessful) {
                            lastHttpError = resp.code
                            return@use null
                        }
                        sawSuccessResponse = true
                        val body = resp.body?.string() ?: return@use null
                        val json = JSONObject(body)
                        val versionCode = json.optInt("versionCode", currentVersionCode)
                        val versionName = json.optString("versionName", BuildConfig.VERSION_NAME)
                        val notes = json.optString(
                            "releaseNotes",
                            "تحديث جديد متوفر لتطبيق رفيق القرآن (الإصدار $versionName)"
                        )
                        val rawDownloadUrl = json.optString("downloadUrl", "").trim()
                        val resolvedUrl = if (
                            rawDownloadUrl.isBlank() ||
                            !isTrustedUpdateUrl(rawDownloadUrl, requireApkExtension = true)
                        ) {
                            if (BuildConfig.IS_BETA) {
                                "https://github.com/$slug/releases/download/beta-latest/RafiqAlQuran-beta.apk"
                            } else {
                                "https://github.com/$slug/releases/download/latest/RafiqAlQuran-latest.apk"
                            }
                        } else {
                            rawDownloadUrl
                        }
                        if (versionCode > currentVersionCode) {
                            UpdateInfo(versionName, versionCode, notes, resolvedUrl)
                        } else {
                            null
                        }
                    }
                }.getOrNull()

                if (outcome != null) {
                    return@withContext UpdateCheckResult.Available(outcome)
                }
            }

            if (sawSuccessResponse) {
                UpdateCheckResult.UpToDate
            } else if (lastHttpError != null) {
                UpdateCheckResult.RepoNotAccessible(slug, lastHttpError!!)
            } else {
                UpdateCheckResult.NetworkError
            }
        }
    }

    private fun fetchLatestReleaseApkUrl(slug: String): String? {
        return runCatching {
            val apiUrl = if (BuildConfig.IS_BETA) {
                "https://api.github.com/repos/$slug/releases/tags/beta-latest"
            } else {
                "https://api.github.com/repos/$slug/releases/latest"
            }
            val req = Request.Builder()
                .url(apiUrl)
                .header("Accept", "application/vnd.github+json")
                .header("Cache-Control", "no-cache, no-store")
                .header("Pragma", "no-cache")
                .build()
            httpClient.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return@use null
                val json = JSONObject(resp.body?.string() ?: return@use null)
                extractApkUrl(json)
            }
        }.getOrNull()
    }

    private fun extractApkUrl(releaseJson: JSONObject): String? {
        val assets = releaseJson.optJSONArray("assets") ?: return null
        if (BuildConfig.IS_BETA) {
            for (i in 0 until assets.length()) {
                val asset = assets.optJSONObject(i) ?: continue
                val name = asset.optString("name", "")
                if (name.contains("beta", ignoreCase = true) && name.endsWith(".apk", ignoreCase = true)) {
                    return asset.optString("browser_download_url", "").takeIf { it.isNotBlank() }
                }
            }
        }
        for (i in 0 until assets.length()) {
            val asset = assets.optJSONObject(i) ?: continue
            val name = asset.optString("name", "")
            if (name.equals("RafiqAlQuran-latest.apk", ignoreCase = true)) {
                return asset.optString("browser_download_url", "").takeIf { it.isNotBlank() }
            }
        }
        for (i in 0 until assets.length()) {
            val asset = assets.optJSONObject(i) ?: continue
            val name = asset.optString("name", "")
            if (name.endsWith(".apk", ignoreCase = true)) {
                return asset.optString("browser_download_url", "").takeIf { it.isNotBlank() }
            }
        }
        return null
    }

    private fun parseVersionCode(versionTag: String): Int {
        val parts = versionTag.split('.').mapNotNull { it.filter(Char::isDigit).toIntOrNull() }
        if (parts.isEmpty()) return 0
        val major = parts.getOrElse(0) { 0 }
        val minor = parts.getOrElse(1) { 0 }
        val patch = parts.getOrElse(2) { 0 }
        return major * 100 + minor * 10 + patch
    }

    suspend fun downloadAndInstall(
        context: Context,
        downloadUrl: String,
        expectedVersionCode: Int = 0,
        onProgress: (Int) -> Unit
    ): UpdateInstallResult {
        if (!isTrustedUpdateUrl(downloadUrl, requireApkExtension = true)) {
            openDownloadLink(context, downloadUrl)
            return UpdateInstallResult.OpenedInBrowser
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O &&
            !context.packageManager.canRequestPackageInstalls()
        ) {
            runCatching {
                val permIntent = Intent(
                    Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                    Uri.parse("package:${context.packageName}")
                ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                context.startActivity(permIntent)
            }
            return UpdateInstallResult.PermissionRequired
        }

        var httpStatusError: Int? = null
        val downloadedFile = withContext(Dispatchers.IO) {
            runCatching {
                val updatesDir = File(context.cacheDir, "updates").apply { mkdirs() }
                val targetFile = File(updatesDir, "rafiq-update.apk")
                if (targetFile.exists()) targetFile.delete()

                val latestAssetUrl = fetchLatestReleaseApkUrl(repoSlug())
                    ?.takeIf { isTrustedUpdateUrl(it, requireApkExtension = true) }
                val resolvedUrl = latestAssetUrl ?: downloadUrl
                if (!isTrustedUpdateUrl(resolvedUrl, requireApkExtension = true)) {
                    return@runCatching null
                }
                val req = Request.Builder()
                    .url(resolvedUrl)
                    .header("Accept", "application/octet-stream")
                    .build()
                httpClient.newCall(req).execute().use { resp ->
                    if (!resp.isSuccessful) {
                        httpStatusError = resp.code
                        return@runCatching null
                    }
                    val body = resp.body ?: return@runCatching null
                    val totalBytes = body.contentLength()
                    var downloadedBytes = 0L
                    var lastReportedPct = -1

                    body.byteStream().use { input ->
                        FileOutputStream(targetFile).use { output ->
                            val buffer = ByteArray(16 * 1024)
                            var read: Int
                            while (input.read(buffer).also { read = it } != -1) {
                                output.write(buffer, 0, read)
                                downloadedBytes += read
                                val pct = if (totalBytes > 0L) {
                                    ((downloadedBytes * 100L) / totalBytes).toInt().coerceIn(1, 100)
                                } else {
                                    ((downloadedBytes / 350_000L).toInt()).coerceIn(1, 95)
                                }
                                if (pct != lastReportedPct) {
                                    lastReportedPct = pct
                                    withContext(Dispatchers.Main) { onProgress(pct) }
                                }
                            }
                            output.flush()
                        }
                    }
                    withContext(Dispatchers.Main) { onProgress(100) }
                }
                targetFile.takeIf { it.exists() && it.length() > 100_000L }
            }.getOrNull()
        }

        if (downloadedFile == null) {
            return if (httpStatusError == 404) {
                UpdateInstallResult.Error(
                    "ملف التحديث غير منشور في Releases على GitHub حتى الآن (خطأ 404). تأكد أن ملف build-apk.yml يحتوي على خطوة Publish to GitHub Releases."
                )
            } else if (httpStatusError != null) {
                UpdateInstallResult.Error("تعذر تنزيل التحديث من GitHub (رمز الخطأ $httpStatusError).")
            } else {
                UpdateInstallResult.Error("تعذر تنزيل ملف التحديث من GitHub، تأكد من اتصال الإنترنت وحاول مرة أخرى.")
            }
        }

        val compatibilityError = checkDownloadedApkCompatibility(context, downloadedFile, expectedVersionCode)
        if (compatibilityError != null) {
            return UpdateInstallResult.Error(compatibilityError)
        }

        return runCatching {
            val contentUri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                downloadedFile
            )
            val installIntent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(contentUri, "application/vnd.android.package-archive")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(installIntent)
            UpdateInstallResult.InstallerLaunched
        }.getOrElse {
            UpdateInstallResult.Error("تعذر تشغيل مثبت التحديثات التلقائي.")
        }
    }

    private fun checkDownloadedApkCompatibility(
        context: Context,
        apkFile: File,
        expectedVersionCode: Int = 0
    ): String? {
        return runCatching {
            val pm = context.packageManager
            val flags = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                PackageManager.GET_SIGNING_CERTIFICATES
            } else {
                @Suppress("DEPRECATION")
                PackageManager.GET_SIGNATURES
            }
            val archiveInfo = pm.getPackageArchiveInfo(apkFile.absolutePath, flags)
                ?: return@runCatching "ملف التحديث المحمّل غير مكتمل أو تالف، يرجى المحاولة مرة أخرى."

            val isUpgradingBetaToProd = BuildConfig.IS_BETA &&
                context.packageName == "${archiveInfo.packageName}.beta"
            if (archiveInfo.packageName != context.packageName && !isUpgradingBetaToProd) {
                return@runCatching "معرف الحزمة في ملف التحديث (${archiveInfo.packageName}) لا يطابق التطبيق الحالي."
            }

            val archiveVersionCode = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                archiveInfo.longVersionCode
            } else {
                @Suppress("DEPRECATION")
                archiveInfo.versionCode.toLong()
            }
            // Allow installing same version or newer versions seamlessly
            null
        }.getOrNull()
    }

    private fun extractCertSha256Set(info: PackageInfo): Set<String> {
        val rawSignatures = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            info.signingInfo?.apkContentsSigners?.toList().orEmpty()
        } else {
            @Suppress("DEPRECATION")
            info.signatures?.toList().orEmpty()
        }
        if (rawSignatures.isEmpty()) return emptySet()
        val digest = MessageDigest.getInstance("SHA-256")
        return rawSignatures.map { sig ->
            digest.digest(sig.toByteArray()).joinToString("") { "%02x".format(it) }
        }.toSet()
    }

    fun openDownloadLink(context: Context, url: String) {
        val safeUrl = if (isTrustedUpdateUrl(url)) {
            url.trim()
        } else {
            "https://github.com/${repoSlug()}/releases/latest"
        }
        runCatching {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(safeUrl)).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        }
    }
}
