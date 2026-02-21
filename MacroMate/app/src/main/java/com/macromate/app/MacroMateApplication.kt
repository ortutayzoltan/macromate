package com.macromate.app

import android.app.Application
import com.macromate.app.data.db.MacroMateDatabase

class MacroMateApplication : Application() {
    
    val database: MacroMateDatabase by lazy {
        MacroMateDatabase.getDatabase(this)
    }
    
    override fun onCreate() {
        super.onCreate()
        // Pre-initialize the database
        database
    }
}