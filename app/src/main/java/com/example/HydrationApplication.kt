package com.example

import android.app.Application
import com.example.data.AppDatabase
import com.example.data.HydrationRepository

class HydrationApplication : Application() {
    val database by lazy { AppDatabase.getDatabase(this) }
    val repository by lazy { HydrationRepository(database.hydrationDao()) }
}
