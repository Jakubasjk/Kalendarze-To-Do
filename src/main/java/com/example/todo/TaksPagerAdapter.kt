package com.example.todo

import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import androidx.viewpager2.adapter.FragmentStateAdapter
import java.util.Calendar

class TasksPagerAdapter(
    fragmentActivity: FragmentActivity,
    private val initialDateMillis: Long
) : FragmentStateAdapter(fragmentActivity) {

    private val calendar = Calendar.getInstance().apply {
        timeInMillis = initialDateMillis
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }

    private val baseDateMillis = calendar.timeInMillis

    override fun getItemCount(): Int = Int.MAX_VALUE

    override fun createFragment(position: Int): Fragment {
        val offset = position - Int.MAX_VALUE / 2
        val dateMillis = baseDateMillis + offset * 24 * 60 * 60 * 1000L
        return TasksDayFragment.newInstance(dateMillis)
    }

    fun getPositionForDate(dateMillis: Long): Int {
        val cal = Calendar.getInstance().apply {
            timeInMillis = dateMillis
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val diffDays = ((cal.timeInMillis - baseDateMillis) / (24 * 60 * 60 * 1000)).toInt()
        return Int.MAX_VALUE / 2 + diffDays
    }

    fun getDateForPosition(position: Int): Long {
        val offset = position - Int.MAX_VALUE / 2
        return baseDateMillis + offset * 24 * 60 * 60 * 1000L
    }
}