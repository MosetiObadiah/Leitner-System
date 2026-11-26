package com.moseti.leitnersystem.data.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "deck")
data class Deck(
    @PrimaryKey
    val deckId: String,
    val deckName: String
)
