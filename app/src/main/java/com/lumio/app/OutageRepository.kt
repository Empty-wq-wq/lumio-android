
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

data class ScheduleChange(
    val day: String,
    val kind: String,
    val oldSlots: List<Pair<Int, Int>>,
    val newSlots: List<Pair<Int, Int>>,
    val detectedAt: String
)

data class PublicHoliday(
    val date: String,
    val localName: String,
    val name: String
)
object OutageRepository {
    fun loadHolidays(
    year: Int,
    onResult: (Result<List<PublicHoliday>>) -> Unit
) {
    val request = Request.Builder()
        .url("https://date.nager.at/api/v3/PublicHolidays/$year/UA")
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
                        throw IOException("Ошибка загрузки праздников: ${it.code}")
                    }

                    val body = it.body?.string()
                        ?: throw IOException("Пустой ответ сервера")

                    val array = org.json.JSONArray(body)
                    val holidays = mutableListOf<PublicHoliday>()

                    for (i in 0 until array.length()) {
                        val item = array.getJSONObject(i)

                        holidays.add(
                            PublicHoliday(
                                date = item.getString("date"),
                                localName = item.optString("localName"),
                                name = item.optString("name")
                            )
                        )
                    }

                    mainHandler.post {
                        onResult(Result.success(holidays))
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

    private const val BASE_URL =
        "https://svet-dlya-tebya-checker.kolaprokopenko8.workers.dev"

    private const val SCHEDULE_URL = "$BASE_URL/api/schedule"
    private const val CHANGES_URL = "$BASE_URL/api/changes"

    private val client = OkHttpClient()
    private val mainHandler = Handler(Looper.getMainLooper())

    fun loadSchedule(
        onResult: (Result<List<ScheduleDay>>) -> Unit
    ) {
        val request = Request.Builder()
            .url(SCHEDULE_URL)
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
                            val slots = parseSlots(item.getJSONArray("slots"))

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

    fun loadChanges(
        onResult: (Result<List<ScheduleChange>>) -> Unit
    ) {
        val request = Request.Builder()
            .url(CHANGES_URL)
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
                            throw IOException("Ошибка истории: ${it.code}")
                        }

                        val body = it.body?.string()
                            ?: throw IOException("Пустой ответ истории")

                        val json = JSONObject(body)

                        if (!json.optBoolean("ok")) {
                            throw IOException("Сервер вернул ошибку истории")
                        }

                        val array = json.getJSONArray("changes")
                        val result = mutableListOf<ScheduleChange>()

                        for (i in 0 until array.length()) {
                            val item = array.getJSONObject(i)

                            result.add(
                                ScheduleChange(
                                    day = item.getString("day"),
                                    kind = item.getString("kind"),
                                    oldSlots = parseSlots(
                                        item.getJSONArray("old_slots")
                                    ),
                                    newSlots = parseSlots(
                                        item.getJSONArray("new_slots")
                                    ),
                                    detectedAt = item.getString("detected_at")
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

    private fun parseSlots(
        array: org.json.JSONArray
    ): List<Pair<Int, Int>> {
        val result = mutableListOf<Pair<Int, Int>>()

        for (i in 0 until array.length()) {
            val slot = array.getJSONArray(i)
            result.add(slot.getInt(0) to slot.getInt(1))
        }

        return result
    }
}
