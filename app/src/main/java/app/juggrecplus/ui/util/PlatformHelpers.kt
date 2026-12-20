package app.juggrecplus.ui.util

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

object DateUtils {
    private val dateFormatPattern = "yyyy-MM-dd"

    fun todayString(): String =
        SimpleDateFormat(dateFormatPattern, Locale.US).format(Calendar.getInstance().time)

    fun startOfCurrentMonthString(): String {
        val cal = Calendar.getInstance()
        cal.set(Calendar.DAY_OF_MONTH, 1)
        return SimpleDateFormat(dateFormatPattern, Locale.US).format(cal.time)
    }

    fun startOfCurrentWeekString(): String {
        val cal = Calendar.getInstance()
        val dayOfWeek = cal.get(Calendar.DAY_OF_WEEK)
        val diffFromMonday = if (dayOfWeek == Calendar.SUNDAY) 6 else dayOfWeek - Calendar.MONDAY
        cal.add(Calendar.DAY_OF_YEAR, -diffFromMonday)
        return SimpleDateFormat(dateFormatPattern, Locale.US).format(cal.time)
    }

    fun formatMillisToDate(millis: Long): String {
        val cal = Calendar.getInstance().apply { timeInMillis = millis }
        return SimpleDateFormat(dateFormatPattern, Locale.US).format(cal.time)
    }

    fun parseDateToMillis(date: String): Long? {
        return runCatching {
            val sdf = SimpleDateFormat(dateFormatPattern, Locale.US).apply {
                isLenient = false
            }
            sdf.parse(date)?.time
        }.getOrNull()
    }
}

object HapticsHelper {
    @Suppress("DEPRECATION")
    fun vibrateTick(context: Context, durationMs: Long = 22L) {
        runCatching {
            val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val manager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
                manager?.defaultVibrator
            } else {
                context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            } ?: return

            if (!vibrator.hasVibrator()) return
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator.vibrate(
                    VibrationEffect.createOneShot(durationMs, VibrationEffect.DEFAULT_AMPLITUDE),
                )
            } else {
                vibrator.vibrate(durationMs)
            }
        }
    }

    fun vibrateOnClick(context: Context) {
        vibrateTick(context, durationMs = 15L)
    }
}
