package com.mel182.dictionaryclientapp

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mel182.dictionaryclientapp.dictionary.DictionaryProviderClient
import com.mel182.dictionaryclientapp.dictionary.Word
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.milliseconds

class DictionaryViewModel(
    private val dictionaryProviderClient: DictionaryProviderClient
): ViewModel() {

    private var searchJob: Job? = null

    var searchQuery by mutableStateOf("")
        private set

    var words by mutableStateOf(emptyList<Word>())
        private set

    private var cachedWords = emptyList<Word>()

    init {
        viewModelScope.launch {
            words = dictionaryProviderClient.queryWords()
            cachedWords = words

        }
    }

    fun onSearchQuery(query: String) {

        searchQuery = query
        searchJob?.cancel()

        if (query.isBlank()) {
            words = cachedWords
            return
        }

        searchJob = viewModelScope.launch {
            delay(500.milliseconds)
            words = dictionaryProviderClient.queryWords(searchFor = query)

        }


    }

}