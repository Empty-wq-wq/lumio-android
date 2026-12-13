
package com.lumio.app

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.io.IOException

class ScheduleCheckWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result = withContext(Dispatchers.IO) {
        try {
            val request = Request.Builder()
                .url("$BASE_URL/api/schedule")
                .get()
                .build()

            val response = client.newCall(request).execute()

            val schedule = response.use {
                if (!it.isSuccessful) {
                    throw IOException("Ошибка сервера: ${it.code}")
                }

                val body = it.body?.string()
                    ?: throw IOException("Пустой ответ сервера")

                val json = JSONObject(body)

                if (!json.optBoolean("ok")) {
                    throw IOException("Сервер вернул ошибку")
                }

                val array = json.getJSONArray("schedules")
                val result = mutableListOf<ScheduleDay>()

                for (i in 0 until array.length()) {
                    val item = array.getJSONObject(i)
                    val slotsArray = item.getJSONArray("slots")
                    val slots = mutableListOf<Pair<Int, Int>>()

                    for (j in 0 until slotsArray.length()) {
                        val slot = slotsArray.getJSONArray(j)
                        slots.add(
                            slot.getInt(0) to slot.getInt(1)
                        )
                    }

                    result.add(
                        ScheduleDay(
                            day = item.getString("day"),
                            status = item.getString("status"),
                            slots = slots
                        )
                    )
                }

                result
            }

            ScheduleChangeNotifier.checkForChanges(
                applicationContext,
                schedule
            )

            ScheduleReminderPlanner.scheduleReminders(
                applicationContext,
                schedule
            )

            Result.success()

        } catch (e: Exception) {
            Result.retry()
        }
    }

    companion object {
        private const val BASE_URL =
            "https://svet-dlya-tebya-checker.kolaprokopenko8.workers.dev"

        private val client = OkHttpClient.Builder()
    .connectTimeout(15, java.util.concurrent.TimeUnit.SECONDS)
    .readTimeout(20, java.util.concurrent.TimeUnit.SECONDS)
    .writeTimeout(15, java.util.concurrent.TimeUnit.SECONDS)
    .build()
    }
}
