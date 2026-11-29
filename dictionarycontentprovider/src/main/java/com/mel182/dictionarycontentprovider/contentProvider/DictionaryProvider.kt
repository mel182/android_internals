package com.mel182.dictionarycontentprovider.contentProvider

import android.content.ContentProvider
import android.content.ContentValues
import android.content.Context
import android.content.UriMatcher
import android.database.Cursor
import android.net.Uri
import androidx.room.Room
import com.mel182.dictionarycontentprovider.App
import com.mel182.dictionarycontentprovider.db.DictionaryDao
import com.mel182.dictionarycontentprovider.db.DictionaryDatabase
import com.mel182.dictionarycontentprovider.db.DictionaryEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.apache.commons.csv.CSVFormat

class DictionaryProvider : ContentProvider() {

    companion object {
        private const val AUTHORITY = "com.mel182.dictionarycontentprovider"
        private const val WORDS_PATH_URI_CODE = 100 // Make sure it is always the same
        private val uriMatcher = UriMatcher(UriMatcher.NO_MATCH).apply {
            addURI(AUTHORITY,"words", WORDS_PATH_URI_CODE) //-> content://com.mel182.dictionarycontentprovider/words
        }
    }

    private val applicationScope by lazy {
        (context?.applicationContext as? App)?.applicationScope
    }
    private var dictionaryDao: DictionaryDao? = null

    override fun onCreate(): Boolean {

        val scope = applicationScope ?: return false
        val appContext = context?.applicationContext ?: return false

        dictionaryDao = Room.databaseBuilder(
            appContext,
            DictionaryDatabase::class.java,
            "dictionary.db"
        ).build().dao

        scope.launch {
            prepopulateDb(context = appContext)
        }

        return true
    }

    private suspend fun parseCSVFile(context: Context) = withContext(Dispatchers.IO) {

        try {
            context
                .assets
                .open("english-dict.csv")
                .use { inputStream ->
                    val records = CSVFormat.DEFAULT.parse(inputStream.bufferedReader())

                    records
                        .toList()
                        .drop(1)
                        .mapNotNull { record ->
                            val word = record.get(0)
                            val definition = record.get(2)
                            DictionaryEntity(
                                word = word,
                                definition = definition
                            )
                        }
                }

        } catch (e: Exception) {
            coroutineContext.ensureActive() // To re-throw cancellation exception
            e.printStackTrace()
            emptyList<DictionaryEntity>()
        }
    }

    private suspend fun prepopulateDb(context: Context) {

        val dictDao = dictionaryDao ?: return

        if (dictDao.getCount() != 0L)
            return

        val words = parseCSVFile(context)
        dictDao.insertAll(words = words)
    }

    override fun getType(p0: Uri): String = "vnd.android.cursor.dir/vnd.$AUTHORITY.contentProvider"

    override fun query(
        uri: Uri,
        projection: Array<out String?>?, // specific column name
        selection: String?, // WHERE clause in the db
        selectionArgs: Array<out String?>?, // the one being replaced with 'selection'
        sortOrder: String?
    ): Cursor? {

        return when(uriMatcher.match(uri)) {

            WORDS_PATH_URI_CODE -> {
                selectionArgs?.getOrNull(0)?.let { query ->
                    dictionaryDao?.findByWord(query)
                } ?: dictionaryDao?.getAll()
            }

            else -> throw IllegalArgumentException("Invalid uri.")
        }
    }

    override fun delete(
        p0: Uri,
        p1: String?,
        p2: Array<out String?>?
    ): Int = 0

    override fun insert(p0: Uri, p1: ContentValues?): Uri? = null

    override fun update(
        p0: Uri,
        p1: ContentValues?,
        p2: String?,
        p3: Array<out String?>?
    ): Int = 0

}