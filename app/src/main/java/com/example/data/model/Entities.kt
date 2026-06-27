package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.ForeignKey
import androidx.room.Index

@Entity(tableName = "TrailTable")
data class TrailEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val parkName: String,
    val description: String,
    val distance: Double,     // in kilometers (standard unit)
    val duration: Double,     // in hours
    val elevation: Double,    // in meters (standard unit)
    val gpxPath: String?,
    val dateCreated: Long = System.currentTimeMillis(),
    val isFavorite: Boolean = false,
    val pdfPath: String? = null // Track if a PDF has been generated
)

@Entity(
    tableName = "ImageTable",
    foreignKeys = [
        ForeignKey(
            entity = TrailEntity::class,
            parentColumns = ["id"],
            childColumns = ["trailId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["trailId"])]
)
data class TrailImageEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val trailId: Int,
    val imageUri: String,
    val captionText: String
)

@Entity(tableName = "UserTable")
data class UserEntity(
    @PrimaryKey val id: Int = 1, // Only one profile saved locally
    val guideName: String,
    val guideLevel: String
)
