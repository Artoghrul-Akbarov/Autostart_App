package az.autostart

import android.content.*

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(c: Context, i: Intent) {
        val target = c.getSharedPreferences("cfg", Context.MODE_PRIVATE).getString("target", null)
        if (i.action == Intent.ACTION_BOOT_COMPLETED && target != null)
            c.startForegroundService(Intent(c, WatchService::class.java))
    }
}
