package com.example.calenderapp

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.applandeo.materialcalendarview.CalendarDay
import com.example.calenderapp.api.ApiToDB

import com.example.calenderapp.api.CalendarItem
import com.example.calenderapp.database.CalDay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import java.util.Calendar

class CalendarViewModel: ViewModel() {
    var initialDate = Calendar.getInstance()
    var todayCal = Calendar.getInstance()

    private val calendarRepository = CalendarRepository.get()
    private val _calendarItems: MutableStateFlow<List<CalDay>> =
        MutableStateFlow(emptyList())
    val calendarItems: StateFlow<List<CalDay>>
        get() = _calendarItems.asStateFlow()

    init {
        viewModelScope.launch {
            try {
                val days = calendarRepository.fetchApiEvents()
                for(day in days){
                    val inserted = day.ApiToDB()
                    calendarRepository.upsertCalendarDay(inserted)
                }
                calendarRepository.getCalendarDays().collect {
                    _calendarItems.value = it
                }

            }
            catch (ex: Exception){
                Log.d("viewmodel","failed to fetch days",ex)
            }
        }

    }
    fun insertToDB(item: CalDay){
            calendarRepository.upsertCalendarDay(item)
    }
    fun deleteFromDB(item: CalDay){
        calendarRepository.deleteCalendarDay(item)
    }

}