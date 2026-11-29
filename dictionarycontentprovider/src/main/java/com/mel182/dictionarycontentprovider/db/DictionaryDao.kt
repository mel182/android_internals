package com.mel182.dictionarycontentprovider.db

import android.database.Cursor
import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert

@Dao
interface DictionaryDao {

    @Upsert //with '@Upsert' the word will be replaced automatically if it already exists
    suspend fun insertAll(words: List<DictionaryEntity>)

    @Query("select count(*) from dictionaryentity")
    suspend fun getCount(): Long

    @Query("select * from dictionaryentity")
    fun getAll(): Cursor // A 'cursor' is a type of data structure/class that does not yet include
                         // the entire data of the query, but a rather a type of handler that allows
                         // someone who has access to the cursor to iterate over these entries.
                         // These 'cursor' is exactly what content providers are expecting, otherwise
                         // you need to construct you own one.

    @Query("select * from dictionaryentity where lower(word) == lower(:word)")
    fun findByWord(word:String): Cursor

}