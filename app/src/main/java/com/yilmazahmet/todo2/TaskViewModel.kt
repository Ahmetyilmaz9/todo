package com.yilmazahmet.todo2

import android.app.AlarmManager
import android.app.Application
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.lifecycle.AndroidViewModel
import kotlin.jvm.java

class TaskViewModel(application : Application) : AndroidViewModel(application) {
    private val contex = getApplication<Application>().applicationContext

    fun scheduleTaskNotification(task : taskDataClass){
        val intent = Intent(contex,TaskNotificationReceiver::class.java)
        intent.putExtra("task_name",task.name)
        intent.putExtra("task_description",task.description)

        val pendingIntent = PendingIntent.getBroadcast(
            contex,
            task.id.hashCode(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val alarmManager = contex.getSystemService(Context.ALARM_SERVICE) as AlarmManager

        val triggerAtMillis = task.date.toDate().time
        val oneDayBefore = triggerAtMillis - 24 * 60 * 60 * 1000
        alarmManager.setExactAndAllowWhileIdle(
            AlarmManager.RTC_WAKEUP,
            oneDayBefore,
            pendingIntent
        )
    }
}