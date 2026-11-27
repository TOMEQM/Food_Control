package com.example.gymapp2

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.gymapp2.data.AppDatabase
import com.example.gymapp2.data.Product
import com.example.gymapp2.data.ProductDao
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.time.LocalDate

@RunWith(AndroidJUnit4::class)
class ProductDaoTest {

    private lateinit var database: AppDatabase
    private lateinit var productDao: ProductDao

    @Before
    fun createDb() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java).build()
        productDao = database.productDao()
    }

    @After
    fun closeDb() {
        database.close()
    }

    @Test
    fun testInsertAndReadProduct() = runBlocking {
        val product = Product(name = "Mleko Łowickie", expirationDate = LocalDate.now())
        productDao.insertProduct(product)

        val products = productDao.getAllProducts().first()

        assertEquals(1, products.size)
        assertEquals("Mleko Łowickie", products[0].name)
    }

    @Test
    fun testUpdateNotificationFlags() = runBlocking {
        val product = Product(name = "Ser Twarogowy", expirationDate = LocalDate.now())
        productDao.insertProduct(product)

        val inserted = productDao.getAllProducts().first()[0]
        val updatedProduct = inserted.copy(notified3DaysBefore = true, notifiedExpired = true)

        productDao.updateProduct(updatedProduct)

        val result = productDao.getAllProducts().first()[0]

        assertTrue(result.notified3DaysBefore)
        assertTrue(result.notifiedExpired)
    }

    @Test
    fun testDeleteProduct() = runBlocking {
        val product = Product(name = "Szynka", expirationDate = LocalDate.now())
        productDao.insertProduct(product)

        val inserted = productDao.getAllProducts().first()[0]
        productDao.deleteProduct(inserted)

        val result = productDao.getAllProducts().first()

        assertTrue(result.isEmpty())
    }
}
