package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface MilestoneDao {
    @Query("SELECT * FROM milestones ORDER BY targetEpochDay ASC, id ASC")
    fun observeAll(): Flow<List<MilestoneEntity>>

    @Query("SELECT * FROM milestones ORDER BY targetEpochDay ASC, id ASC")
    suspend fun getAllOnce(): List<MilestoneEntity>

    @Query("SELECT * FROM milestones WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): MilestoneEntity?

    @Query("SELECT * FROM milestones WHERE id = :id LIMIT 1")
    fun observeById(id: Long): Flow<MilestoneEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: MilestoneEntity): Long

    @Update
    suspend fun update(entity: MilestoneEntity)

    @Query("DELETE FROM milestones WHERE id = :id")
    suspend fun deleteById(id: Long)
}
