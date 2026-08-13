package com.osswt.keepspot

import android.app.Application
import com.osswt.keepspot.data.ItemRepository

class KeepSpotApplication : Application() {
    val repository: ItemRepository by lazy {
        ItemRepository.create(applicationContext)
    }
}
