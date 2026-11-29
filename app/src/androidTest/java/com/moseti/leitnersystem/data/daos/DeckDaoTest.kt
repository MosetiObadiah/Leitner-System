package com.moseti.leitnersystem.data.daos

import com.moseti.leitnersystem.data.AppDatabase
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

class DeckDaoTest {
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
    fun insertDecks_allDecksPresent() = runTest {
        val decks = listOf(deckOne, deckTwo, deckThree, sampleDeck("000000", "testDeck"))
        for(deck in decks) {
            deckDao.createDeck(deck)
        }

        assertEquals(decks, deckDao.observeAllDecks().first())
    }

    @Test
    fun deleteDeckByID_checkWhetherDeckIsDeleted() = runTest {
        val decks = listOf(deckOne, deckTwo, deckThree, sampleDeck("000000", "testDeck"))
        for(deck in decks) {
            deckDao.createDeck(deck)
        }

        deckDao.deleteDeckById("000000")

        val finalDecks = listOf(deckOne, deckTwo, deckThree)
        assertEquals(finalDecks, deckDao.observeAllDecks().first())
    }
}