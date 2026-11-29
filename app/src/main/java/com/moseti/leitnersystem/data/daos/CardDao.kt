package com.moseti.leitnersystem.data.daos

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.moseti.leitnersystem.data.entities.BoxNumber
import com.moseti.leitnersystem.data.entities.Card
import kotlinx.coroutines.flow.Flow

@Dao
interface CardDao {
    @Insert
    suspend fun createCard(card: Card)

    @Query("SELECT * FROM card WHERE deckId = :deckId")
    fun observeCardsByDeck(deckId: String) : Flow<List<Card>>

    @Query("DELETE FROM card WHERE cardId = :cardId")
    suspend fun deleteCardById(cardId: String)

    // A card is due when its dueAt is less than or equal to the current time.
    @Query("SELECT * FROM card WHERE deckId = :deckId AND dueAt <= :now")
    fun observeDueCardsCount(deckId: String, now: Long): Flow<List<Card>>

    @Query("SELECT * FROM card WHERE deckId = :deckId AND dueAt <= :now ORDER BY dueAt DESC LIMIT 1")
    fun observeNextCardDue(deckId: String, now: Long) : Flow<Card?>

    @Query("UPDATE card SET box = :box, dueAt = :dueAt WHERE cardId = :cardId")
    suspend fun updateCardSchedule(cardId: String, box: BoxNumber, dueAt: Long)

    data class DeckWithDueCount(val id: String, val name: String, val dueCount: Int)

    @Query("""SELECT deck.deckId AS id, deck.deckName AS name, COUNT(card.cardId) AS dueCount
        FROM deck
        LEFT JOIN card ON card.deckId = deck.deckId AND card.dueAt <= :now
        GROUP BY deck.deckId
    """)
    fun observeCardsWithDueCount(now: Long): Flow<List<DeckWithDueCount>>
}
