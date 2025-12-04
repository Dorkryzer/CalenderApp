package com.example.calenderapp

import android.app.Application

class CalendarApplication: Application() {
    override fun onCreate() {
        super.onCreate()
        CalendarRepository.initialize(this)
    }
}