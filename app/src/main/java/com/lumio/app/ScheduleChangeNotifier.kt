
package com.lumio.app

import android.content.Context

object ScheduleChangeNotifier {

    private const val PREFS_NAME = "lumio_schedule_notifications"
    private const val KEY_SAVED_SCHEDULE = "saved_schedule"

    fun checkForChanges(
        context: Context,
        schedule: List<ScheduleDay>
    ) {
        val prefs = context.getSharedPreferences(
            PREFS_NAME,
            Context.MODE_PRIVATE
        )

        val newSnapshot = schedule
            .sortedBy { it.day }
            .joinToString("|") { day ->
                val slots = day.slots
                    .sortedBy { it.first }
                    .joinToString(",") { "${it.first}-${it.second}" }

                "${day.day}:${day.status}:$slots"
            }

        val oldSnapshot = prefs.getString(
            KEY_SAVED_SCHEDULE,
            null
        )

        if (oldSnapshot == null) {
            prefs.edit()
                .putString(KEY_SAVED_SCHEDULE, newSnapshot)
                .apply()
            return
        }

        if (oldSnapshot != newSnapshot) {
            NotificationHelper.showNotification(
                context = context,
                title = "График электроэнергии изменился",
                message = "Появились изменения в плановом графике группы 12.1. Откройте Lumio, чтобы посмотреть обновления.",
                notificationId = 5001
            )

            prefs.edit()
                .putString(KEY_SAVED_SCHEDULE, newSnapshot)
                .apply()
        }
    }

    fun testChangeDetection(
        context: Context,
        schedule: List<ScheduleDay>
    ) {
        val prefs = context.getSharedPreferences(
            PREFS_NAME,
            Context.MODE_PRIVATE
        )

        prefs.edit()
            .putString(KEY_SAVED_SCHEDULE, "LUMIO_TEST_CHANGE")
            .commit()

        checkForChanges(context, schedule)
    }
}
