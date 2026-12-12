
package com.lumio.app

import android.content.Context
import java.time.LocalDate
import java.time.ZoneId

object ScheduleReminderPlanner {

    private val kyivZone = ZoneId.of("Europe/Kyiv")

    fun scheduleReminders(
        context: Context,
        schedule: List<ScheduleDay>
    ) {
        val now = System.currentTimeMillis()

        schedule.forEach { day ->
            if (day.status != "ScheduleApplies") return@forEach

            val date = try {
                LocalDate.parse(day.day)
            } catch (e: Exception) {
                return@forEach
            }

            day.slots.forEachIndexed { index, slot ->
                val (start, end) = slot

                val outageTime = date
                    .atStartOfDay(kyivZone)
                    .plusMinutes(start.toLong())
                    .minusMinutes(20)
                    .toInstant()
                    .toEpochMilli()

                val restoreTime = date
                    .atStartOfDay(kyivZone)
                    .plusMinutes(end.toLong())
                    .minusMinutes(20)
                    .toInstant()
                    .toEpochMilli()

                if (outageTime > now) {
                    NotificationHelper.scheduleReminder(
                        context = context,
                        triggerTime = outageTime,
                        title = "Скоро отключение электричества",
                        message = "По графику Lumio плановое отключение через 20 минут.",
                        notificationId = reminderId(day.day, index, 1)
                    )
                }

                if (restoreTime > now) {
                    NotificationHelper.scheduleReminder(
                        context = context,
                        triggerTime = restoreTime,
                        title = "Скоро включение электричества",
                        message = "По графику Lumio плановое включение через 20 минут.",
                        notificationId = reminderId(day.day, index, 2)
                    )
                }
            }
        }
    }

    private fun reminderId(
        day: String,
        index: Int,
        type: Int
    ): Int {
        return "$day-$index-$type".hashCode()
    }
}
