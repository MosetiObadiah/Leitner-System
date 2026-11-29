package com.moseti.leitnersystem.data.daos

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.moseti.leitnersystem.data.entities.Deck
import kotlinx.coroutines.flow.Flow

@Dao
interface DeckDao {
    @Insert
    suspend fun createDeck(deck: Deck)

    @Query("SELECT * FROM deck")
    fun observeAllDecks() : Flow<List<Deck>>

    @Query("DELETE FROM deck WHERE deckId = :deckId")
    suspend fun deleteDeckById(deckId: String)
}