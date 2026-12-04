package az.autostart

import android.app.Activity
import android.app.AppOpsManager
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.os.Process
import android.provider.Settings
import android.widget.*

class MainActivity : Activity() {
    override fun onResume() {
        super.onResume()
        val prefs = getSharedPreferences("cfg", MODE_PRIVATE)
        val box = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        val lang = prefs.getInt("lang", 0)
        fun t(az: String, ru: String, en: String, tr: String) = listOf(az, ru, en, tr)[lang]
        val row = LinearLayout(this)
        listOf("AZ", "RU", "EN", "TR").forEachIndexed { n, name ->
            row.addView(Button(this).apply {
                layoutParams = LinearLayout.LayoutParams(0, -2, 1f)
                text = name; isEnabled = n != lang
                setOnClickListener { prefs.edit().putInt("lang", n).apply(); recreate() }
            })
        }
        box.addView(row)
        fun button(text: String, action: () -> Unit) =
            box.addView(Button(this).apply { this.text = text; setOnClickListener { action() } })

        button(t("1. Üstdə göstərmə icazəsi", "1. Разрешение поверх других окон", "1. Display over other apps", "1. Diğer uygulamaların üzerinde gösterme izni")) {
            startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName")))
        }
        button(t("2. İstifadə məlumatı icazəsi", "2. Доступ к статистике использования", "2. Usage access", "2. Kullanım erişimi izni")) { startActivity(Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS)) }
        button(t("DAYANDIR", "СТОП", "STOP", "DURDUR")) {
            prefs.edit().remove("target").apply()
            stopService(Intent(this, WatchService::class.java))
            recreate()
        }
        box.addView(TextView(this).apply { text = t("Seçilmiş: ", "Выбрано: ", "Selected: ", "Seçilen: ") + (prefs.getString("target", null) ?: "-") })

        val main = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        val apps = packageManager.queryIntentActivities(main, 0)
            .filter { it.activityInfo.packageName != packageName }
        val list = ListView(this)
        list.adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1,
            apps.map { it.loadLabel(packageManager).toString() })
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
