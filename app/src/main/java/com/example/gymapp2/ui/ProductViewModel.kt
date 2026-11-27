package com.example.gymapp2.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.gymapp2.data.AppDatabase
import com.example.gymapp2.data.Product
import com.example.gymapp2.data.RecipeEntity
import com.example.gymapp2.notifications.NotificationHelper
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate

class ProductViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getDatabase(application)
    private val productDao = db.productDao()
    private val recipeDao = db.recipeDao()

    val products: StateFlow<List<Product>> = productDao.getAllProducts()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val customRecipes: StateFlow<List<RecipeEntity>> = recipeDao.getAllCustomRecipes()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun addProduct(name: String, expirationDate: LocalDate) {
        viewModelScope.launch {
            productDao.insertProduct(
                Product(
                    name = name,
                    expirationDate = expirationDate,
                    notified3DaysBefore = false, // ingerencja AI: Inicjalizacja flagi
                    notifiedExpired = false       // ingerencja AI: Inicjalizacja flagi
                )
            )
            NotificationHelper.triggerImmediateCheck(getApplication())
        }
    }

    fun updateProduct(product: Product) {
        viewModelScope.launch {
            productDao.updateProduct(
                product.copy(
                    notified3DaysBefore = false, // ingerencja AI: Resetowanie flagi przy edycji
                    notifiedExpired = false       // ingerencja AI: Resetowanie flagi przy edycji
                )
            )
            NotificationHelper.triggerImmediateCheck(getApplication())
        }
    }

    fun deleteProduct(product: Product) {
        viewModelScope.launch {
            productDao.deleteProduct(product)
        }
    }

    fun addCustomRecipe(recipe: RecipeEntity) {
        viewModelScope.launch {
            recipeDao.insertRecipe(recipe)
        }
    }

    fun updateCustomRecipe(recipe: RecipeEntity) {
        viewModelScope.launch {
            recipeDao.updateRecipe(recipe)
        }
    }

    fun deleteCustomRecipe(recipe: RecipeEntity) {
        viewModelScope.launch {
            recipeDao.deleteRecipe(recipe)
        }
    }
}
