package com.ibrahim.geoalarm

import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.location.Location
import android.os.Handler
import android.os.Looper
import androidx.core.app.NotificationCompat
import androidx.core.app.ServiceCompat
import androidx.lifecycle.LifecycleService
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import kotlin.math.roundToInt

/** Hedefe olan mesafeyi ön plan servisi olarak izler, eşiğe girilince alarmı bir kez çalar. */
class LocationService : LifecycleService() {

    private val fusedClient by lazy { LocationServices.getFusedLocationProviderClient(this) }
    private val target = Location("target")
    private var thresholdMeters = 0f
    private val handler = Handler(Looper.getMainLooper())

    private val locationCallback = object : LocationCallback() {
        override fun onLocationResult(result: LocationResult) {
            result.lastLocation?.let(::onNewLocation)
        }
    }

    /** Play Hizmetleri yeniden başlayınca kayıt sessizce düşebiliyor; konum kesilirse yeniden ister. */
    private val retryWhenSilent = Runnable {
        showProgress("Konum bekleniyor…")
        requestUpdates()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        super.onStartCommand(intent, flags, startId)

        if (intent?.action == ACTION_STOP) {
            stopTracking()
            return START_NOT_STICKY
        }

        AlarmHelper.createChannels(this)
        ServiceCompat.startForeground(
            this,
            NOTIFICATION_ID,
            trackingNotification("Konum bekleniyor…"),
            ServiceInfo.FOREGROUND_SERVICE_TYPE_LOCATION
        )

        if (intent == null || !intent.hasExtra(EXTRA_TARGET_LAT) || !intent.hasExtra(EXTRA_TARGET_LON)) {
            stopTracking()
            return START_NOT_STICKY
        }
        target.latitude = intent.getDoubleExtra(EXTRA_TARGET_LAT, 0.0)
        target.longitude = intent.getDoubleExtra(EXTRA_TARGET_LON, 0.0)
        thresholdMeters = intent.getFloatExtra(EXTRA_THRESHOLD, 500f)
        isTracking = true
        isTriggered = false

        requestUpdates()
        return START_NOT_STICKY
    }

    private fun requestUpdates() {
        restartSilenceTimer()
        val request = LocationRequest.Builder(Priority.PRIORITY_HIGH_ACCURACY, UPDATE_INTERVAL_MS).build()
        try {
            fusedClient.requestLocationUpdates(request, locationCallback, Looper.getMainLooper())
        } catch (_: SecurityException) {
            stopTracking()
        }
    }

    private fun restartSilenceTimer() {
        handler.removeCallbacks(retryWhenSilent)
        handler.postDelayed(retryWhenSilent, SILENCE_LIMIT_MS)
    }

    private fun onNewLocation(location: Location) {
        // Kuyrukta kalan konum, durdurulan ya da çalan alarmı yeniden başlatmasın
        if (!isTracking || isTriggered) return
        restartSilenceTimer()

        val distance = location.distanceTo(target)
        sendToApp(Intent(ACTION_DISTANCE_UPDATE).apply {
            putExtra(EXTRA_CURRENT_DISTANCE, distance)
            putExtra(EXTRA_CURRENT_LAT, location.latitude)
            putExtra(EXTRA_CURRENT_LON, location.longitude)
        })
        showProgress("Hedefe ${distance.roundToInt()} m kaldı")

        if (distance <= thresholdMeters) {
            isTriggered = true
            handler.removeCallbacks(retryWhenSilent)
            fusedClient.removeLocationUpdates(locationCallback)
            AlarmHelper.startAlarm(this, distance)
            sendToApp(Intent(ACTION_ALARM_TRIGGERED))
        }
    }

    /** Bildirimden ya da hata yüzünden durunca ekranın da haberi olsun. */
    private fun stopTracking() {
        sendToApp(Intent(ACTION_STOPPED))
        stopSelf()
    }

    private fun sendToApp(intent: Intent) = sendBroadcast(intent.setPackage(packageName))

    private fun showProgress(text: String) =
        getSystemService(NotificationManager::class.java).notify(NOTIFICATION_ID, trackingNotification(text))

    private fun trackingNotification(text: String) =
        NotificationCompat.Builder(this, AlarmHelper.TRACKING_CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_menu_mylocation)
            .setContentTitle("GeoAlarm takip ediyor")
            .setContentText(text)
            .setContentIntent(AlarmHelper.openAppIntent(this))
            .addAction(0, "İptal Et", stopIntent(this))
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .build()

    override fun onDestroy() {
        handler.removeCallbacks(retryWhenSilent)
        fusedClient.removeLocationUpdates(locationCallback)
        AlarmHelper.stopAlarm(this)
        isTracking = false
        isTriggered = false
        super.onDestroy()
    }

    companion object {
        const val ACTION_DISTANCE_UPDATE = "com.ibrahim.geoalarm.DISTANCE_UPDATE"
        const val ACTION_ALARM_TRIGGERED = "com.ibrahim.geoalarm.ALARM_TRIGGERED"
        const val ACTION_STOPPED = "com.ibrahim.geoalarm.STOPPED"
        private const val ACTION_STOP = "com.ibrahim.geoalarm.STOP"

        const val EXTRA_TARGET_LAT = "target_lat"
        const val EXTRA_TARGET_LON = "target_lon"
        const val EXTRA_THRESHOLD = "threshold"
        const val EXTRA_CURRENT_DISTANCE = "current_distance"
        const val EXTRA_CURRENT_LAT = "current_lat"
        const val EXTRA_CURRENT_LON = "current_lon"

        private const val NOTIFICATION_ID = 1
        private const val UPDATE_INTERVAL_MS = 5_000L
        private const val SILENCE_LIMIT_MS = 30_000L

        /** Ekran kapanıp yeniden açılınca düğmeler doğru durumdan başlasın diye. */
        var isTracking = false
            private set
        var isTriggered = false
            private set

        fun stopIntent(context: Context): PendingIntent = PendingIntent.getService(
            context,
            0,
            Intent(context, LocationService::class.java).setAction(ACTION_STOP),
            PendingIntent.FLAG_IMMUTABLE
        )
    }
}
