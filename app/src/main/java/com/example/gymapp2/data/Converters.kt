package com.example.gymapp2.data

import androidx.room.TypeConverter
import java.time.LocalDate

class Converters {
    @TypeConverter
    fun fromEpochDay(value: Long?): LocalDate? {
        return value?.let { LocalDate.ofEpochDay(it) }
    }

    @TypeConverter
    fun toEpochDay(date: LocalDate?): Long? {
        return date?.toEpochDay()
    }

    @TypeConverter
    fun fromIngredientsList(ingredients: List<RecipeIngredient>?): String {
        if (ingredients.isNullOrEmpty()) return "[]"
        val sb = StringBuilder("[")
        for (i in ingredients.indices) {
            val item = ingredients[i]
            val safeName = item.name.replace("\"", "\\\"")
            val safeUnit = item.unit.replace("\"", "\\\"")
            sb.append("{\"name\":\"").append(safeName)
                .append("\",\"amount\":").append(item.amount)
                .append(",\"unit\":\"").append(safeUnit).append("\"}")
            if (i < ingredients.size - 1) sb.append(",")
        }
        sb.append("]")
        return sb.toString()
    }

    @TypeConverter
    fun toIngredientsList(jsonString: String?): List<RecipeIngredient> {
        if (jsonString.isNullOrBlank() || jsonString == "[]") return emptyList()
        val list = mutableListOf<RecipeIngredient>()
        try {
            val itemRegex = Regex("""\{"name":"(.*?)","amount":(.*?),"unit":"(.*?)"\}""")
            val matches = itemRegex.findAll(jsonString)
            for (match in matches) {
                val name = match.groupValues[1].replace("\\\"", "\"")
                val amount = match.groupValues[2].toDoubleOrNull() ?: 0.0
                val unit = match.groupValues[3].replace("\\\"", "\"")
                list.add(RecipeIngredient(name = name, amount = amount, unit = unit))
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return list
    }
}
