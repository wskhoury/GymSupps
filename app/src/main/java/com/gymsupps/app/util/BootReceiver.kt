package com.gymsupps.app.util

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.gymsupps.app.GymSuppsApplication
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/**
 * Re-schedules all supplement reminders after device reboot.
 */
class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
            val app = context.applicationContext as? GymSuppsApplication ?: return
            CoroutineScope(Dispatchers.IO).launch {
                val supplements = app.repository.getAllSupplements().first()
                supplements.filter { it.enabled }.forEach { supp ->
                    NotificationHelper.scheduleSupplementReminder(
                        context,
                        supp.id,
                        supp.name,
                        supp.hour,
                        supp.minute
                    )
                }
            }
        }
    }
}
