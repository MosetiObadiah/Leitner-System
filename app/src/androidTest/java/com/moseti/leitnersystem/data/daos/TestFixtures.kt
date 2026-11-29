package com.moseti.leitnersystem.data.daos

import android.content.Context
import androidx.room.Room
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import androidx.test.core.app.ApplicationProvider
import com.moseti.leitnersystem.data.AppDatabase
import com.moseti.leitnersystem.data.entities.BoxNumber
import com.moseti.leitnersystem.data.entities.Card
import com.moseti.leitnersystem.data.entities.Deck
import java.util.UUID

fun createTestDb(): AppDatabase {
    val context = ApplicationProvider.getApplicationContext<Context>()
    return Room.inMemoryDatabaseBuilder<AppDatabase>(context)
        .setDriver(BundledSQLiteDriver())
        .build()
}

//Write the DAO test with three decks
//one with due cards, one with only future cards, and one empty.
//All three should appear, with counts of, say, 2, 0 and 0.
//Then insert cards exactly on the boundary time to confirm that "at now" counts as due.

fun newId() = UUID.randomUUID().toString()
fun sampleDeck(
    deckId: String,
    deckName: String
) = Deck(
    deckId = deckId,
    deckName = deckName
)

fun sampleCard(
    cardId: String ,
    deckId: String,
    front: String,
    back: String,
    box: BoxNumber = BoxNumber.ONE,
    dueAt: Long
) = Card(
    cardId = cardId,
    deckId = deckId,
    front = front,
    back = back,
    box = box,
    dueAt = dueAt
)

// future deck and cards
val deck1Id = newId()
val card1Card = newId()
val card2Card = newId()
val card3Card = newId()

val pm4pm = 1795957200000
val pm5pm = 1795960800000
val pm6pm = 1795964400000

val deckOne = sampleDeck(deck1Id, "Russian Alphabet")
val cardOneDeckOne = sampleCard(card1Card, deck1Id, "what is Б б in English?",
    "Like \"b\" in bat", box = BoxNumber.ONE, pm4pm
)
val cardTwoDeckOne = sampleCard(card2Card, deck1Id, "what is Ж ж in English?",
    "Like \"s\" in measure or pleasure ", box = BoxNumber.ONE, pm5pm
)
val cardThreeDeckOne = sampleCard(card3Card, deck1Id, "what is Й й in English?",
    "like \"y\" in boy or toy", box = BoxNumber.ONE, pm6pm
)


// due deck and cards
val deck2Id = newId()
val card1Carddeck2 = newId()
val card2Carddeck2 = newId()
val card3Carddeck2 = newId()

val pm1pm = 1795946400000L
val pm12pm = 1795942800000L
val pm05am = 1795917600000L


val deckTwo = sampleDeck(deck2Id, "Linux df command")
val cardOneDeckTwo = sampleCard(card1Carddeck2, deck2Id, "What is the df command used for?",
    "Report file system disk space usage", box = BoxNumber.ONE, pm4pm
)
val cardTwoDeckTwo = sampleCard(card2Carddeck2, deck2Id, "what does this option do? 'df -a'",
    "List [a]ll filesystems, + unreadable, duplicates, pseudo, and inaccessible.", box = BoxNumber.ONE, pm5pm
)
val cardThreeDeckTwo = sampleCard(card3Carddeck2, deck2Id, "How do you do to see total disk usage?",
    "df --total", box = BoxNumber.ONE, pm4pm
)


val deck3Id = newId()
val deckThree = sampleDeck(deck3Id, "Mechanical Keyboards")
