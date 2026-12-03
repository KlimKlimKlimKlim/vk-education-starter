package ru.klimtrofimov.vkeducationstarter.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

// Списки скриншотов хранятся строкой с разделителем \n, чтобы не добавлять TypeConverter.
@Entity(tableName = "app_details")
data class AppDetailsEntity(
    @PrimaryKey val id: String,
    val name: String,
    val developer: String,
    val category: String,
    val ageRating: Int?,
    val sizeMb: Float?,
    val iconKey: String,
    val iconUrl: String?,
    val screenshotKeys: String,
    val screenshotUrls: String,
    val description: String,
    val isInWishlist: Boolean = false,
)
