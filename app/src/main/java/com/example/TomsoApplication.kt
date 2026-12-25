package com.example

import android.app.Application
import com.example.data.TomsoDatabase
import com.example.data.TomsoRepository

class TomsoApplication : Application() {
    lateinit var repository: TomsoRepository
        private set

    override fun onCreate() {
        super.onCreate()
        val database = TomsoDatabase.getInstance(this)
        repository = TomsoRepository(database.dao())
    }
}
