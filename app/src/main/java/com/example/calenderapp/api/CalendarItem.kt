package com.example.calenderapp.api

import com.example.calenderapp.database.CalDay
import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class CalendarItem(
    val title: String,
    val date: String
)
fun CalendarItem.ApiToDB(): CalDay{
        return CalDay(this.date,this.title,true)
    }
