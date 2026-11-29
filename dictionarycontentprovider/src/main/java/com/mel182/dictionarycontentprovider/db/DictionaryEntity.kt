package com.mel182.dictionarycontentprovider.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity
data class DictionaryEntity(
    val word:String,
    val definition: String,
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0
)