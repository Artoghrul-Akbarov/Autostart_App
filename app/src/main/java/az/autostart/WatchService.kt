package az.autostart

import android.app.*
import android.app.usage.*
import android.content.Intent
import android.os.*

class WatchService : Service() {
    private val handler = Handler(Looper.getMainLooper())
    private var current = ""
    private var lastCheck = 0L
    private var leftAt = 0L
    private var first = true

    private val task = object : Runnable {
        override fun run() {
            val target = getSharedPreferences("cfg", MODE_PRIVATE).getString("target", null)
            val usm = getSystemService(USAGE_STATS_SERVICE) as UsageStatsManager
            val now = System.currentTimeMillis()
            val events = usm.queryEvents(lastCheck - 1000, now)
            val e = UsageEvents.Event()
            while (events.hasNextEvent()) {
                events.getNextEvent(e)
                if (e.eventType == UsageEvents.Event.MOVE_TO_FOREGROUND) current = e.packageName
            }
            lastCheck = now
            val away = target != null && current != target && current != packageName
            val t = SystemClock.elapsedRealtime()
            if (!away) { leftAt = 0L; if (current == target) first = false }
            else if (leftAt == 0L) leftAt = t
            // at startup open at once; after the user leaves, wait the chosen delay
            if (target != null && away && (first || t - leftAt >= Ui.delay(this@WatchService) * 1000L)) {
                first = false
                leftAt = t
                packageManager.getLaunchIntentForPackage(target)?.let {
                    startActivity(it.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                }
            }
            if (noticeLang != Ui.lang(this@WatchService)) notice()
            handler.postDelayed(this, 2000)
        }
    }

    private var noticeLang = ""

    private fun notice() {
        noticeLang = Ui.lang(this)
        val ch = NotificationChannel("w", "AutoStart", NotificationManager.IMPORTANCE_LOW)
        getSystemService(NotificationManager::class.java).createNotificationChannel(ch)
        startForeground(1, Notification.Builder(this, "w")
            .setContentTitle(Ui.t(this, "AutoStart işləyir", "AutoStart работает", "AutoStart is running", "AutoStart çalışıyor"))
            .setSmallIcon(R.drawable.ic_stat).build())
    }

    override fun onCreate() {
        super.onCreate()
        notice()
        lastCheck = System.currentTimeMillis() - 60000
        handler.post(task)
    }

    override fun onStartCommand(i: Intent?, f: Int, id: Int) = START_STICKY
    override fun onDestroy() { handler.removeCallbacks(task) }
    override fun onBind(i: Intent?): IBinder? = null
}
