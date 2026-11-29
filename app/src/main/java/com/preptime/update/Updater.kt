package com.preptime.update

import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageInstaller
import android.os.Build
import android.widget.Toast
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.io.File
import java.net.HttpURLConnection
import java.net.URL

/** What `release/latest.json` in the repo describes; bump it with every APK put in `release/`. */
@Serializable
data class Release(val versionCode: Long, val versionName: String, val apk: String, val notes: List<String> = emptyList())

private val json = Json { ignoreUnknownKeys = true }

/** The release in [text] if it is newer than [installed] and served over HTTPS; null otherwise, also for bad text. */
fun newerRelease(text: String, installed: Long): Release? =
    runCatching { json.decodeFromString<Release>(text) }.getOrNull()
        ?.takeIf { it.versionCode > installed && it.apk.startsWith("https://") }

/** Checks GitHub for a newer APK once per process, downloads it, then offers it through [ready]. */
object Updater {
    private const val MANIFEST = "https://raw.githubusercontent.com/mahtamun-hoque-fahim/prep-time/main/release/latest.json"
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var started = false
    private val _ready = MutableStateFlow<Release?>(null)

    /** A downloaded update waiting for the user to install it. */
    val ready: StateFlow<Release?> = _ready

    fun start(ctx: Context) {
        if (started) return
        started = true
        val app = ctx.applicationContext
        scope.launch {
            val file = apkFile(app)
            val installed = app.packageManager.getPackageInfo(app.packageName, 0).longVersionCode
            // Offline or already current: stay quiet, the timer never needs the network.
            val r = runCatching { newerRelease(fetch(MANIFEST).decodeToString(), installed) }.getOrNull()
            if (r == null || runCatching { file.writeBytes(fetch(r.apk)) }.isFailure) {
                file.delete()
                return@launch
            }
            _ready.value = r
        }
    }

    fun dismiss() {
        _ready.value = null
    }

    /** Hands the downloaded APK to the system; Android checks it is signed with the same key as this app. */
    fun install(ctx: Context) {
        val app = ctx.applicationContext
        scope.launch {
            runCatching {
                val installer = app.packageManager.packageInstaller
                val params = PackageInstaller.SessionParams(PackageInstaller.SessionParams.MODE_FULL_INSTALL).apply {
                    setAppPackageName(app.packageName)
                    // Once Prep Time has installed itself, Android 12+ lets later updates skip the confirm prompt.
                    if (Build.VERSION.SDK_INT >= 31) setRequireUserAction(PackageInstaller.SessionParams.USER_ACTION_NOT_REQUIRED)
                }
                val id = installer.createSession(params)
                installer.openSession(id).use { s ->
                    s.openWrite("base.apk", 0, -1).use { out ->
                        apkFile(app).inputStream().use { it.copyTo(out) }
                        s.fsync(out)
                    }
                    val result = PendingIntent.getBroadcast(
                        app, id, Intent(app, InstallReceiver::class.java),
                        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_MUTABLE, // the system adds the status extras
                    )
                    s.commit(result.intentSender)
                }
            }.onFailure {
                withContext(Dispatchers.Main) { Toast.makeText(app, "Update failed: ${it.message}", Toast.LENGTH_LONG).show() }
            }
        }
    }

    private fun apkFile(ctx: Context) = File(ctx.cacheDir, "update.apk")

    private fun fetch(url: String): ByteArray {
        val c = URL(url).openConnection() as HttpURLConnection
        c.connectTimeout = 10_000
        c.readTimeout = 30_000
        try {
            check(c.responseCode == HttpURLConnection.HTTP_OK) { "HTTP ${c.responseCode}" }
            return c.inputStream.use { it.readBytes() }
        } finally {
            c.disconnect()
        }
    }
}
