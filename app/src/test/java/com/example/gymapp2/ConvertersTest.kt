package com.example.gymapp2

import com.example.gymapp2.data.Converters
import com.example.gymapp2.data.RecipeIngredient
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.LocalDate

class ConvertersTest {

    private val converters = Converters()

    @Test
    fun testLocalDateConversion() {
        val today = LocalDate.of(2026, 3, 30)
        val epochDay = converters.toEpochDay(today)

        assertNotNull(epochDay)

        val restoredDate = converters.fromEpochDay(epochDay)
        assertEquals(today, restoredDate)
    }

    @Test
    fun testNullLocalDateConversion() {
        assertNull(converters.toEpochDay(null))
        assertNull(converters.fromEpochDay(null))
    }

    @Test
    fun testIngredientsJsonSerialization() {
        val originalIngredients = listOf(
            RecipeIngredient(name = "Mleko", amount = 0.5, unit = "l"),
            RecipeIngredient(name = "Mąka", amount = 250.0, unit = "g")
        )

        val jsonString = converters.fromIngredientsList(originalIngredients)
        val restoredIngredients = converters.toIngredientsList(jsonString)

        assertEquals(2, restoredIngredients.size)
        assertEquals("Mleko", restoredIngredients[0].name)
        assertEquals(0.5, restoredIngredients[0].amount, 0.001)
        assertEquals("l", restoredIngredients[0].unit)

        assertEquals("Mąka", restoredIngredients[1].name)
        assertEquals(250.0, restoredIngredients[1].amount, 0.001)
        assertEquals("g", restoredIngredients[1].unit)
    }
}
