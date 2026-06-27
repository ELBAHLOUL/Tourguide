package com.example.data.dao

import androidx.room.*
import com.example.data.model.TrailEntity
import com.example.data.model.TrailImageEntity
import com.example.data.model.UserEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface TrailDao {
    @Query("SELECT * FROM TrailTable ORDER BY dateCreated DESC")
    fun getAllTrails(): Flow<List<TrailEntity>>

    @Query("SELECT * FROM TrailTable WHERE id = :id LIMIT 1")
    fun getTrailById(id: Int): Flow<TrailEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTrail(trail: TrailEntity): Long

    @Update
    suspend fun updateTrail(trail: TrailEntity)

    @Delete
    suspend fun deleteTrail(trail: TrailEntity)

    @Query("DELETE FROM TrailTable")
    suspend fun deleteAllTrails()
}

@Dao
interface TrailImageDao {
    @Query("SELECT * FROM ImageTable WHERE trailId = :trailId")
    fun getImagesForTrail(trailId: Int): Flow<List<TrailImageEntity>>

    @Query("SELECT * FROM ImageTable WHERE trailId = :trailId")
    suspend fun getImagesForTrailList(trailId: Int): List<TrailImageEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTrailImage(image: TrailImageEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTrailImages(images: List<TrailImageEntity>)

    @Query("DELETE FROM ImageTable WHERE trailId = :trailId")
    suspend fun deleteImagesForTrail(trailId: Int)
}

@Dao
interface UserDao {
    @Query("SELECT * FROM UserTable WHERE id = 1 LIMIT 1")
    fun getUserProfile(): Flow<UserEntity?>

    @Query("SELECT * FROM UserTable WHERE id = 1 LIMIT 1")
    suspend fun getUserProfileDirect(): UserEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: UserEntity)
}
