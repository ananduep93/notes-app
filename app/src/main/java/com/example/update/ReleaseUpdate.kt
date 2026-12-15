package com.example.update

import android.content.Context
import android.content.Intent
import android.content.pm.PackageInfo
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.content.FileProvider
import com.example.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.File
import java.net.URL
import java.security.MessageDigest
import javax.net.ssl.HttpsURLConnection

internal object ReleaseUpdate {
    private const val repo = "ananduep93/notes-app"
    private const val assetName = "Notes-Android.apk"
    private const val limit = 120L * 1024L * 1024L
    private val tagPattern = Regex("v(0|[1-9][0-9]{0,3})\\.(0|[1-9][0-9]?)\\.(0|[1-9][0-9]?)")
    private val assetHosts = setOf("github.com", "release-assets.githubusercontent.com", "objects.githubusercontent.com")
    data class Release(val tag: String, val code: Int, val description: String, val url: String, val digest: String?, val size: Long)
    data class Check(val release: Release? = null, val message: String = "Notes is up to date.")

    fun versionCode(tag: String): Int? = tagPattern.matchEntire(tag)?.destructured?.let { (a, b, c) ->
        a.toInt() * 10000 + b.toInt() * 100 + c.toInt()
    }

    fun releaseFrom(json: JSONObject): Check {
        if (json.optBoolean("draft") || json.optBoolean("prerelease")) return Check(message = "No stable update is available.")
        val tag = json.getString("tag_name")
        val code = versionCode(tag) ?: return Check(message = "The latest release has an unsupported version.")
        if (code <= BuildConfig.VERSION_CODE) return Check()
        val expected = "https://github.com/$repo/releases/download/$tag/$assetName"
        val assets = json.optJSONArray("assets")
        for (i in 0 until (assets?.length() ?: 0)) {
            val asset = assets!!.getJSONObject(i)
            val size = asset.optLong("size")
            if (asset.optString("name") != assetName || asset.optString("browser_download_url") != expected || size !in 1..limit) continue
            val digest = asset.optString("digest").lowercase().takeIf { it.matches(Regex("sha256:[0-9a-f]{64}")) }
            return Check(Release(tag, code, json.optString("body").take(900), expected, digest, size))
        }
        return Check(message = "The new release doesn’t have its Android APK yet.")
    }

    private fun connection(url: URL): HttpsURLConnection = (url.openConnection() as HttpsURLConnection).apply {
        instanceFollowRedirects = false
        connectTimeout = 12_000
        readTimeout = 20_000
        setRequestProperty("User-Agent", "Notes-Android")
    }

    suspend fun check(): Check = withContext(Dispatchers.IO) {
        val conn = connection(URL("https://api.github.com/repos/$repo/releases/latest"))
        conn.setRequestProperty("Accept", "application/vnd.github+json")
        try {
            when (conn.responseCode) {
                200 -> {
                    val bytes = conn.inputStream.use { it.readNBytesCompat(512 * 1024) }
                    releaseFrom(JSONObject(bytes.toString(Charsets.UTF_8)))
                }
                404 -> Check(message = "No public Android release was found.")
                403, 429 -> Check(message = "GitHub is limiting update checks. Try again later.")
                else -> Check(message = "GitHub couldn’t check for updates. Try again later.")
            }
        } finally { conn.disconnect() }
    }

    private fun java.io.InputStream.readNBytesCompat(cap: Int): ByteArray {
        val out = java.io.ByteArrayOutputStream()
        val buffer = ByteArray(8192)
        while (true) {
            val n = read(buffer)
            if (n < 0) return out.toByteArray()
            check(out.size() + n <= cap) { "Release response was too large." }
            out.write(buffer, 0, n)
        }
    }

    private fun assetConnection(start: URL): HttpsURLConnection {
        var url = start
        repeat(5) {
            check(url.protocol == "https" && url.host in assetHosts && url.userInfo == null && (url.port == -1 || url.port == 443))
            val conn = connection(url)
            try {
                val status = conn.responseCode
                if (status == 200) return conn
                check(status in listOf(301, 302, 303, 307, 308)) { "APK download failed." }
                url = URL(url, checkNotNull(conn.getHeaderField("Location")))
            } catch (e: Exception) {
                conn.disconnect()
                throw e
            }
            conn.disconnect()
        }
        error("Too many redirects.")
    }

    @Suppress("DEPRECATION")
    private fun signers(info: PackageInfo): Set<List<Byte>> =
        (if (Build.VERSION.SDK_INT >= 28) info.signingInfo?.apkContentsSigners else info.signatures)
            ?.map { it.toByteArray().toList() }?.toSet().orEmpty()

    @Suppress("DEPRECATION")
    private fun verify(context: Context, file: File, expectedCode: Int) {
        val pm = context.packageManager
        val flags = if (Build.VERSION.SDK_INT >= 28) PackageManager.GET_SIGNING_CERTIFICATES else PackageManager.GET_SIGNATURES
        val installed = pm.getPackageInfo(context.packageName, flags)
        val next = checkNotNull(pm.getPackageArchiveInfo(file.path, flags)) { "The APK couldn’t be read." }
        val version = if (Build.VERSION.SDK_INT >= 28) next.longVersionCode else next.versionCode.toLong()
        val identity = signers(installed)
        check(next.packageName == context.packageName && version == expectedCode.toLong() &&
            identity.isNotEmpty() && identity == signers(next)) { "The APK doesn’t match this app’s version or signing certificate." }
    }

    fun permitInstall(context: Context): Boolean {
        if (Build.VERSION.SDK_INT < 26 || context.packageManager.canRequestPackageInstalls()) return true
        context.startActivity(Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES, Uri.parse("package:${context.packageName}")))
        return false
    }

    suspend fun download(context: Context, release: Release, onProgress: (Float) -> Unit): File = withContext(Dispatchers.IO) {
        val dir = File(context.cacheDir, "updates")
        check(dir.mkdirs() || dir.isDirectory)
        val file = File(dir, assetName)
        check(!file.exists() || file.delete())
        try {
            val sha = MessageDigest.getInstance("SHA-256")
            val conn = assetConnection(URL(release.url))
            try {
                var total = 0L
                conn.inputStream.use { input ->
                    file.outputStream().use { output ->
                        val bytes = ByteArray(64 * 1024)
                        while (true) {
                            currentCoroutineContext().ensureActive()
                            val count = input.read(bytes)
                            if (count < 0) break
                            total += count
                            check(total <= release.size) { "APK exceeded expected size." }
                            sha.update(bytes, 0, count)
                            output.write(bytes, 0, count)
                            onProgress(total.toFloat() / release.size)
                        }
                    }
                }
                check(total == release.size) { "APK download was incomplete." }
            } finally { conn.disconnect() }
            val digest = "sha256:" + sha.digest().joinToString("") { "%02x".format(it.toInt() and 255) }
            check(release.digest == null || digest == release.digest) { "APK checksum didn’t match." }
            verify(context, file, release.code)
            file
        } catch (e: Exception) {
            file.delete()
            throw e
        }
    }

    fun install(context: Context, file: File) {
        val uri = FileProvider.getUriForFile(context, context.packageName + ".updates", file)
        context.startActivity(Intent(Intent.ACTION_VIEW).setDataAndType(uri, "application/vnd.android.package-archive")
            .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION))
    }
}
