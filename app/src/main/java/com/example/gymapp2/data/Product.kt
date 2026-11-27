package com.example.gymapp2.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.LocalDate

@Entity(tableName = "products")
data class Product(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val name: String,
    val expirationDate: LocalDate,
    val notified3DaysBefore: Boolean = false, // ingerencja AI: Flaga zapobiegająca ponownemu wysyłaniu powiadomienia
    val notifiedExpired: Boolean = false       // ingerencja AI: Flaga zapobiegająca ponownemu wysyłaniu powiadomienia
)
