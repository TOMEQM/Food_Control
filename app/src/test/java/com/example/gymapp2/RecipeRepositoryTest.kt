package com.example.gymapp2

import com.example.gymapp2.data.Product
import com.example.gymapp2.data.RecipeEntity
import com.example.gymapp2.data.RecipeIngredient
import com.example.gymapp2.data.RecipeRepository
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class RecipeRepositoryTest {

    @Test
    fun testGetSuggestedRecipesWithMatchingProducts() {
        val products = listOf(
            Product(id = 1, name = "Mleko", expirationDate = LocalDate.now())
        )

        val customRecipes = listOf(
            RecipeEntity(
                id = 1,
                title = "Własny koktajl",
                prepTime = "5 min",
                instructions = "Zblenduj mleko.",
                ingredients = listOf(RecipeIngredient(name = "Mleko", amount = 0.5, unit = "l"))
            )
        )

        val suggested = RecipeRepository.getSuggestedRecipes(products, customRecipes)

        assertTrue(suggested.isNotEmpty())
        assertEquals("Własny koktajl", suggested[0].title)
    }

    @Test
    fun testGetSuggestedRecipesEmptyProducts() {
        val suggested = RecipeRepository.getSuggestedRecipes(emptyList(), emptyList())
        assertEquals(RecipeRepository.sampleRecipes.size, suggested.size)
    }
}
