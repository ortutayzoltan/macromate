package com.macromate.app.data.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.macromate.app.data.db.entity.DailyTargetEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface DailyTargetDao {
    
    @Query("SELECT * FROM daily_targets WHERE id = 1")
    fun getTarget(): Flow<DailyTargetEntity?>
    
    @Query("SELECT * FROM daily_targets WHERE id = 1")
    suspend fun getTargetOnce(): DailyTargetEntity?
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(target: DailyTargetEntity)
}