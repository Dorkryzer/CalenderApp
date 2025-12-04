package com.example.calenderapp

import android.content.Context
import android.graphics.PointF
import android.view.LayoutInflater
import android.view.MotionEvent
import android.view.ViewGroup
import androidx.annotation.NonNull
import androidx.appcompat.app.AlertDialog
import androidx.core.content.ContentProviderCompat.requireContext
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import com.example.calenderapp.database.CalDay
import com.example.calenderapp.databinding.ListItemBinding
import kotlin.coroutines.coroutineContext

class CalendarAdapter(
    private val events: List<CalDay>,
    private val OnEventClick: (CalDay) -> Unit
): RecyclerView.Adapter<CalendarHolder>() {
    init {
        setHasStableIds(true)
    }

    override fun getItemId(position: Int): Long {
        return events[position].title.hashCode().toLong()
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): CalendarHolder {
        val inflater = LayoutInflater.from(parent.context)
        val binding = ListItemBinding.inflate(inflater,parent,false)
        return CalendarHolder(binding)
    }

    override fun onBindViewHolder(
        holder: CalendarHolder,
        position: Int
    ) {
        val event = events[position]
        holder.bind(event)
        holder.itemView.setOnLongClickListener {
            OnEventClick(event)
            return@setOnLongClickListener true
        }

    }
    override fun getItemCount(): Int = events.size

}

class CalendarHolder(
   private val binding: ListItemBinding,
): RecyclerView.ViewHolder(binding.root)
{

    fun bind(day: CalDay){
        binding.itemText.text = day.title

        if(day.isHoliday)
            binding.itemText.setBackgroundResource(R.drawable.list_item_holiday_background)
        else
            binding.itemText.setBackgroundResource(R.drawable.list_item_background)

    }
}