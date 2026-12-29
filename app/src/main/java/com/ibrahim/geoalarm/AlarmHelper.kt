package com.ibrahim.geoalarm

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.RingtoneManager
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.core.app.NotificationCompat
import kotlin.math.roundToInt

/** Alarmın sesi, titreşimi ve bildirimi. */
object AlarmHelper {

    const val TRACKING_CHANNEL_ID = "tracking"
    private const val ALARM_CHANNEL_ID = "alarm"
    private const val ALARM_NOTIFICATION_ID = 2
    private val VIBRATION_PATTERN = longArrayOf(0, 800, 400)

    // Alarm kanalı: sessiz modda da çalar
    private val alarmAudio = AudioAttributes.Builder()
        .setUsage(AudioAttributes.USAGE_ALARM)
        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
        .build()

    private var player: MediaPlayer? = null

    fun createChannels(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val tracking = NotificationChannel(TRACKING_CHANNEL_ID, "Konum takibi", NotificationManager.IMPORTANCE_LOW)
        val alarm = NotificationChannel(ALARM_CHANNEL_ID, "Varış alarmı", NotificationManager.IMPORTANCE_HIGH).apply {
            setSound(null, null) // Sesi MediaPlayer döngüde çalar
        }
        context.getSystemService(NotificationManager::class.java)
            .createNotificationChannels(listOf(tracking, alarm))
    }

    fun startAlarm(context: Context, distanceMeters: Float) {
        stopAlarm(context)
        player = startSound(context)
        startVibration(context)

        val notification = NotificationCompat.Builder(context, ALARM_CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setContentTitle("Hedefe yaklaştınız!")
            .setContentText("Hedefe ${distanceMeters.roundToInt()} m kaldı")
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setContentIntent(openAppIntent(context))
            .addAction(0, "Alarmı Durdur", LocationService.stopIntent(context))
            .setOngoing(true)
            .build()
        context.getSystemService(NotificationManager::class.java).notify(ALARM_NOTIFICATION_ID, notification)
    }

    fun stopAlarm(context: Context) {
        player?.release()
        player = null
        vibrator(context).cancel()
        context.getSystemService(NotificationManager::class.java).cancel(ALARM_NOTIFICATION_ID)
    }

    fun openAppIntent(context: Context): PendingIntent = PendingIntent.getActivity(
        context,
        0,
        Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP),
        PendingIntent.FLAG_IMMUTABLE
    )

    /** Telefonda alarm sesi seçili değilse ya da okunamazsa sıradaki sesi dener. */
    private fun startSound(context: Context): MediaPlayer? =
        listOf(RingtoneManager.TYPE_ALARM, RingtoneManager.TYPE_RINGTONE, RingtoneManager.TYPE_NOTIFICATION)
            .firstNotNullOfOrNull { type ->
                val candidate = MediaPlayer()
                try {
                    candidate.setAudioAttributes(alarmAudio)
                    candidate.setDataSource(context, RingtoneManager.getDefaultUri(type))
                    candidate.isLooping = true
                    candidate.prepare()
                    candidate.start()
                    candidate
                } catch (_: Exception) {
                    candidate.release()
                    null
                }
            }

    @Suppress("DEPRECATION") // Yeni sürümü API 33 istiyor, minSdk 24
    private fun startVibration(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            vibrator(context).vibrate(VibrationEffect.createWaveform(VIBRATION_PATTERN, 0), alarmAudio)
        } else {
            vibrator(context).vibrate(VIBRATION_PATTERN, 0, alarmAudio)
        }
    }

    @Suppress("DEPRECATION")
    private fun vibrator(context: Context): Vibrator =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            context.getSystemService(VibratorManager::class.java).defaultVibrator
        } else {
            context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
        }
}
