package com.mel182.dictionarycontentprovider

import android.app.Application
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob

class App: Application() {

    val applicationScope = CoroutineScope(Dispatchers.Main + SupervisorJob())

}