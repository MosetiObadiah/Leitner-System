package com.moseti.leitnersystem.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.moseti.leitnersystem.data.daos.CardDao
import com.moseti.leitnersystem.data.daos.DeckDao
import com.moseti.leitnersystem.data.entities.Card
import com.moseti.leitnersystem.data.entities.Deck

@Database(
    entities = [
        Deck::class,
        Card::class
    ],
    version = 1,
    exportSchema = true
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun cardDao() : CardDao
    abstract fun deckDao() : DeckDao

    companion object {
        @Volatile
        private var instance: AppDatabase? = null

        fun getDatabase(context: Context) : AppDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "leitner_system_db"
                ).build().also { instance = it }
            }
    }
}