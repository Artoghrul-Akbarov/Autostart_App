package az.autostart

import android.app.Activity
import android.os.Bundle
import android.widget.*

class SettingsActivity : Activity() {
    override fun onCreate(state: Bundle?) {
        setTheme(Ui.theme(this))
        super.onCreate(state)
        fun t(az: String, ru: String, en: String, tr: String) = Ui.t(this, az, ru, en, tr)
        title = t("Ayarlar", "Настройки", "Settings", "Ayarlar")
        val pad = (16 * resources.displayMetrics.density).toInt()
        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(pad, pad, pad, pad)
        }
        fun header(text: String) = box.addView(TextView(this).apply {
            this.text = text; textSize = 18f; setPadding(0, pad, 0, pad / 2)
        })
        fun choices(key: String, current: String, options: List<Pair<String, String>>) {
            val group = RadioGroup(this)
            options.forEach { (value, label) ->
                group.addView(RadioButton(this).apply {
                    id = android.view.View.generateViewId()
                    text = label
                    isChecked = value == current
                    setOnClickListener {
                        Ui.prefs(this@SettingsActivity).edit().putString(key, value).apply()
                        recreate()
                    }
                })
            }
            box.addView(group)
        }
        val system = t("Telefonun ayarına uyğun", "Как в телефоне", "Follow phone setting", "Telefon ayarına uygun")

        header(t("Görünüş", "Оформление", "Appearance", "Görünüm"))
        choices("theme", Ui.themeChoice(this), listOf(
            "system" to system,
            "light" to t("İşıqlı", "Светлая", "Light", "Açık"),
            "dark" to t("Tünd", "Тёмная", "Dark", "Koyu")))

        header(t("Dil", "Язык", "Language", "Dil"))
        choices("language", Ui.langChoice(this), listOf(
            "system" to system, "az" to "Azərbaycan", "ru" to "Русский", "en" to "English", "tr" to "Türkçe"))

        header(t("Tətbiqə qayıtma vaxtı", "Время до повторного открытия", "Reopen delay", "Yeniden açma süresi"))
        val delays = RadioGroup(this)
        Ui.delays.forEach { seconds ->
            delays.addView(RadioButton(this).apply {
                id = android.view.View.generateViewId()
                text = Ui.duration(this@SettingsActivity, seconds)
                isChecked = seconds == Ui.delay(this@SettingsActivity)
                setOnClickListener {
                    Ui.prefs(this@SettingsActivity).edit().putInt("delay", seconds).apply()
                    recreate()
                }
            })
        }
        box.addView(delays)

        header(t("Proqram haqqında", "О программе", "About", "Uygulama hakkında"))
        val version = packageManager.getPackageInfo(packageName, 0).versionName
        box.addView(TextView(this).apply {
            text = "AutoStart $version\n\n" + t(
                "Seçdiyiniz tətbiqi cihaz açılanda işə salır. Tətbiqdən çıxsanız, təxminən ${Ui.duration(this@SettingsActivity, Ui.delay(this@SettingsActivity))} sonra yenidən açır. Dayandırmaq üçün əsas ekranda DAYANDIR düyməsini basın.",
                "Запускает выбранное приложение при включении устройства. Если выйти из него, снова открывает примерно через ${Ui.duration(this@SettingsActivity, Ui.delay(this@SettingsActivity))}. Для остановки нажмите СТОП на главном экране.",
                "Starts the app you choose when the device boots. If you leave it, it is reopened after about ${Ui.duration(this@SettingsActivity, Ui.delay(this@SettingsActivity))}. To stop, tap STOP on the main screen.",
                "Seçtiğiniz uygulamayı cihaz açılınca başlatır. Uygulamadan çıkarsanız yaklaşık ${Ui.duration(this@SettingsActivity, Ui.delay(this@SettingsActivity))} sonra yeniden açar. Durdurmak için ana ekranda DURDUR düğmesine basın.")
        })
        setContentView(ScrollView(this).apply { addView(box) })
    }
}
