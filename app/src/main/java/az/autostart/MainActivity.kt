package az.autostart

import android.app.Activity
import android.app.AppOpsManager
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.os.Process
import android.provider.Settings
import android.view.View
import android.view.ViewGroup
import android.widget.*

class MainActivity : Activity() {
    private var shown = ""

    override fun onCreate(state: Bundle?) {
        setTheme(Ui.theme(this))
        super.onCreate(state)
        shown = Ui.key(this)
    }

    override fun onResume() {
        super.onResume()
        val prefs = getSharedPreferences("cfg", MODE_PRIVATE)
        val box = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        if (Ui.key(this) != shown) { recreate(); return }
        fun t(az: String, ru: String, en: String, tr: String) = Ui.t(this, az, ru, en, tr)
        fun button(text: String, action: () -> Unit) =
            box.addView(Button(this).apply { this.text = text; setOnClickListener { action() } })

        button("⚙ " + t("Ayarlar", "Настройки", "Settings", "Ayarlar")) {
            startActivity(Intent(this, SettingsActivity::class.java))
        }
        button(t("1. Üstdə göstərmə icazəsi", "1. Разрешение поверх других окон", "1. Display over other apps", "1. Diğer uygulamaların üzerinde gösterme izni")) {
            startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName")))
        }
        button(t("2. İstifadə məlumatı icazəsi", "2. Доступ к статистике использования", "2. Usage access", "2. Kullanım erişimi izni")) { startActivity(Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS)) }
        button(t("DAYANDIR", "СТОП", "STOP", "DURDUR")) {
            prefs.edit().remove("target").apply()
            stopService(Intent(this, WatchService::class.java))
            recreate()
        }
        box.addView(TextView(this).apply { text = t("Seçilmiş: ", "Выбрано: ", "Selected: ", "Seçilen: ") + (prefs.getString("target", null)?.let { p ->
                runCatching { packageManager.getApplicationLabel(packageManager.getApplicationInfo(p, 0)).toString() }
                    .getOrDefault(p)
            } ?: "-") })

        val main = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        val apps = packageManager.queryIntentActivities(main, 0)
            .filter { it.activityInfo.packageName != packageName }
            .sortedBy { it.loadLabel(packageManager).toString().lowercase() }
        val list = ListView(this)
        val names = apps.map { it.loadLabel(packageManager).toString() }
        val icons = apps.map { it.loadIcon(packageManager) }
        val dp = resources.displayMetrics.density
        list.adapter = object : ArrayAdapter<String>(this, android.R.layout.simple_list_item_1, names) {
            override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
                val row = super.getView(position, convertView, parent) as TextView
                val size = (40 * dp).toInt()
                val icon = icons[position].constantState?.newDrawable()?.mutate() ?: icons[position]
                icon.setBounds(0, 0, size, size)
                row.setCompoundDrawablesRelative(icon, null, null, null)
                row.compoundDrawablePadding = (16 * dp).toInt()
                return row
            }
        }
        list.setOnItemClickListener { _, _, i, _ ->
            val ops = getSystemService(APP_OPS_SERVICE) as AppOpsManager
            @Suppress("DEPRECATION")
            val usage = ops.checkOpNoThrow(AppOpsManager.OPSTR_GET_USAGE_STATS,
                Process.myUid(), packageName) == AppOpsManager.MODE_ALLOWED
            if (!Settings.canDrawOverlays(this) || !usage) {
                Toast.makeText(this, t("Əvvəlcə hər iki icazəni verin", "Сначала дайте оба разрешения", "Grant both permissions first", "Önce iki izni de verin"), Toast.LENGTH_LONG).show()
            } else {
                prefs.edit().putString("target", apps[i].activityInfo.packageName).apply()
                startForegroundService(Intent(this, WatchService::class.java))
                recreate()
            }
        }
        box.addView(list)
        setContentView(box)
    }
}
