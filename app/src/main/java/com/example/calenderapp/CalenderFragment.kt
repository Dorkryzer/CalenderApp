package com.example.calenderapp

import android.annotation.SuppressLint
import android.app.AlertDialog
import android.graphics.PointF
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.view.LayoutInflater
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import com.applandeo.materialcalendarview.CalendarDay
import com.applandeo.materialcalendarview.listeners.OnCalendarDayClickListener
import com.applandeo.materialcalendarview.listeners.OnCalendarDayLongClickListener
import com.applandeo.materialcalendarview.listeners.OnCalendarPageChangeListener
import com.example.calenderapp.api.ApiToDB
import com.example.calenderapp.api.CalendarItem
import com.example.calenderapp.database.CalDay

import com.example.calenderapp.databinding.FragmentCalenderPageBinding
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import kotlin.collections.MutableList

class CalenderFragment: Fragment() {
    private var _binding: FragmentCalenderPageBinding? = null
    private val binding
        get() = checkNotNull(_binding) { "Cannot access binding because it is null" }
    private val calendarViewModel: CalendarViewModel by viewModels()
    private var currentGesture: Gesture? = null
    private val gestures = mutableListOf<Gesture>()
    var calEvents: MutableList<CalDay> = mutableListOf()


    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        _binding = FragmentCalenderPageBinding.inflate(inflater,container,false)
        binding.recyclerList.layoutManager = LinearLayoutManager(context)
        val adapter = CalendarAdapter(calEvents){ item ->
           deleteDialog(item)
        }
        binding.recyclerList.adapter = adapter
        return binding.root
    }


    @SuppressLint("ClickableViewAccessibility")
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val events = mutableListOf<CalendarDay>()
        val baseFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val monthDayFormat = SimpleDateFormat("LLL d", Locale.getDefault())
        val dayMonthFormat = SimpleDateFormat("d E", Locale.getDefault())
        val monthFormat = SimpleDateFormat("LLL", Locale.getDefault())
        val fridaysAndSat: MutableList<CalendarDay> = mutableListOf()
        binding.calendarView.setDate(calendarViewModel.initialDate)

        binding.calendarView.setSelectionBackground(R.drawable.selection_today_black)
        binding.calendarView.setCalendarDayLayout(R.layout.day_square_layout)
        binding.newEvent.hint = "Add event on " + monthDayFormat.format(binding.calendarView.firstSelectedDate.time).toString()
        binding.monthText.text = monthFormat.format(binding.calendarView.firstSelectedDate.time).toString().uppercase()
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                calendarViewModel.calendarItems.collect { items ->
                    calEvents.clear()
                    events.clear()

                    val today = CalendarDay(calendarViewModel.todayCal)
                    val initial = CalendarDay(calendarViewModel.initialDate)
                    backgroundChange(initial,today)
                    val currentDaySelected = baseFormat.format(binding.calendarView.firstSelectedDate.time).toString()
                    val topDate = dayMonthFormat.format(binding.calendarView.firstSelectedDate.time).toString().uppercase()
                    binding.eventText.text = topDate

                    if(!events.contains(today)) {
                        if (today.calendar.time.day == 6) {
                            today.backgroundResource = R.drawable.today_rectangle_red
                        }else if(today.calendar.time.day == 5)
                            today.backgroundResource = R.drawable.today_rectangle_blue
                        else {
                            today.backgroundResource = R.drawable.today_rectangle_black
                        }
                        today.selectedLabelColor = android.R.color.white
                        today.labelColor = android.R.color.white
                    }


                    val monthDays = getMonthDays()
                    for(dayCal in monthDays){
                        val markDay = CalendarDay(dayCal)
                        if(markDay.calendar.time.day == 5 && !events.contains(markDay)){
                            markDay.labelColor = android.R.color.holo_blue_light
                            fridaysAndSat.add(markDay)
                        }
                    }

                    for (item in items) {
                        if (currentDaySelected == item.date) {
                            calEvents.add(item)
                            binding.recyclerList.adapter?.notifyDataSetChanged()
                        }
                    }
                    val uniqueDates = items.groupingBy { Pair(it.date,it.isHoliday) }.eachCount()
                    val datesSet = uniqueDates.entries.groupingBy{it.key.first}.eachCount()


                    for (item in uniqueDates) {
                        val separateCount = uniqueDates.filterKeys { it.first==item.key.first && item.key.second }.values
                        var totalHolidays=999
                        if (separateCount.isNotEmpty())
                            totalHolidays = separateCount.first()
                        val totalCount = uniqueDates.filterKeys { it.first==item.key.first }.values.sum()

                        val date = baseFormat.parse(item.key.first)
                        val cal = Calendar.getInstance().apply { time = date }
                        val day = CalendarDay(cal)
                        val dateRepeats = datesSet.get(item.key.first)

                        if (!item.key.second && dateRepeats==1){
                             when(totalCount){
                                1->day.imageResource = R.drawable.one_event
                                2->day.imageResource = R.drawable.two_event
                                3->day.imageResource = R.drawable.three_event
                                4->day.imageResource = R.drawable.four_event
                                5->day.imageResource = R.drawable.five_event
                                else -> day.imageResource = R.drawable.five_event
                            }

                        }
                        else if(item.key.second && dateRepeats==1){
                            when(totalCount) {
                                1 -> day.imageResource = R.drawable.one_event_holiday
                                2 -> day.imageResource = R.drawable.two_event_2holiday
                                3 -> day.imageResource = R.drawable.three_event_3holiday
                            }
                        }
                        else if (dateRepeats==2) {
                                when(totalCount){
                                2->day.imageResource = R.drawable.two_event_holiday
                                3->if(totalHolidays==2) day.imageResource=R.drawable.three_event_2holiday
                                   else day.imageResource = R.drawable.three_event_holiday
                                4->if(totalHolidays==2) day.imageResource = R.drawable.four_event_2holiday
                                    else if(totalHolidays==3) day.imageResource = R.drawable.four_event_3holiday
                                    else R.drawable.four_event_holiday
                                5->if(totalHolidays==2) day.imageResource = R.drawable.five_event_2holiday
                                   else if(totalHolidays==3) day.imageResource = R.drawable.five_event_3holiday
                                    else if(totalHolidays==4) day.imageResource = R.drawable.five_event_4holiday
                                    else day.imageResource = R.drawable.five_event_holiday
                                else -> if(totalHolidays==2) day.imageResource = R.drawable.five_event_2holiday
                                    else if(totalHolidays==3) day.imageResource = R.drawable.five_event_3holiday
                                    else if(totalHolidays==4) day.imageResource = R.drawable.five_event_4holiday
                                    else day.imageResource = R.drawable.five_event_holiday
                            }
                        }


                        if(day.calendar.time.day==6) {
                            day.labelColor = android.R.color.holo_red_light
                            day.selectedLabelColor = android.R.color.holo_red_light
                            if(day == today){
                                day.backgroundResource = R.drawable.today_rectangle_red
                                day.labelColor = android.R.color.white
                            }
                        }
                        else if(day.calendar.time.day==5){
                            day.labelColor = android.R.color.holo_blue_light
                            day.selectedLabelColor = android.R.color.holo_blue_light
                            if(day == today){
                                day.backgroundResource = R.drawable.today_rectangle_blue
                                day.labelColor = android.R.color.white
                            }
                        }
                        else if(day == today){
                                day.backgroundResource = R.drawable.today_rectangle_black
                                day.labelColor = android.R.color.white
                        }
                        events.add(day)
                    }
                    events.addAll(fridaysAndSat)
                    events.add(today)
                    binding.calendarView.setCalendarDays(events)
                    binding.recyclerList.adapter?.notifyDataSetChanged()


                    binding.calendarView.setOnCalendarDayClickListener(object : OnCalendarDayClickListener {
                        override fun onClick(calendarDay: CalendarDay) {
                            binding.newEvent.clearFocus()
                            binding.newEvent.setCursorVisible(false)

                            val clickedMonth = calendarDay.calendar.time.month
                            if (clickedMonth > calendarViewModel.initialDate.time.month) {
                                calendarViewModel.initialDate.add(Calendar.MONTH,1)
                                binding.calendarView.setDate(calendarDay.calendar)
                            }
                            else if(clickedMonth < calendarViewModel.initialDate.time.month) {
                                calendarViewModel.initialDate.add(Calendar.MONTH, -1)
                                binding.calendarView.setDate(calendarDay.calendar)
                            }
                            calendarViewModel.initialDate = calendarDay.calendar
                            val monthDays = getMonthDays()
                            for(dayCal in monthDays){
                                val markDay = CalendarDay(dayCal)
                                if(markDay.calendar.time.day == 5 && !events.contains(markDay)){
                                    markDay.labelColor = android.R.color.holo_blue_light
                                    fridaysAndSat.add(markDay)
                                }
                            }
                            events.addAll(fridaysAndSat)
                            binding.calendarView.setCalendarDays(events)
                            binding.newEvent.setText("")
                            backgroundChange(calendarDay,today)

                                calEvents.clear()
                                val clickedDate = calendarDay.calendar.time
                                val shownText = baseFormat.format(clickedDate)
                                val hintText = monthDayFormat.format(clickedDate)
                                binding.eventText.text = dayMonthFormat.format(clickedDate).toString().uppercase()
                                binding.newEvent.hint = "Add event on ${hintText}"
                                binding.monthText.text = monthFormat.format(clickedDate).toString().uppercase()
                                for (item in items) {
                                    if (shownText == item.date) {
                                        calEvents.add(item)
                                        binding.recyclerList.adapter?.notifyDataSetChanged()
                                    }
                                }
                                binding.recyclerList.adapter?.notifyDataSetChanged()
                            }
                    })

                    binding.checkButton.isVisible = !binding.newEvent.text.isNullOrEmpty()
                    binding.newEvent.onFocusChangeListener = View.OnFocusChangeListener{view, hasFocus ->
                        if(hasFocus){
                            binding.addButton?.isVisible = false
                            binding.newEvent.setCursorVisible(true)
                            binding.checkButton.setImageResource(R.drawable.check_symbol_grey)
                            binding.checkButton.isVisible = true
                        }
                        else{
                            binding.addButton?.isVisible = true
                            binding.newEvent.clearFocus()
                            binding.newEvent.setCursorVisible(false)
                            binding.checkButton.isVisible = false
                            binding.checkButton.setImageResource(R.drawable.check_symbol_grey)
                        }
                    }
                    binding.newEvent.addTextChangedListener (object : TextWatcher{
                        override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {
                        }
                        override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                        }
                        override fun afterTextChanged(s: Editable?) {
                            binding.checkButton.isVisible = !s?.trim().isNullOrEmpty()
                            binding.checkButton.setImageResource(R.drawable.check_symbol_blue)
                        }

                        })

                    binding.checkButton.setOnClickListener {
                        val current = binding.calendarView.firstSelectedDate.time
                        val dateText = baseFormat.format(current)
                        if (binding.newEvent.text.toString().trim() != "" && binding.newEvent.text != null) {
                            val insertedItem =
                                CalendarItem(binding.newEvent.text.toString(), dateText).ApiToDB()
                            insertedItem.isHoliday = false
                            calendarViewModel.insertToDB(insertedItem)
                            binding.newEvent.setText(null)
                            binding.checkButton.isVisible = false
                            binding.newEvent.clearFocus()
                            binding.newEvent.setCursorVisible(false)
                            binding.addButton.isVisible = true
                        }
                    }
                    fun moveDay(amount: Int){
                        binding.newEvent.setText("")
                        val newDay = binding.calendarView.firstSelectedDate
                        newDay.add(Calendar.DAY_OF_MONTH,amount)
                        calendarViewModel.initialDate = newDay
                        binding.calendarView.setDate(newDay)
                        val newDayCal = CalendarDay(newDay)
                        backgroundChange(newDayCal,today)
                        val monthDays = getMonthDays()
                        for(dayCal in monthDays){
                            val markDay = CalendarDay(dayCal)
                            if(markDay.calendar.time.day == 5 && !events.contains(markDay)){
                                markDay.labelColor = android.R.color.holo_blue_light
                                fridaysAndSat.add(markDay)
                            }
                        }
                        events.addAll(fridaysAndSat)
                        binding.calendarView.setCalendarDays(events)

                        calEvents.clear()
                        val shownText = baseFormat.format(calendarViewModel.initialDate.time)
                        val hintText = monthDayFormat.format(calendarViewModel.initialDate.time)
                        binding.eventText.text = dayMonthFormat.format(calendarViewModel.initialDate.time).toString().uppercase()
                        binding.newEvent.hint = "Add event on $hintText"
                        binding.monthText.text = monthFormat.format(calendarViewModel.initialDate.time).toString().uppercase()

                        for (item in items) {
                            if (shownText == item.date) {
                                calEvents.add(item)
                                binding.recyclerList.adapter?.notifyDataSetChanged()
                            }
                        }
                        binding.recyclerList.adapter?.notifyDataSetChanged()
                    }
                    fun moveMonth(){
                        binding.newEvent.setText("")
                        calendarViewModel.initialDate.time = binding.calendarView.currentPageDate.time
                        calendarViewModel.initialDate.set(Calendar.DAY_OF_MONTH,1)
                        binding.calendarView.post {
                            binding.calendarView.setDate(calendarViewModel.initialDate)
                            backgroundChange(CalendarDay (calendarViewModel.initialDate),today)

                            calEvents.clear()
                            val shownText = baseFormat.format(calendarViewModel.initialDate.time)
                            val hintText = monthDayFormat.format(calendarViewModel.initialDate.time)
                            binding.eventText.text = dayMonthFormat.format(calendarViewModel.initialDate.time).toString().uppercase()
                            binding.newEvent.hint = "Add event on $hintText"
                            binding.monthText.text = monthFormat.format(calendarViewModel.initialDate.time).toString().uppercase()
                            for (item in items) {
                                if (shownText == item.date) {
                                    calEvents.add(item)
                                    binding.recyclerList.adapter?.notifyDataSetChanged()
                                }
                            }
                            val monthDays = getMonthDays()
                            for(dayCal in monthDays){
                                val markDay = CalendarDay(dayCal)
                                if(markDay.calendar.time.day == 5 && !events.contains(markDay)){
                                    markDay.labelColor = android.R.color.holo_blue_light
                                    fridaysAndSat.add(markDay)
                                }
                            }
                            events.addAll(fridaysAndSat)
                            binding.calendarView.setCalendarDays(events)
                            binding.recyclerList.adapter?.notifyDataSetChanged()
                        }
                    }
                    binding.calendarView.setOnPreviousPageChangeListener (object : OnCalendarPageChangeListener{
                        override fun onChange() {
                            moveMonth()
                        }
                    })
                    binding.calendarView.setOnForwardPageChangeListener (object : OnCalendarPageChangeListener{
                        override fun onChange() {
                           moveMonth()
                        }
                    })
                    binding.calendarView.setOnCalendarDayLongClickListener(object : OnCalendarDayLongClickListener{
                        override fun onClick(calendarDay: CalendarDay) {
                            val inputText = EditText(context)
                            val dayDate = monthDayFormat.format((calendarDay.calendar.time))
                            val insertedDate =baseFormat.format((calendarDay.calendar.time))
                            AlertDialog.Builder(requireContext())
                                .setView(inputText)
                                .setMessage("Add event on $dayDate")
                                .setPositiveButton("Save") { dialog, _ ->
                                    val answer = inputText.text.toString()
                                    if(answer.trim()!=""){
                                        val inserted = CalDay(insertedDate,answer,false)
                                        calendarViewModel.insertToDB(inserted)
                                        binding.calendarView.setDate(baseFormat.parse(insertedDate))
                                        binding.recyclerList.adapter?.notifyDataSetChanged()
                                    }
                                    dialog.dismiss()
                                }
                                .setNegativeButton("Cancel") { dialog, _ ->
                                    dialog.dismiss()
                                }
                                .create()
                                .show()
                        }

                    })
                    binding.addButton.setOnClickListener {
                        val currentDay = binding.calendarView.firstSelectedDate
                        val inputText = EditText(context)
                        val dayDate = monthDayFormat.format((currentDay.time))
                        val insertedDate =baseFormat.format((currentDay.time))
                        AlertDialog.Builder(requireContext())
                            .setView(inputText)
                            .setMessage("Add event on $dayDate")
                            .setPositiveButton("Save") { dialog, _ ->
                                val answer = inputText.text.toString()
                                if(answer.trim()!=""){
                                    val inserted = CalDay(insertedDate,answer,false)
                                    calendarViewModel.insertToDB(inserted)
                                    binding.calendarView.setDate(baseFormat.parse(insertedDate))
                                    binding.recyclerList.adapter?.notifyDataSetChanged()
                                }
                                dialog.dismiss()
                            }
                            .setNegativeButton("Cancel") { dialog, _ ->
                                dialog.dismiss()
                            }
                            .create()
                            .show()
                    }
                    binding.eventText.setOnTouchListener{v,event ->
                        val current = PointF(event.x, event.y)
                        when (event.action) {
                            MotionEvent.ACTION_DOWN -> {
                                currentGesture = Gesture(current).also {
                                    gestures.add(it)
                                }
                                true
                            }
                            MotionEvent.ACTION_MOVE -> {
                                updateCurrentGesture(current)
                                true
                            }
                            MotionEvent.ACTION_UP -> {
                                updateCurrentGesture(current)
                                currentGesture = null
                                val gest = gestures.last()
                                val direction =intemperateGesture(gest)
                                if(direction=="R") moveDay(-1)
                                if(direction=="L") moveDay(1)

                                true
                            }
                            MotionEvent.ACTION_CANCEL -> {
                                currentGesture = null
                                true
                            }
                            else -> false
                        }
                    }


                }
            }
        }

    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
    fun updateCurrentGesture(current:PointF){
        currentGesture?.let{
            it.end = current
        }
    }
    fun intemperateGesture(gesture: Gesture): String{

        if(gesture.end.x>gesture.start.x && Math.abs(gesture.end.x-gesture.start.x)>=250 &&Math.abs(gesture.end.y-gesture.start.y)<=150){
            return "R"
        }
        if(gesture.end.x<gesture.start.x && Math.abs(gesture.end.x-gesture.start.x)>=250 &&Math.abs(gesture.end.y-gesture.start.y)<=150){
            return "L"
        }
        return ""

    }

    private fun deleteDialog(event: CalDay) {
        if (!event.isHoliday) {
            AlertDialog.Builder(requireContext())
                .setMessage("Move this event to the Trash?")
                .setPositiveButton("Move to Trash") { dialog, _ ->
                    calendarViewModel.deleteFromDB(event)
                    binding.recyclerList.adapter?.notifyDataSetChanged()
                    dialog.dismiss()
                }
                .setNegativeButton("Cancel") { dialog, _ ->
                    dialog.dismiss()
                }

                .create()
                .show()
        }
    }
    private fun backgroundChange(calDay: CalendarDay, Today: CalendarDay){
        if(calDay.calendar.time.day==6){
            if(calDay==Today) {
                binding.calendarView.setSelectionBackground(R.drawable.selection_today_red)
                calDay.selectedLabelColor = android.R.color.white
            }
            else {
                binding.calendarView.setSelectionBackground(R.drawable.selected_day_background)
                calDay.selectedLabelColor = android.R.color.holo_red_light
            }
        }
        else if(calDay.calendar.time.day==5){
            if(calDay==Today) {
                binding.calendarView.setSelectionBackground(R.drawable.selection_today_blue)
                calDay.selectedLabelColor = android.R.color.white
            }
            else {
                binding.calendarView.setSelectionBackground(R.drawable.selected_day_background)
                calDay.selectedLabelColor = android.R.color.holo_blue_light
            }
        }
        else{
            if(calDay==Today) {
                binding.calendarView.setSelectionBackground(R.drawable.selection_today_black)
                calDay.selectedLabelColor = android.R.color.white
            }
            else{
                binding.calendarView.setSelectionBackground(R.drawable.selected_day_background)
            }
        }
    }

    private fun getMonthDays(): MutableList<Calendar>{
        val returnedDays: MutableList<Calendar> = mutableListOf()
        val numOfDays = binding.calendarView.currentPageDate.getActualMaximum(Calendar.DAY_OF_MONTH)
        val cal = binding.calendarView.currentPageDate.clone() as Calendar
        cal.set(Calendar.DAY_OF_MONTH,1)
        for(day in 1.. numOfDays){
            returnedDays.add(cal.clone() as Calendar)
            cal.add(Calendar.DAY_OF_MONTH,1)
        }
        return returnedDays
    }


}