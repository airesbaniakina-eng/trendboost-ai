package com.example.data

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

data class CalendarDay(
    val isoDate: String,
    val dayOfMonth: Int,
    val monthZeroBased: Int,
    val year: Int,
    val dayOfWeekIndex: Int, // 0 = Monday .. 6 = Sunday
    val isCurrentMonth: Boolean,
    val isToday: Boolean
)

/**
 * API 24-safe calendar utilities (uses java.util.Calendar, no desugaring required)
 * and parser for Gemini's weekly content strategy suggestions.
 */
object PlannerCalendarUtils {

    private val ISO_DATE_REGEX = Regex("^\\d{4}-\\d{2}-\\d{2}$")
    private val TIME_REGEX = Regex("^([01]\\d|2[0-3]):([0-5]\\d)$")
    private val DAY_HEADER_REGEX = Regex("""^(?:\*{0,2}#{0,3}\s*)(?:JOUR|DAY)\s+(\d+)\b.*$""", RegexOption.IGNORE_CASE)
    private val FIELD_LINE_REGEX = Regex("""^(?:[•\-*]\s*)?(?:\*\*)?([A-Za-zÀ-ÿ\s'()-]+?)(?:\*\*)?\s*:\s*(.+)$""")

    private val FR_WEEKDAYS_SHORT = listOf("Lun", "Mar", "Mer", "Jeu", "Ven", "Sam", "Dim")
    private val EN_WEEKDAYS_SHORT = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")

    private val FR_WEEKDAYS_FULL = listOf("Lundi", "Mardi", "Mercredi", "Jeudi", "Vendredi", "Samedi", "Dimanche")
    private val EN_WEEKDAYS_FULL = listOf("Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday")

    private val FR_MONTHS = listOf(
        "Janvier", "Février", "Mars", "Avril", "Mai", "Juin",
        "Juillet", "Août", "Septembre", "Octobre", "Novembre", "Décembre"
    )
    private val EN_MONTHS = listOf(
        "January", "February", "March", "April", "May", "June",
        "July", "August", "September", "October", "November", "December"
    )

    private val FR_MONTHS_SHORT = listOf(
        "janv.", "févr.", "mars", "avr.", "mai", "juin",
        "juil.", "août", "sept.", "oct.", "nov.", "déc."
    )
    private val EN_MONTHS_SHORT = listOf(
        "Jan", "Feb", "Mar", "Apr", "May", "Jun",
        "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"
    )

    private fun isoFormat(): SimpleDateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
        isLenient = false
    }

    fun todayIso(): String = isoFormat().format(Calendar.getInstance().time)

    fun currentYearMonth(): Pair<Int, Int> {
        val cal = Calendar.getInstance()
        return cal.get(Calendar.YEAR) to cal.get(Calendar.MONTH)
    }

    fun parseIsoDate(iso: String): Calendar? {
        val clean = iso.trim()
        if (!ISO_DATE_REGEX.matches(clean)) return null
        return runCatching {
            val parsed = isoFormat().parse(clean) ?: return null
            Calendar.getInstance().apply {
                time = parsed
                set(Calendar.HOUR_OF_DAY, 12)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }
        }.getOrNull()
    }

    fun isValidIsoDate(iso: String): Boolean = parseIsoDate(iso) != null

    fun isValidTime(time: String): Boolean = TIME_REGEX.matches(time.trim())

    fun formatIso(cal: Calendar): String = isoFormat().format(cal.time)

    fun offsetDateIso(baseIso: String, days: Int): String {
        val cal = parseIsoDate(baseIso) ?: Calendar.getInstance()
        cal.add(Calendar.DAY_OF_YEAR, days)
        return formatIso(cal)
    }

    fun offsetMonth(year: Int, monthZeroBased: Int, deltaMonths: Int): Pair<Int, Int> {
        val cal = Calendar.getInstance().apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, monthZeroBased)
            set(Calendar.DAY_OF_MONTH, 1)
            add(Calendar.MONTH, deltaMonths)
        }
        return cal.get(Calendar.YEAR) to cal.get(Calendar.MONTH)
    }

    fun startOfWeekIso(anchorIso: String): String {
        val cal = parseIsoDate(anchorIso) ?: Calendar.getInstance()
        val mondayOffset = dayOfWeekIndex(cal)
        cal.add(Calendar.DAY_OF_YEAR, -mondayOffset)
        return formatIso(cal)
    }

    /** Returns 0 = Monday .. 6 = Sunday. */
    fun dayOfWeekIndex(cal: Calendar): Int = when (cal.get(Calendar.DAY_OF_WEEK)) {
        Calendar.MONDAY -> 0
        Calendar.TUESDAY -> 1
        Calendar.WEDNESDAY -> 2
        Calendar.THURSDAY -> 3
        Calendar.FRIDAY -> 4
        Calendar.SATURDAY -> 5
        Calendar.SUNDAY -> 6
        else -> 0
    }

    fun weekdayHeaders(language: ContentLanguage = ContentLanguage.FRENCH): List<String> =
        if (language == ContentLanguage.ENGLISH) EN_WEEKDAYS_SHORT else FR_WEEKDAYS_SHORT

    fun weekDaysFor(anchorIso: String, todayIsoValue: String = todayIso()): List<CalendarDay> {
        val mondayIso = startOfWeekIso(anchorIso)
        val cal = parseIsoDate(mondayIso) ?: Calendar.getInstance()
        val anchorCal = parseIsoDate(anchorIso) ?: Calendar.getInstance()
        val anchorMonth = anchorCal.get(Calendar.MONTH)

        return (0..6).map { offset ->
            val iso = formatIso(cal)
            val day = CalendarDay(
                isoDate = iso,
                dayOfMonth = cal.get(Calendar.DAY_OF_MONTH),
                monthZeroBased = cal.get(Calendar.MONTH),
                year = cal.get(Calendar.YEAR),
                dayOfWeekIndex = offset,
                isCurrentMonth = cal.get(Calendar.MONTH) == anchorMonth,
                isToday = iso == todayIsoValue
            )
            cal.add(Calendar.DAY_OF_YEAR, 1)
            day
        }
    }

    /** Returns 42 cells (6 rows x 7 columns, Monday to Sunday) for a clean, stable monthly grid. */
    fun monthGridFor(
        year: Int,
        monthZeroBased: Int,
        todayIsoValue: String = todayIso()
    ): List<CalendarDay> {
        val firstOfMonth = Calendar.getInstance().apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, monthZeroBased)
            set(Calendar.DAY_OF_MONTH, 1)
            set(Calendar.HOUR_OF_DAY, 12)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val leadingOffset = dayOfWeekIndex(firstOfMonth)
        firstOfMonth.add(Calendar.DAY_OF_YEAR, -leadingOffset)

        return (0 until 42).map { index ->
            val iso = formatIso(firstOfMonth)
            val month = firstOfMonth.get(Calendar.MONTH)
            val day = CalendarDay(
                isoDate = iso,
                dayOfMonth = firstOfMonth.get(Calendar.DAY_OF_MONTH),
                monthZeroBased = month,
                year = firstOfMonth.get(Calendar.YEAR),
                dayOfWeekIndex = index % 7,
                isCurrentMonth = month == monthZeroBased && firstOfMonth.get(Calendar.YEAR) == year,
                isToday = iso == todayIsoValue
            )
            firstOfMonth.add(Calendar.DAY_OF_YEAR, 1)
            day
        }
    }

    fun formatMonthTitle(
        year: Int,
        monthZeroBased: Int,
        language: ContentLanguage = ContentLanguage.FRENCH
    ): String {
        val monthName = if (language == ContentLanguage.ENGLISH) {
            EN_MONTHS.getOrElse(monthZeroBased) { "" }
        } else {
            FR_MONTHS.getOrElse(monthZeroBased) { "" }
        }
        return "$monthName $year"
    }

    fun formatWeekRange(
        weekDays: List<CalendarDay>,
        language: ContentLanguage = ContentLanguage.FRENCH
    ): String {
        if (weekDays.isEmpty()) return ""
        val first = weekDays.first()
        val last = weekDays.last()
        val months = if (language == ContentLanguage.ENGLISH) EN_MONTHS_SHORT else FR_MONTHS_SHORT
        val firstMonth = months.getOrElse(first.monthZeroBased) { "" }
        val lastMonth = months.getOrElse(last.monthZeroBased) { "" }
        return if (first.monthZeroBased == last.monthZeroBased) {
            "${first.dayOfMonth}–${last.dayOfMonth} $lastMonth ${last.year}"
        } else {
            "${first.dayOfMonth} $firstMonth – ${last.dayOfMonth} $lastMonth ${last.year}"
        }
    }

    fun formatFriendlyDate(
        iso: String,
        language: ContentLanguage = ContentLanguage.FRENCH
    ): String {
        val cal = parseIsoDate(iso) ?: return iso
        val weekIdx = dayOfWeekIndex(cal)
        val weekday = if (language == ContentLanguage.ENGLISH) EN_WEEKDAYS_FULL[weekIdx] else FR_WEEKDAYS_FULL[weekIdx]
        val month = if (language == ContentLanguage.ENGLISH) EN_MONTHS_SHORT[cal.get(Calendar.MONTH)] else FR_MONTHS_SHORT[cal.get(Calendar.MONTH)]
        val dayNum = cal.get(Calendar.DAY_OF_MONTH)
        return "$weekday $dayNum $month"
    }

    fun formatDayHeader(
        dayIndex: Int,
        language: ContentLanguage = ContentLanguage.FRENCH
    ): String {
        val clamped = dayIndex.coerceIn(0, 6)
        return if (language == ContentLanguage.ENGLISH) EN_WEEKDAYS_FULL[clamped] else FR_WEEKDAYS_FULL[clamped]
    }

    fun parseWeeklyStrategy(
        rawText: String,
        weekStartIso: String,
        language: ContentLanguage = ContentLanguage.FRENCH
    ): List<WeeklyStrategySuggestion> {
        val normalizedStart = startOfWeekIso(weekStartIso)
        val blocks = mutableListOf<Pair<Int, MutableList<String>>>()
        var currentDay = -1
        var currentLines = mutableListOf<String>()

        rawText.lines().forEach { rawLine ->
            val line = rawLine.trim()
            if (line.isEmpty() || line.startsWith("—") || line.startsWith("🧪")) return@forEach
            val headerMatch = DAY_HEADER_REGEX.matchEntire(line)
            if (headerMatch != null) {
                if (currentDay >= 0 && currentLines.isNotEmpty()) {
                    blocks.add(currentDay to currentLines)
                }
                val num = headerMatch.groupValues[1].toIntOrNull() ?: (blocks.size + 1)
                currentDay = (num - 1).coerceIn(0, 6)
                currentLines = mutableListOf()
            } else if (currentDay >= 0) {
                currentLines.add(line)
            }
        }
        if (currentDay >= 0 && currentLines.isNotEmpty()) {
            blocks.add(currentDay to currentLines)
        }

        return blocks.mapIndexedNotNull { idx, (dayIndex, lines) ->
            var title = ""
            var platform = PlannerPlatform.entries[idx % PlannerPlatform.entries.size]
            var time = "18:30"
            var description = ""
            var hook = ""

            lines.forEach { line ->
                val match = FIELD_LINE_REGEX.matchEntire(line) ?: return@forEach
                val key = match.groupValues[1].trim().uppercase()
                val value = match.groupValues[2].trim().trim('"').trim('«', '»', ' ')
                when {
                    key.startsWith("TITRE") || key.startsWith("TITLE") -> title = value
                    key.startsWith("PLATEFORME") || key.startsWith("PLATFORM") -> {
                        val lower = value.lowercase()
                        platform = when {
                            "youtube" in lower || "short" in lower -> PlannerPlatform.YOUTUBE_SHORTS
                            "instagram" in lower || "reel" in lower -> PlannerPlatform.INSTAGRAM_REELS
                            else -> PlannerPlatform.TIKTOK
                        }
                    }
                    key.startsWith("HEURE") || key.startsWith("TIME") -> {
                        val found = Regex("""\b([01]\d|2[0-3]):([0-5]\d)\b""").find(value)
                        if (found != null) time = found.value
                    }
                    key.startsWith("DESCRIPTION") || key.startsWith("CONTENU") || key.startsWith("NOTES") -> {
                        description = value
                    }
                    key.startsWith("HOOK") || key.startsWith("ACCROCHE") -> {
                        hook = value
                    }
                }
            }

            if (title.isBlank()) return@mapIndexedNotNull null
            val isoDate = offsetDateIso(normalizedStart, dayIndex)
            val fullNotes = buildString {
                if (description.isNotBlank()) append(description)
                if (hook.isNotBlank()) {
                    if (isNotEmpty()) append("\n\n")
                    append(if (language == ContentLanguage.ENGLISH) "Hook: $hook" else "Hook : $hook")
                }
            }

            WeeklyStrategySuggestion(
                id = "strat_${isoDate}_${idx}_${title.hashCode()}",
                dayIndex = dayIndex,
                dayLabel = formatDayHeader(dayIndex, language),
                isoDate = isoDate,
                time = time,
                platform = platform,
                title = title.take(140),
                description = fullNotes.ifBlank { description },
                hook = hook
            )
        }
    }
}
