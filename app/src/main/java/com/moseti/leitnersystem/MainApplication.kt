package com.moseti.leitnersystem

import android.app.Application
import com.moseti.leitnersystem.data.AppDatabase

class MainApplication : Application() {
    private val database by lazy { AppDatabase.getDatabase(this) }

    // initialize repository

}