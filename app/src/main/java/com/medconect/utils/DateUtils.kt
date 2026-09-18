package com.medconect.utils

import java.util.Calendar

object DateUtils {

    fun calculateAge(birthDateString: String): Int {
        if (birthDateString.isBlank()) return 0
        return try {
            val parts = if (birthDateString.contains("/")) {
                val split = birthDateString.split("/")
                if (split.size == 3) {
                    val day = split[0].toIntOrNull() ?: return 0
                    val month = split[1].toIntOrNull() ?: return 0
                    val year = split[2].toIntOrNull() ?: return 0
                    Triple(day, month, year)
                } else null
            } else if (birthDateString.contains("-")) {
                val split = birthDateString.split("-")
                if (split.size == 3) {
                    val year = split[0].toIntOrNull() ?: return 0
                    val month = split[1].toIntOrNull() ?: return 0
                    val day = split[2].toIntOrNull() ?: return 0
                    Triple(day, month, year)
                } else null
            } else null

            if (parts == null) return 0

            val (day, month, year) = parts
            val today = Calendar.getInstance()
            var age = today.get(Calendar.YEAR) - year

            val currentMonth = today.get(Calendar.MONTH) + 1
            val currentDay = today.get(Calendar.DAY_OF_MONTH)

            if (currentMonth < month || (currentMonth == month && currentDay < day)) {
                age--
            }

            if (age < 0) 0 else age
        } catch (e: Exception) {
            0
        }
    }

    fun parseAppointmentCalendar(dateStr: String, timeStr: String): Calendar? {
        if (dateStr.isBlank() || timeStr.isBlank()) return null
        return try {
            val dateParts = if (dateStr.contains("/")) {
                dateStr.split("/")
            } else if (dateStr.contains("-")) {
                dateStr.split("-")
            } else return null

            if (dateParts.size < 2) return null

            val currentYear = Calendar.getInstance().get(Calendar.YEAR)
            val (day, month, year) = when (dateParts.size) {
                2 -> Triple(dateParts[0].toInt(), dateParts[1].toInt(), currentYear)
                3 -> Triple(
                    if (dateParts[0].length == 4) dateParts[2].toInt() else dateParts[0].toInt(),
                    dateParts[1].toInt(),
                    if (dateParts[0].length == 4) dateParts[0].toInt() else dateParts[2].toInt()
                )
                else -> return null
            }

            val timeParts = timeStr.split(":")
            if (timeParts.size < 2) return null
            val hour = timeParts[0].toInt()
            val minute = timeParts[1].toInt()

            val cal = Calendar.getInstance()
            cal.set(year, month - 1, day, hour, minute, 0)
            cal.set(Calendar.MILLISECOND, 0)
            cal
        } catch (e: Exception) {
            null
        }
    }

    fun isPastAppointment(dateStr: String, timeStr: String): Boolean {
        val cal = parseAppointmentCalendar(dateStr, timeStr) ?: return false
        return cal.timeInMillis < System.currentTimeMillis()
    }

    fun isAtLeast24HoursAhead(dateStr: String, timeStr: String): Boolean {
        val cal = parseAppointmentCalendar(dateStr, timeStr) ?: return true
        val diffMs = cal.timeInMillis - System.currentTimeMillis()
        val hours24Ms = 24 * 60 * 60 * 1000L
        return diffMs >= hours24Ms
    }
}
