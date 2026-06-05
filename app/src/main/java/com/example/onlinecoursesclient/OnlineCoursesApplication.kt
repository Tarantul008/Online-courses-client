package com.example.onlinecoursesclient

import android.app.Application
import com.example.onlinecoursesclient.di.AppContainer

class OnlineCoursesApplication : Application() {

    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}