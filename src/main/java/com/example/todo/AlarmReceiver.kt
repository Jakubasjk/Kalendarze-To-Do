package com.example.todo

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class AlarmReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent?) {
        if (intent?.action == "android.intent.action.BOOT_COMPLETED") {
            MainActivity.scheduleNotifications(context)
            return
        }

        val notificationType = intent?.getIntExtra("notification_type", 8) ?: 8
        val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val todayString = dateFormat.format(Date())
        val tasks = loadTasks(context, todayString)

        val title: String
        val content: String
        val filteredTasks = if (notificationType == 8) tasks else tasks.filter { !it.completed }

        val tasksList = if (filteredTasks.isEmpty()) {
            "Brak zadań."
        } else {
            filteredTasks.joinToString("\n") { it.description }
        }

        title = when (notificationType) {
            8 -> "Na dziś masz zaplanowane zadania"
            13 -> "Minęło już pół dnia, a wciąż tyle rzeczy do zrobienia"
            else -> "Już prawie wieczór, a wciąż tyle zadań"
        }
        content = tasksList

        val openIntent = Intent(context, TasksActivity::class.java)
        openIntent.putExtra("selected_date", Date().time)
        val pendingOpenIntent = PendingIntent.getActivity(
            context, 0, openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val channelId = "tasks_channel"
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(channelId, "Powiadomienia o zadaniach", NotificationManager.IMPORTANCE_DEFAULT)
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            manager.createNotificationChannel(channel)
        }

        val builder = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(content)
            .setStyle(NotificationCompat.BigTextStyle().bigText(content))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .addAction(R.mipmap.ic_launcher, "Otwórz listę", pendingOpenIntent)
            .setAutoCancel(true)

        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.notify(notificationType, builder.build())

        // Zaplanuj kolejne na jutro
        val calendar = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, notificationType)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            add(Calendar.DAY_OF_YEAR, 1)
        }

        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as android.app.AlarmManager
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            notificationType + 100,
            Intent(context, AlarmReceiver::class.java).apply {
                putExtra("notification_type", notificationType)
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        alarmManager.set(
            android.app.AlarmManager.RTC_WAKEUP,
            calendar.timeInMillis,
            pendingIntent
        )
    }

    private fun loadTasks(context: Context, date: String): List<Task> {
        val prefs = context.getSharedPreferences("tasks_prefs", Context.MODE_PRIVATE)
        val json = prefs.getString(date, null)
        return if (json != null) {
            val type = object : TypeToken<MutableList<Task>>() {}.type
            Gson().fromJson(json, type)
        } else emptyList()
    }
}