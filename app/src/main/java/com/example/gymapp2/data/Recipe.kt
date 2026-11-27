package com.example.gymapp2.data

data class Recipe(
    val id: Int,
    val title: String,
    val description: String,
    val prepTime: String,
    val keywords: List<String>,
    val ingredients: List<String>,
    val instructions: List<String>,
    val searchQuery: String
)
