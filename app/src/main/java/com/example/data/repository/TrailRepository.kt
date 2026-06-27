package com.example.data.repository

import com.example.data.dao.TrailDao
import com.example.data.dao.TrailImageDao
import com.example.data.dao.UserDao
import com.example.data.model.TrailEntity
import com.example.data.model.TrailImageEntity
import com.example.data.model.UserEntity
import kotlinx.coroutines.flow.Flow

class TrailRepository(
    private val trailDao: TrailDao,
    private val trailImageDao: TrailImageDao,
    private val userDao: UserDao
) {
    val allTrails: Flow<List<TrailEntity>> = trailDao.getAllTrails()
    val userProfile: Flow<UserEntity?> = userDao.getUserProfile()

    fun getTrailById(id: Int): Flow<TrailEntity?> = trailDao.getTrailById(id)

    fun getImagesForTrail(trailId: Int): Flow<List<TrailImageEntity>> =
        trailImageDao.getImagesForTrail(trailId)

    suspend fun getImagesForTrailList(trailId: Int): List<TrailImageEntity> =
        trailImageDao.getImagesForTrailList(trailId)

    suspend fun insertTrail(trail: TrailEntity): Long =
        trailDao.insertTrail(trail)

    suspend fun updateTrail(trail: TrailEntity) =
        trailDao.updateTrail(trail)

    suspend fun deleteTrail(trail: TrailEntity) =
        trailDao.deleteTrail(trail)

    suspend fun insertTrailImages(images: List<TrailImageEntity>) =
        trailImageDao.insertTrailImages(images)

    suspend fun deleteImagesForTrail(trailId: Int) =
        trailImageDao.deleteImagesForTrail(trailId)

    suspend fun insertUser(user: UserEntity) =
        userDao.insertUser(user)

    suspend fun getUserProfileDirect(): UserEntity? =
        userDao.getUserProfileDirect()

    suspend fun clearAllData() {
        trailDao.deleteAllTrails()
    }
}
