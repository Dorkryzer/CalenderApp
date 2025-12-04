package com.example.calenderapp

import android.content.Context
import androidx.room.Room
import com.example.calenderapp.api.CalendarItem
import com.example.calenderapp.api.DayInterceptor
import com.example.calenderapp.api.HebcalApi
import com.example.calenderapp.database.CalDay
import com.example.calenderapp.database.CalendarDatabase
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.create
import java.sql.Date

class CalendarRepository private constructor(context: Context){

    private val  database: CalendarDatabase = Room
        .databaseBuilder(
            context.applicationContext,
            CalendarDatabase::class.java,
            "event-database"
        ).build()
    fun getCalendarDays(): Flow<List<CalDay>> = database.CalendarDao().getCalendarDays()

    fun deleteCalendarDay(calDay: CalDay){
        GlobalScope.launch {
            database.CalendarDao().deleteCalendarDay(calDay)
        }
    }
    fun upsertCalendarDay(calDay: CalDay) {
        GlobalScope.launch {
            database.CalendarDao().upsertCalendarDay(calDay)
        }
    }


    companion object{
        private var INSTANCE: CalendarRepository? = null
        fun initialize(context: Context){
            if(INSTANCE==null){
                INSTANCE= CalendarRepository(context)
            }
        }
        fun get(): CalendarRepository{
            return INSTANCE?:
            throw IllegalStateException("you need to initialize the repo")
        }
    }
    private val hebcalApi: HebcalApi
    init {
        val okHttpClient = OkHttpClient.Builder()
            .addInterceptor(DayInterceptor())
            .build()
        val retrofit: Retrofit = Retrofit.Builder()
            .baseUrl("https://www.hebcal.com/")
            .addConverterFactory(MoshiConverterFactory.create())
            .client(okHttpClient)
            .build()
        hebcalApi = retrofit.create()
    }
    suspend fun fetchApiEvents(): List<CalendarItem> =
        hebcalApi.fetchDays().calendarItems
}