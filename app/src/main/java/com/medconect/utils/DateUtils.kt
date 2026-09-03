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
}
