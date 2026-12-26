package com.example

import android.app.Application
import com.example.core.di.AppContainer

/** Application entry point for WTMP V2 owning the local-only AppContainer. */
class WtmpApplication : Application() {
  lateinit var container: AppContainer
    private set

  override fun onCreate() {
    super.onCreate()
    container = AppContainer(this)
  }
}
