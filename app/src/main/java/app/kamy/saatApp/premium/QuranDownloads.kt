package app.kamy.saatApp.premium

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.net.Uri
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.work.*
import app.kamy.saatApp.BuildConfig
import app.kamy.saatApp.R
import app.kamy.saatApp.core.config.LocalQuranConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withTimeoutOrNull
import kotlinx.coroutines.withContext
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.util.concurrent.TimeUnit

object QuranDownloads {
    private fun root(context: Context) = File(context.noBackupFilesDir, "licensed-quran-audio")
    private val path = Regex("^https://cdn\\.islamic\\.network/quran/audio/128/ar\\.([a-z0-9]+)/([0-9]+)\\.mp3$")
    fun fileForUrl(context: Context, url: String): File? {
        val match = path.matchEntire(url) ?: return null
        return File(File(root(context), match.groupValues[1]), match.groupValues[2] + ".mp3")
    }

    fun localUri(context: Context, url: String): Uri? {
        if (!BuildConfig.LICENSED_QURAN_DOWNLOADS || !PremiumAccess.isActive()) return null
        return fileForUrl(context, url)?.takeIf { it.isFile && it.length() > 0 }?.let(Uri::fromFile)
    }

    fun complete(context: Context, reciter: Int, first: Int, count: Int): Boolean =
        (first until first + count).all { n ->
            fileForUrl(context, LocalQuranConfig.murottalUrl(reciter, n))?.let { it.isFile && it.length() > 0 } == true
        }

    fun savedNumbers(context: Context, reciter: Int): Map<Int, Long> {
        val slug = LocalQuranConfig.reciterSlug(reciter)
        return File(root(context), slug).listFiles().orEmpty().mapNotNull { file ->
            val number = file.nameWithoutExtension.toIntOrNull()
            if (file.isFile && file.extension == "mp3" && number != null && file.length() > 0)
                number to file.length() else null
        }.toMap()
    }

    fun remove(context: Context, reciter: Int, first: Int, count: Int) {
        (first until first + count).forEach { n ->
            fileForUrl(context, LocalQuranConfig.murottalUrl(reciter, n))?.let {
                it.delete()
                File(it.parentFile, it.name + ".part").delete()
            }
        }
    }

    fun workName(reciter: Int, chapter: Int) = "quran-audio-$reciter-$chapter"

    fun enqueue(context: Context, reciter: Int, chapter: Int, first: Int, count: Int) {
        check(BuildConfig.LICENSED_QURAN_DOWNLOADS && PremiumAccess.isActive())
        val request = OneTimeWorkRequestBuilder<QuranDownloadWorker>()
            .setInputData(workDataOf("reciter" to reciter, "chapter" to chapter, "first" to first, "count" to count))
            .setConstraints(Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build())
            .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 30, TimeUnit.SECONDS)
            .addTag("quran-audio")
            .build()
        WorkManager.getInstance(context).enqueueUniqueWork(workName(reciter, chapter), ExistingWorkPolicy.KEEP, request)
    }
}

class QuranDownloadWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {
    override suspend fun getForegroundInfo(): ForegroundInfo {
        val channel = "quran_audio_download"
        val manager = applicationContext.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        manager.createNotificationChannel(NotificationChannel(channel, applicationContext.getString(R.string.premium_audio), NotificationManager.IMPORTANCE_LOW))
        val notification = NotificationCompat.Builder(applicationContext, channel)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle(applicationContext.getString(R.string.premium_audio))
            .setContentText(applicationContext.getString(R.string.premium_downloading))
            .setOngoing(true).setOnlyAlertOnce(true)
            .setProgress(0, 0, true).build()
        return if (Build.VERSION.SDK_INT >= 29) ForegroundInfo(id.hashCode(), notification, android.content.pm.ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC)
            else ForegroundInfo(id.hashCode(), notification)
    }

    override suspend fun doWork(): Result = withContext(Dispatchers.IO) {
        val reciter = inputData.getInt("reciter", 0)
        val first = inputData.getInt("first", 0)
        val count = inputData.getInt("count", 0)
        if (BuildConfig.LICENSED_QURAN_DOWNLOADS && !PremiumAccess.isActive()) {
            withTimeoutOrNull(15_000L) { PremiumAccess.state.first { it.ready || it.error } }
        }
        if (!BuildConfig.LICENSED_QURAN_DOWNLOADS || !PremiumAccess.isActive() ||
            reciter !in 1..4 || first !in 1..6236 || count !in 1..286 || first + count - 1 > 6236) return@withContext Result.failure()
        try {
            setForeground(getForegroundInfo())
            for (n in first until first + count) {
                if (isStopped || !PremiumAccess.isActive()) return@withContext Result.failure()
                val url = LocalQuranConfig.murottalUrl(reciter, n)
                val dest = QuranDownloads.fileForUrl(applicationContext, url) ?: return@withContext Result.failure()
                if (!dest.isFile || dest.length() == 0L) {
                    dest.parentFile?.mkdirs()
                    val part = File(dest.parentFile, dest.name + ".part")
                    val connection = URL(url).openConnection() as HttpURLConnection
                    try {
                        connection.connectTimeout = 20_000
                        connection.readTimeout = 30_000
                        if (connection.responseCode != 200) throw java.io.IOException("HTTP " + connection.responseCode)
                        if (connection.contentLengthLong > 20_000_000L) throw java.io.IOException("Audio too large")
                        connection.inputStream.use { input ->
                            part.outputStream().use { output ->
                                val buffer = ByteArray(32 * 1024)
                                var written = 0L
                                while (true) {
                                    val read = input.read(buffer)
                                    if (read < 0) break
                                    written += read
                                    if (written > 20_000_000L || isStopped) throw java.io.IOException("Audio interrupted")
                                    output.write(buffer, 0, read)
                                }
                            }
                        }
                        val expected = connection.contentLengthLong
                        if (part.length() == 0L || expected > 0 && part.length() != expected) throw java.io.IOException("Incomplete audio")
                        if (isStopped || !PremiumAccess.isActive()) { part.delete(); return@withContext Result.failure() }
                        if (!part.renameTo(dest)) throw java.io.IOException("Cannot save audio")
                    } finally {
                        connection.disconnect()
                        part.delete()
                    }
                    delay(150)
                }
                setProgress(workDataOf("done" to n - first + 1, "total" to count))
            }
            Result.success()
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (_: Exception) {
            if (runAttemptCount < 3) Result.retry() else Result.failure()
        }
    }
}
