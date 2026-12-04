package az.autostart

import android.content.Context
import android.content.res.Configuration
import android.content.res.Resources

/** Language and theme: both follow the phone unless the user picks a value. */
object Ui {
    val langs = listOf("az", "ru", "en", "tr")

    val delays = listOf(10, 30, 60, 120, 300, 600)
    fun delay(c: Context) = prefs(c).getInt("delay", 60)
    fun duration(c: Context, s: Int) =
        if (s < 60) "$s " + t(c, "saniyə", "сек.", "seconds", "saniye")
        else "${s / 60} " + t(c, "dəqiqə", "мин.", "min", "dakika")

    fun prefs(c: Context) = c.getSharedPreferences("cfg", Context.MODE_PRIVATE)
    fun langChoice(c: Context): String = prefs(c).getString("language", "system")!!
    fun themeChoice(c: Context): String = prefs(c).getString("theme", "system")!!

    fun lang(c: Context): String {
        val chosen = langChoice(c)
        if (chosen != "system") return chosen
        val phone = Resources.getSystem().configuration.locales[0].language
        return if (phone in langs) phone else "en"
    }

    fun t(c: Context, az: String, ru: String, en: String, tr: String) =
        listOf(az, ru, en, tr)[langs.indexOf(lang(c)).coerceAtLeast(0)]

    fun theme(c: Context): Int {
        val dark = when (themeChoice(c)) {
            "dark" -> true
            "light" -> false
            else -> Resources.getSystem().configuration.uiMode and
                    Configuration.UI_MODE_NIGHT_MASK == Configuration.UI_MODE_NIGHT_YES
        }
        return if (dark) android.R.style.Theme_Material else android.R.style.Theme_Material_Light
    }

    fun key(c: Context) = "${lang(c)}/${theme(c)}"
}
