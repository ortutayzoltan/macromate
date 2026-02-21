package com.macromate.app.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.macromate.app.data.db.dao.DailyTargetDao
import com.macromate.app.data.db.dao.FoodItemDao
import com.macromate.app.data.db.dao.FoodLogEntryDao
import com.macromate.app.data.db.entity.DailyTargetEntity
import com.macromate.app.data.db.entity.FoodItemEntity
import com.macromate.app.data.db.entity.FoodLogEntryEntity
import com.macromate.app.data.seed.DefaultFoods
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        FoodItemEntity::class,
        FoodLogEntryEntity::class,
        DailyTargetEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class MacroMateDatabase : RoomDatabase() {
    
    abstract fun foodItemDao(): FoodItemDao
    abstract fun foodLogEntryDao(): FoodLogEntryDao
    abstract fun dailyTargetDao(): DailyTargetDao
    
    companion object {
        @Volatile
        private var INSTANCE: MacroMateDatabase? = null
        
        fun getDatabase(context: Context): MacroMateDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    MacroMateDatabase::class.java,
                    "macromate_database"
                )
                    .addCallback(DatabaseCallback())
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
    
    private class DatabaseCallback : Callback() {
        override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)
            INSTANCE?.let { database ->
                CoroutineScope(Dispatchers.IO).launch {
                    populateDatabase(database)
                }
            }
        }
        
        private suspend fun populateDatabase(database: MacroMateDatabase) {
            // Insert default foods
            database.foodItemDao().insertAll(DefaultFoods.getDefaultFoods())
            
            // Insert default daily targets
            database.dailyTargetDao().upsert(DailyTargetEntity())
        }
    }
}