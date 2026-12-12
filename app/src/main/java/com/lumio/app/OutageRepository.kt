
package com.lumio.app

import android.os.Handler
import android.os.Looper
import okhttp3.Call
import okhttp3.Callback
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import org.json.JSONObject
import java.io.IOException

data class ScheduleDay(
    val day: String,
    val status: String,
    val slots: List<Pair<Int, Int>>
)

object OutageRepository {

    private const val URL =
        "https://svet-dlya-tebya-checker.kolaprokopenko8.workers.dev/api/schedule"

    private val client = OkHttpClient()
    private val mainHandler = Handler(Looper.getMainLooper())

    fun loadSchedule(
        onResult: (Result<List<ScheduleDay>>) -> Unit
    ) {
        val request = Request.Builder()
            .url(URL)
            .get()
            .build()

        client.newCall(request).enqueue(object : Callback {

            override fun onFailure(call: Call, e: IOException) {
                mainHandler.post {
                    onResult(Result.failure(e))
                }
            }

            override fun onResponse(call: Call, response: Response) {
                response.use {
                    try {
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
                            val slotsJson = item.getJSONArray("slots")
                            val slots = mutableListOf<Pair<Int, Int>>()

                            for (j in 0 until slotsJson.length()) {
                                val slot = slotsJson.getJSONArray(j)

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

                        mainHandler.post {
                            onResult(Result.success(result))
                        }

                    } catch (e: Exception) {
                        mainHandler.post {
                            onResult(Result.failure(e))
                        }
                    }
                }
            }
        })
    }
}
