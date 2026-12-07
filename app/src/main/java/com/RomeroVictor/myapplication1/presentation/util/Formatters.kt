package com.RomeroVictor.myapplication1.presentation.util

import com.RomeroVictor.myapplication1.domain.model.Reservation
import java.time.Duration
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale

/** Formateadores de presentación (moneda PEN, fechas en español de Perú, distancias). */
object Fmt {
    private val esPE: Locale = Locale.forLanguageTag("es-PE")
    private val shortDate = DateTimeFormatter.ofPattern("d MMM", esPE)
    private val longDate = DateTimeFormatter.ofPattern("EEEE, d 'de' MMMM 'de' yyyy", esPE)
    private val time12 = DateTimeFormatter.ofPattern("hh:mm", Locale.US)

    fun money(value: Double): String = "S/ " + String.format(Locale.US, "%.2f", value)

    fun plainMoney(value: Double): String = String.format(Locale.US, "%.2f", value)

    /** "24 Oct" */
    fun shortDate(date: LocalDate): String = date.format(shortDate).replace(".", "").capitalizeWords()

    /** "Hoy, 24 Oct" / "Mañana, 25 Oct" / "Ayer, 23 Oct" / "21 Oct" */
    fun relativeDate(date: LocalDate): String {
        val today = LocalDate.now()
        val prefix = when (date) {
            today -> "Hoy, "
            today.plusDays(1) -> "Mañana, "
            today.minusDays(1) -> "Ayer, "
            else -> ""
        }
        return prefix + shortDate(date)
    }

    /** "Jueves, 24 de Octubre de 2024" */
    fun longDate(date: LocalDate): String =
        date.format(longDate).capitalizeWords(except = setOf("de"))

    /** "08:30" */
    fun clock(time: LocalTime): String = time.format(time12)

    /** "AM" / "PM" */
    fun amPm(time: LocalTime): String = if (time.hour < 12) "AM" else "PM"

    /** "08:30 AM" */
    fun time(time: LocalTime): String = "${clock(time)} ${amPm(time)}"

    fun timeRange(r: Reservation): String = "${time(r.startTime)} - ${time(r.endTime)}"

    /** "4 horas" / "2.5 horas" / "1 hora" / "45 min" */
    fun duration(minutes: Long): String = when {
        minutes < 60 -> "$minutes min"
        minutes % 60 == 0L -> (minutes / 60).let { if (it == 1L) "1 hora" else "$it horas" }
        else -> String.format(Locale.US, "%.1f horas", minutes / 60.0)
    }

    /** "4h" */
    fun shortDuration(minutes: Long): String =
        if (minutes % 60 == 0L) "${minutes / 60}h" else String.format(Locale.US, "%.1fh", minutes / 60.0)

    /** "Hace 12 min" / "Hace 2 horas" / "Hace 3 días" */
    fun timeAgo(dateTime: LocalDateTime): String {
        val minutes = Duration.between(dateTime, LocalDateTime.now()).toMinutes().coerceAtLeast(0)
        return when {
            minutes < 1 -> "Justo ahora"
            minutes < 60 -> "Hace $minutes min"
            minutes < 60 * 24 -> (minutes / 60).let { if (it == 1L) "Hace 1 hora" else "Hace $it horas" }
            else -> (minutes / (60 * 24)).let { if (it == 1L) "Ayer" else "Hace $it días" }
        }
    }

    /** "A 450 m" / "A 1.2 km" */
    fun distance(meters: Int?): String = when {
        meters == null -> ""
        meters < 1000 -> "A $meters m"
        else -> String.format(Locale.US, "A %.1f km", meters / 1000.0)
    }

    /** "987 654 321" */
    fun phone(digits: String): String = digits.chunked(3).joinToString(" ")

    private fun String.capitalizeWords(except: Set<String> = emptySet()): String =
        split(" ").joinToString(" ") { word ->
            if (word in except) word else word.replaceFirstChar { it.titlecase(esPE) }
        }
}
