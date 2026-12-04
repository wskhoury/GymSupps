package com.gymsupps.app.util

import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import com.gymsupps.app.GymSuppsApplication
import com.gymsupps.app.MainActivity
import com.gymsupps.app.R

class SupplementAlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val name = intent.getStringExtra("supplement_name") ?: "Supplement"
        val id = intent.getLongExtra("supplement_id", 0)

        val openIntent = Intent(context, MainActivity::class.java)
        val pendingIntent = PendingIntent.getActivity(
            context,
            id.toInt(),
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, GymSuppsApplication.CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_info) // replace with proper icon later
            .setContentTitle("Time for your supplement")
            .setContentText("Take: $name")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        manager.notify(id.toInt(), notification)

        // Reschedule for next day
        // (We keep it simple – the ViewModel schedules when the supplement is created/updated)
    }
}
