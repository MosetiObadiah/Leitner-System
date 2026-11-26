package com.moseti.leitnersystem.data.entities

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.ForeignKey.Companion.CASCADE
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "card",
    foreignKeys = [
        ForeignKey(
            entity = Deck::class,
            parentColumns = ["deckId"],
            childColumns = ["deckId"],
            onDelete = CASCADE
        )
    ],
    indices = [Index("deckId")]
)
data class Card(
    @PrimaryKey
    val cardId: String,
    val deckId: String,
    val isFront: Boolean,
    val isBack: Boolean,
    val box: BoxNumber = BoxNumber.ONE,
    val dueAt: Long
)


enum class BoxNumber {
    ONE,
    TWO,
    THREE,
    FOUR,
    FIVE
}