package com.example.viewmodel

import android.app.Application
import android.content.Context
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.database.AppDatabase
import com.example.data.model.TrailEntity
import com.example.data.model.TrailImageEntity
import com.example.data.model.UserEntity
import com.example.data.preference.AppPreferences
import com.example.data.repository.TrailRepository
import com.example.service.PdfGenerator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.io.File
import java.io.FileOutputStream

class SummitBerberViewModel(application: Application) : AndroidViewModel(application) {
    private val database = AppDatabase.getDatabase(application)
    private val repository = TrailRepository(
        database.trailDao(),
        database.trailImageDao(),
        database.userDao()
    )
    private val prefs = AppPreferences(application)

    // UI States
    val allTrails: StateFlow<List<TrailEntity>> = repository.allTrails
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val userProfile: StateFlow<UserEntity?> = repository.userProfile
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    // Unit Preference States
    private val _useKilometers = MutableStateFlow(prefs.useKilometers)
    val useKilometers: StateFlow<Boolean> = _useKilometers.asStateFlow()

    private val _useMeters = MutableStateFlow(prefs.useMeters)
    val useMeters: StateFlow<Boolean> = _useMeters.asStateFlow()

    fun toggleKilometers(value: Boolean) {
        prefs.useKilometers = value
        _useKilometers.value = value
    }

    fun toggleMeters(value: Boolean) {
        prefs.useMeters = value
        _useMeters.value = value
    }

    // User profile actions
    fun saveUserProfile(name: String, level: String) {
        viewModelScope.launch {
            repository.insertUser(UserEntity(id = 1, guideName = name, guideLevel = level))
        }
    }

    // Helper to format Distance dynamically in UI or PDF
    fun formatDistance(km: Double): String {
        return if (useKilometers.value) {
            val formatted = String.format("%.2f", km)
            "$formatted km"
        } else {
            val miles = km * 0.621371
            val formatted = String.format("%.2f", miles)
            "$formatted mi"
        }
    }

    // Helper to format Elevation dynamically in UI or PDF
    fun formatElevation(m: Double): String {
        return if (useMeters.value) {
            "${m.toInt()} m"
        } else {
            val feet = m * 3.28084
            "${feet.toInt()} ft"
        }
    }

    // Save Trail + images
    fun saveTrail(
        title: String,
        parkName: String,
        description: String,
        distanceKm: Double,
        durationHours: Double,
        elevationMeters: Double,
        gpxUri: Uri?,
        imagesWithCaptions: List<Pair<Uri, String>>,
        onComplete: (Boolean) -> Unit
    ) {
        viewModelScope.launch {
            try {
                // Copy GPX to internal storage if present
                var localGpxPath: String? = null
                gpxUri?.let { uri ->
                    localGpxPath = saveFileToInternalStorage(getApplication(), uri, "gpx", "route_${System.currentTimeMillis()}.gpx")
                }

                // Insert Trail first to get generated ID
                val trailId = repository.insertTrail(
                    TrailEntity(
                        title = title,
                        parkName = parkName,
                        description = description,
                        distance = distanceKm,
                        duration = durationHours,
                        elevation = elevationMeters,
                        gpxPath = localGpxPath
                    )
                ).toInt()

                // Copy and save images
                val imageEntities = imagesWithCaptions.mapNotNull { (uri, caption) ->
                    val localPath = saveImageToInternalStorage(getApplication(), uri)
                    if (localPath != null) {
                        TrailImageEntity(
                            trailId = trailId,
                            imageUri = "file://$localPath",
                            captionText = caption
                        )
                    } else null
                }

                if (imageEntities.isNotEmpty()) {
                    repository.insertTrailImages(imageEntities)
                }

                onComplete(true)
            } catch (e: Exception) {
                e.printStackTrace()
                onComplete(false)
            }
        }
    }

    // Toggle favorite status
    fun toggleFavorite(trail: TrailEntity) {
        viewModelScope.launch {
            repository.updateTrail(trail.copy(isFavorite = !trail.isFavorite))
        }
    }

    // Delete a trail
    fun deleteTrail(trail: TrailEntity) {
        viewModelScope.launch {
            trail.pdfPath?.let { path ->
                val file = File(path)
                if (file.exists()) {
                    file.delete()
                }
            }
            repository.deleteTrail(trail)
        }
    }

    // Fetch images of a specific trail as direct flow
    fun getImagesForTrail(trailId: Int) = repository.getImagesForTrail(trailId)

    // Generate PDF for a trail
    fun generatePdf(trail: TrailEntity, onComplete: (String?) -> Unit) {
        viewModelScope.launch {
            try {
                val images = repository.getImagesForTrailList(trail.id)
                val user = repository.getUserProfileDirect() ?: UserEntity(guideName = "", guideLevel = "")
                
                val distanceLabel = formatDistance(trail.distance)
                val elevationLabel = formatElevation(trail.elevation)

                val pdfFile = PdfGenerator.generateTrailPdf(
                    context = getApplication(),
                    trail = trail,
                    images = images,
                    guideName = user.guideName,
                    guideLevel = user.guideLevel,
                    distanceLabel = distanceLabel,
                    elevationLabel = elevationLabel
                )

                if (pdfFile != null && pdfFile.exists()) {
                    // Update trail with PDF path in database
                    repository.updateTrail(trail.copy(pdfPath = pdfFile.absolutePath))
                    onComplete(pdfFile.absolutePath)
                } else {
                    onComplete(null)
                }
            } catch (e: Exception) {
                e.printStackTrace()
                onComplete(null)
            }
        }
    }

    // Clear all trails
    fun clearAllData() {
        viewModelScope.launch {
            // Delete all generated PDFs first
            allTrails.value.forEach { trail ->
                trail.pdfPath?.let { path ->
                    val file = File(path)
                    if (file.exists()) {
                        file.delete()
                    }
                }
            }
            // Delete copied images
            val imagesDir = File(getApplication<Application>().filesDir, "trail_images")
            if (imagesDir.exists()) {
                imagesDir.deleteRecursively()
            }
            // Delete GPX routes
            val gpxDir = File(getApplication<Application>().filesDir, "gpx")
            if (gpxDir.exists()) {
                gpxDir.deleteRecursively()
            }
            repository.clearAllData()
        }
    }

    // Internal file copying helpers
    private fun saveImageToInternalStorage(context: Context, uri: Uri): String? {
        return try {
            val resolver = context.contentResolver
            val inputStream = resolver.openInputStream(uri) ?: return null
            
            val directory = File(context.filesDir, "trail_images")
            if (!directory.exists()) {
                directory.mkdirs()
            }
            val file = File(directory, "img_${System.currentTimeMillis()}_${(100..999).random()}.jpg")
            val outputStream = FileOutputStream(file)
            
            val buffer = ByteArray(4096)
            var read: Int
            while (inputStream.read(buffer).also { read = it } != -1) {
                outputStream.write(buffer, 0, read)
            }
            inputStream.close()
            outputStream.flush()
            outputStream.close()
            
            file.absolutePath
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    private fun saveFileToInternalStorage(context: Context, uri: Uri, folder: String, targetFileName: String): String? {
        return try {
            val resolver = context.contentResolver
            val inputStream = resolver.openInputStream(uri) ?: return null
            
            val directory = File(context.filesDir, folder)
            if (!directory.exists()) {
                directory.mkdirs()
            }
            val file = File(directory, targetFileName)
            val outputStream = FileOutputStream(file)
            
            val buffer = ByteArray(4096)
            var read: Int
            while (inputStream.read(buffer).also { read = it } != -1) {
                outputStream.write(buffer, 0, read)
            }
            inputStream.close()
            outputStream.flush()
            outputStream.close()
            
            file.absolutePath
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
}
