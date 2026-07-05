package com.kinconnectai.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface CognitiveDailyDao {

    @Query("SELECT * FROM cognitive_daily ORDER BY dateEpochDay DESC LIMIT :limit")
    fun observeRecent(limit: Int): Flow<List<CognitiveDailyEntity>>

    @Query("SELECT COUNT(*) FROM cognitive_daily")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(entries: List<CognitiveDailyEntity>)
}
