package com.example.calenderapp.database

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow
import java.sql.Date

@Dao
interface CalendarDao {
    @Query("SELECT * FROM CalDay")
     fun getCalendarDays(): Flow<List<CalDay>>

    @Upsert
    suspend fun upsertCalendarDay(calDay: CalDay)

    @Delete
    suspend fun deleteCalendarDay(calDay: CalDay)
}