package com.moseti.leitnersystem.data.daos

import com.moseti.leitnersystem.data.AppDatabase
import com.moseti.leitnersystem.data.entities.BoxNumber
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Before
import org.junit.Test

class CardDaoTest {
    private lateinit var db: AppDatabase
    private lateinit var deckDao: DeckDao
    private lateinit var cardDao: CardDao

    @Before
    fun setUp() {
        db = createTestDb()
        deckDao = db.deckDao()
        cardDao = db.cardDao()
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun insertCards_observeAllInsertedCards() = runTest {
        val decks = listOf(deckOne, deckTwo, deckThree)
        for(deck in decks) {
            deckDao.createDeck(deck)
        }

        val cards = setOf(cardOneDeckOne, cardTwoDeckOne, cardThreeDeckOne, cardOneDeckTwo, cardTwoDeckTwo, cardThreeDeckTwo)

        for(card in cards) {
            cardDao.createCard(card)
        }

        assertEquals(listOf(cardOneDeckOne, cardTwoDeckOne, cardThreeDeckOne), cardDao.observeCardsByDeck(cardOneDeckOne.deckId).first())
        assertEquals(listOf(cardOneDeckTwo, cardTwoDeckTwo, cardThreeDeckTwo), cardDao.observeCardsByDeck(cardOneDeckTwo.deckId).first())
    }

    @Test
    fun deleteCard_seeIfCardDeleted() = runTest {
        deckDao.createDeck(sampleDeck("000", "000"))

        val card  = sampleCard("0000", "000", "ppp", "www, " +
                "", BoxNumber.ONE, System.currentTimeMillis())
        cardDao.createCard(card)

        cardDao.deleteCardById("0000")
        assertNotEquals(listOf(card), cardDao.observeCardsByDeck("000").first())
    }

    @Test
    fun getDueCards_returnDueCards() = runTest {
        val decks = listOf(deckOne, deckTwo, deckThree)
        for(deck in decks) {
            deckDao.createDeck(deck)
        }

        val cards = setOf(cardOneDeckOne, cardTwoDeckOne)
        val cards2 = setOf(cardOneDeckTwo, cardTwoDeckTwo, cardThreeDeckTwo)

        for(card in cards) {
            cardDao.createCard(card)
        }

        assertEquals(cards, cardDao.observeDueCardsCount(deck1Id, pm5pm).first().toSet())
    }

    @Test
    fun nextDueCards_getNextDue() = runTest {
        val decks = listOf(deckOne, deckTwo, deckThree)
        for(deck in decks) {
            deckDao.createDeck(deck)
        }

        val cards = setOf(cardOneDeckOne, cardTwoDeckOne, cardThreeDeckOne)
        val cards2 = setOf(cardOneDeckTwo, cardTwoDeckTwo, cardThreeDeckTwo)

        for(card in cards) {
            cardDao.createCard(card)
        }

        assertEquals(cardTwoDeckOne, cardDao.observeNextCardDue(deck1Id, pm5pm).first())
    }

    @Test
    fun updateCardSchedule_checkNewSchedule() = runTest {
        val decks = listOf(deckOne, deckTwo, deckThree)
        for(deck in decks) {
            deckDao.createDeck(deck)
        }

        val cards = setOf(cardOneDeckOne, cardTwoDeckOne)
        val cards2 = setOf(cardOneDeckTwo, cardTwoDeckTwo, cardThreeDeckTwo)

        for(card in cards) {
            cardDao.createCard(card)
        }

        for(cards in cards2) {
            cardDao.createCard(cards)
        }

        assertEquals(cardTwoDeckOne, cardDao.observeNextCardDue(deck1Id, pm5pm).first())

        cardDao.updateCardSchedule(card2Card, BoxNumber.TWO, pm6pm)

        assertNotEquals(cardTwoDeckOne, cardDao.observeNextCardDue(deck1Id, pm5pm).first())
    }

    @Test
    fun getCardsWithDueCount_returnsDeckWithDueCount() = runTest {
        val decks = listOf(deckOne, deckTwo, deckThree)
        for(deck in decks) {
            deckDao.createDeck(deck)
        }

        val cards = setOf(cardOneDeckOne, cardTwoDeckOne)
        val cards2 = setOf(cardOneDeckTwo, cardTwoDeckTwo, cardThreeDeckTwo)

        for(card in cards) {
            cardDao.createCard(card)
        }

        for(cards in cards2) {
            cardDao.createCard(cards)
        }

        assertEquals(3,cardDao.observeCardsWithDueCount(pm6pm).first().size)

    }

}