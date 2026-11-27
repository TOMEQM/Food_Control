package com.example.gymapp2.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "custom_recipes")
data class RecipeEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val title: String,
    val prepTime: String,
    val instructions: String,
    val ingredients: List<RecipeIngredient>
)
