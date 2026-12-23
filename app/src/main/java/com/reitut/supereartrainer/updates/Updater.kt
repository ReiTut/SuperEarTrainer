package com.reitut.supereartrainer.updates

import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageInstaller
import android.os.Build
import android.util.Log
import com.reitut.supereartrainer.BuildConfig
import java.io.File
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.withContext

private const val TAG = "Updater"
private const val RELEASES = "https://github.com/ReiTut/SuperEarTrainer/releases"

sealed interface UpdateState {
    data object Idle : UpdateState
    data object Checking : UpdateState
    data object UpToDate : UpdateState
    data class Downloading(val version: String, val percent: Int) : UpdateState
    data class Ready(val version: String, val apk: File) : UpdateState
    data object Installing : UpdateState
    data class Failed(val message: String) : UpdateState
}

/** Compares versions such as "v1.2.0". Anything that is not a version counts as not newer. */
fun isNewer(candidate: String, current: String): Boolean {
    fun parts(v: String): List<Int>? = v.removePrefix("v").split('.').map { it.toIntOrNull() ?: return null }
    val a = parts(candidate) ?: return false
    val b = parts(current) ?: return false
    for (i in 0 until maxOf(a.size, b.size)) {
        val difference = a.getOrElse(i) { 0 } - b.getOrElse(i) { 0 }
        if (difference != 0) return difference > 0
    }
    return false
}

/** The only part of the app that uses the network. */
class Updater(private val context: Context) {
    val state = MutableStateFlow<UpdateState>(UpdateState.Idle)
    private val folder = File(context.cacheDir, "update")

    suspend fun check() {
        val busy = state.value
        if (busy is UpdateState.Checking || busy is UpdateState.Downloading || busy is UpdateState.Ready || busy is UpdateState.Installing) return
        state.value = UpdateState.Checking
        state.value = withContext(Dispatchers.IO) {
            try {
                fetch()
            } catch (e: CancellationException) {
                throw e
            } catch (e: IOException) {
                Log.w(TAG, "update check failed", e)
                UpdateState.Failed("Could not check for updates. Try again later.")
            }
        }
    }

    private fun fetch(): UpdateState {
        folder.deleteRecursively()
        // The release page redirects to its newest tag. GitHub's API would limit users who share an IP address.
        val page = open("$RELEASES/latest").apply { instanceFollowRedirects = false }
        if (page.responseCode != 302) throw IOException("HTTP ${page.responseCode}")
        val tag = page.getHeaderField("Location").orEmpty().substringAfter("/releases/tag/", "")
        if (!isNewer(tag, BuildConfig.VERSION_NAME)) return UpdateState.UpToDate
        val version = tag.removePrefix("v")
        val url = "$RELEASES/download/$tag/SuperEarTrainer-$version.apk"
        val expected = open("$url.sha256").body().use { it.readBytes().decodeToString() }.trim().substringBefore(' ')

        folder.mkdirs()
        val apk = File(folder, "update.apk")
        val hash = MessageDigest.getInstance("SHA-256")
        state.value = UpdateState.Downloading(version, 0)
        val download = open(url)
        download.body().use { input ->
            apk.outputStream().use { output ->
                val total = download.contentLengthLong.coerceAtLeast(1)
                val buffer = ByteArray(64 * 1024)
                var done = 0L
                while (true) {
                    val n = input.read(buffer)
                    if (n < 0) break
                    output.write(buffer, 0, n)
                    hash.update(buffer, 0, n)
                    done += n
                    state.value = UpdateState.Downloading(version, (done * 100 / total).toInt().coerceAtMost(100))
                }
            }
        }
        if (hash.digest().joinToString("") { "%02x".format(it) } != expected) {
            apk.delete()
            return UpdateState.Failed("The download was damaged. Try again.")
        }
        return UpdateState.Ready(version, apk)
    }

    private fun open(url: String) = (URL(url).openConnection() as HttpURLConnection).apply {
        connectTimeout = 15_000
        readTimeout = 30_000
        setRequestProperty("User-Agent", "SuperEarTrainer")
    }

    private fun HttpURLConnection.body() =
        if (responseCode == 200) inputStream else throw IOException("HTTP $responseCode")

    /** Hands the file to Android, which checks that the signing key matches the installed app. */
    suspend fun install(ready: UpdateState.Ready) = withContext(Dispatchers.IO) {
        state.value = UpdateState.Installing
        try {
            val installer = context.packageManager.packageInstaller
            val params = PackageInstaller.SessionParams(PackageInstaller.SessionParams.MODE_FULL_INSTALL)
            params.setAppPackageName(context.packageName)
            if (Build.VERSION.SDK_INT >= 31) params.setRequireUserAction(PackageInstaller.SessionParams.USER_ACTION_NOT_REQUIRED)
            installer.openSession(installer.createSession(params)).use { session ->
                session.openWrite("app", 0, ready.apk.length()).use { out ->
                    ready.apk.inputStream().use { it.copyTo(out) }
                    session.fsync(out)
                }
                val flags = PendingIntent.FLAG_UPDATE_CURRENT or if (Build.VERSION.SDK_INT >= 31) PendingIntent.FLAG_MUTABLE else 0
                val result = PendingIntent.getBroadcast(context, 0, Intent(context, InstallReceiver::class.java), flags)
                session.commit(result.intentSender)
            }
        } catch (e: IOException) {
            Log.w(TAG, "install failed", e)
            state.value = UpdateState.Failed("The update could not be installed.")
        }
    }
}
