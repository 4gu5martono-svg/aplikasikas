package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "assets")
data class AssetEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val category: String, // "Properti", "Kendaraan", "Elektronik", etc.
    val value: Double,
    val purchaseDate: String, // YYYY-MM-DD
    val location: String, // "Ruang Tamu", "Dapur", etc.
    val condition: String // "Sangat Baik", "Baik", etc.
)
