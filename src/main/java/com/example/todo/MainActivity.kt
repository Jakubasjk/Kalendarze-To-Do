package com.example.todo

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.text.SimpleDateFormat
import java.util.*

class MainActivity : AppCompatActivity() {

    private lateinit var gvCalendar: GridView
    private lateinit var tvMonthYear: TextView
    private val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
    private var currentCalendar = Calendar.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        tvMonthYear = findViewById(R.id.tvMonthYear)
        gvCalendar = findViewById(R.id.gvCalendar)

        val weekDays = arrayOf("Pn", "Wt", "Śr", "Cz", "Pt", "So", "Nd")
        val gvWeekDays = findViewById<GridView>(R.id.gvWeekDays)
        gvWeekDays.adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, weekDays)

        updateCalendar()

        val btnPrevMonth = findViewById<ImageButton>(R.id.btnPrevMonth)
        val btnNextMonth = findViewById<ImageButton>(R.id.btnNextMonth)

        btnPrevMonth.setOnClickListener {
            currentCalendar.add(Calendar.MONTH, -1)
            updateCalendar()
        }

        btnNextMonth.setOnClickListener {
            currentCalendar.add(Calendar.MONTH, 1)
            updateCalendar()
        }

        // Kliknięcie dnia
        gvCalendar.onItemClickListener = AdapterView.OnItemClickListener { _, _, position, _ ->
            val day = (gvCalendar.adapter as DayAdapter).getDay(position)
            if (day > 0) {
                val selectedDate = Calendar.getInstance().apply {
                    set(currentCalendar.get(Calendar.YEAR), currentCalendar.get(Calendar.MONTH), day)
                }.timeInMillis

                val intent = Intent(this, TasksActivity::class.java)
                intent.putExtra("selected_date", selectedDate)
                startActivity(intent)
            }
        }

        scheduleNotifications(this)
    }

    override fun onResume() {
        super.onResume()
        updateCalendar()  // Aktualizacja wskaźników po powrocie
    }

    private fun updateCalendar() {
        tvMonthYear.text = SimpleDateFormat("MMMM yyyy", Locale.getDefault())
            .format(currentCalendar.time)
            .replaceFirstChar { it.uppercase() }

        gvCalendar.adapter = DayAdapter()
    }

    inner class DayAdapter : BaseAdapter() {

        private val daysInMonth: Int
        private val startingDayOfWeek: Int

        init {
            daysInMonth = currentCalendar.getActualMaximum(Calendar.DAY_OF_MONTH)

            val firstDayOfMonth = currentCalendar.clone() as Calendar
            firstDayOfMonth.set(Calendar.DAY_OF_MONTH, 1)
            val dayOfWeek = firstDayOfMonth.get(Calendar.DAY_OF_WEEK)
            startingDayOfWeek = (dayOfWeek - Calendar.MONDAY + 7) % 7
        }

        override fun getCount(): Int = daysInMonth + startingDayOfWeek

        override fun getItem(position: Int): Any? = null

        override fun getItemId(position: Int): Long = position.toLong()

        fun getDay(position: Int): Int {
            return if (position < startingDayOfWeek) 0 else position - startingDayOfWeek + 1
        }

        override fun getView(position: Int, convertView: View?, parent: ViewGroup?): View {
            val view = convertView ?: LayoutInflater.from(parent?.context)
                .inflate(R.layout.item_day, parent, false)

            val tvDay = view.findViewById<TextView>(R.id.tvDay)
            val vIndicator = view.findViewById<View>(R.id.vIndicator)

            val day = getDay(position)
            if (day == 0) {
                tvDay.text = ""
                vIndicator.visibility = View.GONE
                return view
            }

            tvDay.text = day.toString()

            // Sprawdź zadania dla tego dnia
            val calendar = Calendar.getInstance().apply {
                set(currentCalendar.get(Calendar.YEAR), currentCalendar.get(Calendar.MONTH), day)
            }
            val dateString = dateFormat.format(calendar.time)
            val tasks = loadTasks(dateString)

            if (tasks.isEmpty()) {
                vIndicator.visibility = View.GONE
            } else {
                vIndicator.visibility = View.VISIBLE
                val allCompleted = tasks.all { it.completed }
                vIndicator.setBackgroundColor(if (allCompleted) Color.GREEN else Color.parseColor("#FF9800"))
            }

            return view
        }
    }

    private fun loadTasks(date: String): List<Task> {
        val prefs = getSharedPreferences("tasks_prefs", Context.MODE_PRIVATE)
        val json = prefs.getString(date, null) ?: return emptyList()
        val type = object : TypeToken<MutableList<Task>>() {}.type
        return Gson().fromJson(json, type)
    }

    companion object {
        fun scheduleNotifications(context: Context) {
            val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

            val hours = listOf(8, 13, 19)
            val requestCodes = listOf(100, 101, 102)

            for (i in hours.indices) {
                val calendar = Calendar.getInstance().apply {
                    set(Calendar.HOUR_OF_DAY, hours[i])
                    set(Calendar.MINUTE, 0)
                    set(Calendar.SECOND, 0)
                    if (timeInMillis < System.currentTimeMillis()) {
                        add(Calendar.DAY_OF_YEAR, 1)
                    }
                }

                val intent = Intent(context, AlarmReceiver::class.java)
                intent.putExtra("notification_type", hours[i])
                val pendingIntent = PendingIntent.getBroadcast(
                    context,
                    requestCodes[i],
                    intent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )

                alarmManager.set(
                    AlarmManager.RTC_WAKEUP,
                    calendar.timeInMillis,
                    pendingIntent
                )
            }
        }
    }
}