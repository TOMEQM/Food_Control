package com.example.gymapp2.utils

import android.content.Context
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.codescanner.GmsBarcodeScannerOptions
import com.google.mlkit.vision.codescanner.GmsBarcodeScanning
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

// ingerencja AI: Klasa pomocnicza obsługująca skanowanie kodów kreskowych oraz API Open Food Facts
object BarcodeScannerHelper {

    // ingerencja AI: Metoda uruchamiająca skaner Google Code Scanner
    fun scanBarcode(
        context: Context,
        onSuccess: (String) -> Unit,
        onCanceled: () -> Unit = {},
        onFailure: (Exception) -> Unit = {}
    ) {
        val options = GmsBarcodeScannerOptions.Builder()
            .setBarcodeFormats(
                Barcode.FORMAT_EAN_13,
                Barcode.FORMAT_EAN_8,
                Barcode.FORMAT_UPC_A,
                Barcode.FORMAT_UPC_E
            )
            .build()

        val scanner = GmsBarcodeScanning.getClient(context, options)

        scanner.startScan()
            .addOnSuccessListener { barcode ->
                val rawValue = barcode.rawValue
                if (!rawValue.isNullOrEmpty()) {
                    onSuccess(rawValue)
                }
            }
            .addOnCanceledListener {
                onCanceled()
            }
            .addOnFailureListener { e ->
                onFailure(e)
            }
    }

    // ingerencja AI: Pobieranie nazwy produktu w tle z API Open Food Facts na podstawie kodu EAN
    suspend fun fetchProductNameFromOpenFoodFacts(barcode: String): String? {
        return withContext(Dispatchers.IO) {
            try {
                val urlString = "https://world.openfoodfacts.org/api/v2/product/$barcode.json"
                val url = URL(urlString)
                val connection = url.openConnection() as HttpURLConnection
                connection.requestMethod = "GET"
                connection.connectTimeout = 5000
                connection.readTimeout = 5000
                connection.setRequestProperty("User-Agent", "FoodControl - AndroidApp - Version 1.0")

                if (connection.responseCode == 200) {
                    val stream = connection.inputStream
                    val jsonText = stream.bufferedReader().use { it.readText() }
                    val jsonObject = JSONObject(jsonText)

                    if (jsonObject.optInt("status", 0) == 1) {
                        val productObj = jsonObject.optJSONObject("product")
                        if (productObj != null) {
                            val namePl = productObj.optString("product_name_pl")
                            val nameGeneral = productObj.optString("product_name")
                            val brand = productObj.optString("brands")

                            val productName = when {
                                namePl.isNotBlank() -> namePl
                                nameGeneral.isNotBlank() -> nameGeneral
                                else -> null
                            }

                            if (productName != null) {
                                return@withContext if (brand.isNotBlank() && !productName.lowercase().contains(brand.lowercase())) {
                                    "$brand $productName"
                                } else {
                                    productName
                                }
                            }
                        }
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
            null
        }
    }
}
