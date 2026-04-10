package com.example.todo

import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.viewpager2.widget.ViewPager2
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class TasksActivity : AppCompatActivity() {

    private lateinit var viewPager: ViewPager2
    private lateinit var tvDate: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_tasks)

        viewPager = findViewById(R.id.viewPager)
        tvDate = findViewById(R.id.tvDate)

        val initialDateMillis = intent.getLongExtra("selected_date", System.currentTimeMillis())

        val adapter = TasksPagerAdapter(this, initialDateMillis)
        viewPager.adapter = adapter

        // Ustaw początkową pozycję
        val initialPosition = adapter.getPositionForDate(initialDateMillis)
        viewPager.setCurrentItem(initialPosition, false)

        // Aktualizacja tytułu przy zmianie strony
        viewPager.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) {
                val dateMillis = adapter.getDateForPosition(position)
                updateDateTitle(dateMillis)
            }
        })

        // Początkowy tytuł
        updateDateTitle(initialDateMillis)

        // Przyciski << i >>
        findViewById<Button>(R.id.btnPrevWeek).setOnClickListener {
            viewPager.currentItem -= 7
        }

        findViewById<Button>(R.id.btnNextWeek).setOnClickListener {
            viewPager.currentItem += 7
        }
    }

    private fun updateDateTitle(dateMillis: Long) {
        val dateStr = SimpleDateFormat("EEEE, d MMMM yyyy", Locale.getDefault())
            .format(Date(dateMillis))
            .replaceFirstChar { it.uppercase() }
        tvDate.text = dateStr
    }
}