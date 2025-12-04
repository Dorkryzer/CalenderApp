package com.example.calenderapp.database

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.applandeo.materialcalendarview.CalendarDay

@Database(entities = [CalDay::class], version = 1)
@TypeConverters(CalendarTypeConverters::class)
abstract class CalendarDatabase: RoomDatabase() {
    abstract fun CalendarDao(): CalendarDao
}