package com.example.calenderapp.database

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.Date

@Entity
data class CalDay (
    val date: String,
    @PrimaryKey val title: String,
    var isHoliday: Boolean = false
)
