
package com.lumio.app

import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.core.app.NotificationManagerCompat
import androidx.compose.ui.platform.LocalContext
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import java.util.concurrent.TimeUnit
import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.time.LocalDate
import java.time.YearMonth
import kotlin.random.Random
import java.time.LocalTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

private val Cream = Color(0xFFF7F4EC)
private val CardWhite = Color(0xFFFFFEFA)
private val Teal = Color(0xFF276B68)
private val DarkTeal = Color(0xFF244D4B)
private val Amber = Color(0xFFE5A847)
private val TextDark = Color(0xFF303B38)
private val TextMuted = Color(0xFF78817B)
private val Border = Color(0xFFE9E3D7)
private val KyivZone = ZoneId.of("Europe/Kyiv")
private fun getHolidayDescription(holiday: PublicHoliday): String {
    return when (holiday.date.substring(5)) {
        "01-01" -> "Новый год — начало нового календарного года. Время надежд, добрых пожеланий и семейного тепла."
        "01-07" -> "Рождество Христово — христианский праздник, посвящённый рождению Иисуса Христа."
        "03-08" -> "Международный день борьбы за права женщин — день уважения, признания и благодарности женщинам."
        "05-01" -> "День труда — праздник, посвящённый уважению к труду и людям разных профессий."
        "05-08" -> "День памяти и победы над нацизмом во Второй мировой войне — день памяти о погибших и уважения к тем, кто пережил войну."
        "06-28" -> "День Конституции Украины — годовщина принятия основного закона страны."
        "08-24" -> "День Независимости Украины — главный государственный праздник страны."
        "10-01" -> "День защитников и защитниц Украины — день благодарности людям, которые защищают страну."
        "12-25" -> "Рождество Христово — праздник, посвящённый рождению Иисуса Христа."
        else -> "Сегодня отмечается ${holiday.localName.ifBlank { holiday.name }}. Пусть этот день принесёт Вам добрые мысли и хорошее настроение."
    }
}
private val dailyWishes = listOf(
    "Пусть сегодняшний день принесёт Вам спокойствие, радость и хорошие новости.",
    "Желаем Вам крепкого здоровья, душевного тепла и благополучия.",
    "Пусть в Вашем доме всегда царят уют, мир и согласие.",
    "Пусть каждый час сегодняшнего дня подарит Вам что-нибудь приятное.",
    "Желаем Вам бодрости, хорошего настроения и душевного спокойствия.",
    "Пусть все Ваши дела сегодня складываются легко и удачно.",
    "Желаем Вам побольше поводов для улыбки и приятных встреч.",
    "Пусть рядом всегда будут заботливые и дорогие Вам люди.",
    "Пусть утро начинается с хороших мыслей, а вечер приносит умиротворение.",
    "Желаем Вам тепла, уюта и только добрых известий.",
    "Пусть здоровье будет крепким, а настроение — прекрасным.",
    "Пусть сегодняшний день пройдёт без тревог и лишних волнений.",
    "Желаем Вам радости в мелочах и счастья в каждом дне.",
    "Пусть в Вашей жизни будет больше светлых и спокойных дней.",
    "Желаем Вам сил, терпения и уверенности во всём.",
    "Пусть домашний уют согревает Вас в любую погоду.",
    "Пусть сегодня Вас окружают доброта, внимание и забота.",
    "Желаем Вам приятного отдыха и хорошего самочувствия.",
    "Пусть каждый новый день приносит Вам надежду и вдохновение.",
    "Желаем Вам мира, достатка и благополучия.",
    "Пусть все неприятности обходят Ваш дом стороной.",
    "Желаем Вам спокойного дня и доброго вечера.",
    "Пусть сегодня найдётся время для любимых занятий и отдыха.",
    "Желаем Вам солнечного настроения даже в пасмурный день.",
    "Пусть сердце будет спокойно, а на душе — светло.",
    "Пусть каждый день радует Вас добрыми событиями.",
    "Желаем Вам неиссякаемой бодрости и душевных сил.",
    "Пусть в Вашем доме всегда пахнет уютом и свежим чаем.",
    "Пусть сегодняшний день будет наполнен приятными моментами.",
    "Желаем Вам внимания близких и искренних улыбок.",
    "Пусть у Вас всегда находятся силы для всего задуманного.",
    "Желаем Вам крепкого здоровья и долгих счастливых лет.",
    "Пусть заботы будут лёгкими, а радости — большими.",
    "Пусть сегодня всё идёт именно так, как Вам хочется.",
    "Желаем Вам душевной гармонии и хорошего самочувствия.",
    "Пусть каждый день начинается с надежды и заканчивается благодарностью.",
    "Желаем Вам побольше спокойных минут и приятных впечатлений.",
    "Пусть Ваш дом будет местом тепла, мира и доброты.",
    "Пусть сегодняшний день подарит Вам хорошую новость.",
    "Желаем Вам лёгкости на душе и уверенности в завтрашнем дне.",
    "Пусть рядом будут те, кто искренне дорожит Вами.",
    "Желаем Вам прекрасного настроения и приятного общения.",
    "Пусть в каждом дне найдётся маленький повод для радости.",
    "Пусть Вас не покидают оптимизм и вера в хорошее.",
    "Желаем Вам уютного дня, вкусного чая и приятного отдыха.",
    "Пусть сегодняшний день принесёт только добрые впечатления.",
    "Желаем Вам мира в душе и тепла в сердце.",
    "Пусть Ваши желания исполняются, а планы удачно осуществляются.",
    "Пусть каждый день дарит Вам новые силы и хорошее настроение.",
    "Желаем Вам заботы, уважения и внимания от окружающих.",
    "Пусть в Вашей жизни будет как можно больше счастливых мгновений.",
    "Пусть сегодняшний день будет спокойным, светлым и добрым.",
    "Желаем Вам здоровья, которое не подводит, и настроения, которое радует.",
    "Пусть все важные дела сегодня решаются легко.",
    "Желаем Вам больше поводов гордиться собой и радоваться жизни.",
    "Пусть в Вашем доме всегда будет тепло, даже в самые холодные дни.",
    "Пусть каждый день приносит Вам что-то хорошее.",
    "Желаем Вам приятных разговоров, добрых людей и хороших новостей.",
    "Пусть сегодняшний день оставит после себя только хорошие воспоминания.",
    "Желаем Вам спокойствия, достатка и семейного благополучия.",
    "Пусть Ваше настроение будет таким же светлым, как солнечное утро.",
    "Пусть в душе всегда остаётся место для радости и надежды.",
    "Желаем Вам лёгкого дня и спокойного вечера.",
    "Пусть близкие радуют Вас вниманием и заботой.",
    "Желаем Вам крепости духа, здоровья и душевного тепла.",
    "Пусть сегодняшний день подарит Вам приятную встречу.",
    "Пусть всё хорошее приходит в Ваш дом чаще.",
    "Желаем Вам побольше отдыха и поменьше повседневных забот.",
    "Пусть каждый день будет наполнен смыслом и добрыми событиями.",
    "Желаем Вам уюта, спокойствия и благополучия.",
    "Пусть сегодня найдётся время порадовать себя чем-нибудь приятным.",
    "Желаем Вам светлых мыслей и добрых вестей.",
    "Пусть Ваш день проходит в гармонии и хорошем настроении.",
    "Пусть в Вашей жизни всегда будет место для маленьких чудес.",
    "Желаем Вам тепла от близких и радости от каждого дня.",
    "Пусть сегодняшний день будет щедрым на приятные события.",
    "Желаем Вам уверенности, спокойствия и душевного равновесия.",
    "Пусть забота родных согревает Вас каждый день.",
    "Желаем Вам побольше улыбок и поменьше поводов для беспокойства.",
    "Пусть все дороги сегодня ведут Вас к хорошему.",
    "Желаем Вам прекрасного самочувствия и доброго расположения духа.",
    "Пусть в Вашем доме всегда звучат добрые слова.",
    "Пусть сегодняшний день принесёт Вам радость и умиротворение.",
    "Желаем Вам приятных хлопот и радостных событий.",
    "Пусть каждый новый день будет немного лучше предыдущего.",
    "Желаем Вам сил, здоровья и душевной теплоты.",
    "Пусть Вас окружают искренние люди и добрые намерения.",
    "Пусть сегодняшний день будет полон маленьких радостей.",
    "Желаем Вам спокойствия за близких и уверенности в будущем.",
    "Пусть в Вашей душе всегда светит солнце.",
    "Желаем Вам хорошего дня, приятных мыслей и добрых новостей.",
    "Пусть каждый день приносит Вам повод сказать: «Как хорошо!»",
    "Желаем Вам благополучия, домашнего тепла и душевного покоя.",
    "Пусть сегодня всё сложится удачно и принесёт удовлетворение.",
    "Желаем Вам доброго утра, приятного дня и тихого вечера.",
    "Пусть хорошее настроение сопровождает Вас весь день.",
    "Желаем Вам внимания, уважения и искренней заботы.",
    "Пусть в Вашей жизни будет больше света и меньше тревог.",
    "Пусть каждый день напоминает Вам, как много хорошего вокруг.",
    "Желаем Вам здоровья, мира и радости на долгие годы.",
    "Пусть сегодняшний день будет добрым к Вам."
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)

    NotificationHelper.createChannel(this)

    if (
        Build.VERSION.SDK_INT >= 33 &&
        checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) !=
        PackageManager.PERMISSION_GRANTED
    ) {
        requestPermissions(
            arrayOf(Manifest.permission.POST_NOTIFICATIONS),
            1001
        )
    }

    val constraints = Constraints.Builder()
    .setRequiredNetworkType(NetworkType.CONNECTED)
    .build()

val workRequest =
    PeriodicWorkRequestBuilder<ScheduleCheckWorker>(
        20,
        TimeUnit.MINUTES
    )
        .setConstraints(constraints)
        .build()

WorkManager.getInstance(applicationContext)
    .enqueueUniquePeriodicWork(
        "lumio_schedule_check",
        ExistingPeriodicWorkPolicy.UPDATE,
        workRequest
    )
        setContent {
        LumioApp()
        }
    }
}

@Composable
fun LumioApp() {
    val context = androidx.compose.ui.platform.LocalContext.current
    val prefs = remember(context) {
    context.getSharedPreferences("lumio_preferences", android.content.Context.MODE_PRIVATE)
}

val today = remember {
    LocalDate.now(KyivZone).toString()
}

var dailyWish by remember {
    mutableStateOf("")
}

LaunchedEffect(Unit) {
    val savedDate = prefs.getString("wish_date", null)
    val savedWish = prefs.getString("wish_text", null)

    if (savedDate == today && savedWish != null) {
        dailyWish = savedWish
    } else {
        val newWish = dailyWishes.random()

        prefs.edit()
            .putString("wish_date", today)
            .putString("wish_text", newWish)
            .apply()

        dailyWish = newWish
    }
}
    var selectedTab by remember { mutableIntStateOf(0) }
    var schedule by remember { mutableStateOf<List<ScheduleDay>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }
    var changes by remember {
    mutableStateOf<List<ScheduleChange>>(emptyList())
}
var historyError by remember {
    mutableStateOf<String?>(null)
}
    var holidays by remember {
    mutableStateOf<List<PublicHoliday>>(emptyList())
}

var holidaysLoading by remember {
    mutableStateOf(false)
}

var holidaysError by remember {
    mutableStateOf<String?>(null)
}
    
    fun refreshSchedule() {
    loading = true
    error = null

    OutageRepository.loadChanges { result ->
        result.onSuccess {
            changes = it
            historyError = null
        }.onFailure {
            historyError = it.message ?: "Не удалось загрузить историю"
        }
    }

    OutageRepository.loadSchedule { result ->
    result.onSuccess {
        schedule = it

ScheduleChangeNotifier.checkForChanges(
    context,
    it
)

ScheduleReminderPlanner.scheduleReminders(
    context,
    it
)

        error = null
        loading = false
        }.onFailure {
            error = it.message ?: "Не удалось загрузить данные"
            loading = false
        }
    }
}

fun refreshHolidays() {
    holidaysLoading = true
    holidaysError = null

    OutageRepository.loadHolidays(todayKyiv().year) { result ->
        result.onSuccess {
            holidays = it
            holidaysError = null
            holidaysLoading = false
        }.onFailure {
            holidaysError = it.message ?: "Не удалось загрузить праздники"
            holidaysLoading = false
        }
    }
}

LaunchedEffect(Unit) {
    refreshSchedule()
    refreshHolidays()
}

    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = Teal,
            secondary = Amber,
            background = Cream,
            surface = CardWhite
        )
    ) {
        Scaffold(
            containerColor = Cream,
            bottomBar = {
                NavigationBar(
                    containerColor = CardWhite,
                    contentColor = Teal
                ) {
                    val tabs = listOf(
                        Triple("⌂", "Главная", 0),
                        Triple("◷", "График", 1),
                        Triple("▦", "Календарь", 2),
                        Triple("⚙", "Настройки", 3)
                    )

                    tabs.forEach { tab ->
                        NavigationBarItem(
                            selected = selectedTab == tab.third,
                            onClick = { selectedTab = tab.third },
                            icon = {
                                Text(tab.first, fontSize = 23.sp)
                            },
                            label = {
                                Text(tab.second, fontSize = 11.sp)
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = Teal,
                                selectedTextColor = Teal,
                                indicatorColor = Color(0xFFE5EFEB),
                                unselectedIconColor = TextMuted,
                                unselectedTextColor = TextMuted
                            )
                        )
                    }
                }
            }
        ) { padding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
            ) {
                when (selectedTab) {
                    0 -> HomeScreen(
    schedule = schedule,
    holidays = holidays,
    dailyWish = dailyWish,
    holidaysLoading = holidaysLoading,
    holidaysError = holidaysError,
    loading = loading,
    error = error,
    onRefresh = {
        refreshSchedule()
        refreshHolidays()
    }
)
                    1 -> ScheduleScreen(schedule, loading, error, ::refreshSchedule)
                    2 -> CalendarScreen(
    schedule,
    changes,
    loading,
    historyError,
    ::refreshSchedule
)
                    3 -> SettingsScreen()
                }
            }
        }
    }
}

@Composable
fun Page(content: @Composable ColumnScope.() -> Unit) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Cream),
        contentPadding = PaddingValues(
            start = 20.dp,
            end = 20.dp,
            top = 24.dp,
            bottom = 28.dp
        ),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Column(
                verticalArrangement = Arrangement.spacedBy(16.dp),
                content = content
            )
        }
    }
}

fun todayKyiv(): LocalDate = LocalDate.now(KyivZone)

fun findDay(schedule: List<ScheduleDay>, date: LocalDate): ScheduleDay? {
    return schedule.find { it.day == date.toString() }
}

fun formatTime(minutes: Int): String {
    val hour = minutes / 60
    val minute = minutes % 60
    return "%02d:%02d".format(hour, minute)
}

fun isOutageNow(day: ScheduleDay): Boolean {
    val now = LocalTime.now(KyivZone)
    val currentMinutes = now.hour * 60 + now.minute

    return day.slots.any { (start, end) ->
        currentMinutes >= start && currentMinutes < end
    }
}

fun nextOutage(day: ScheduleDay): Pair<Int, Int>? {
    val now = LocalTime.now(KyivZone)
    val currentMinutes = now.hour * 60 + now.minute

    return day.slots
        .filter { it.first > currentMinutes }
        .minByOrNull { it.first }
}

@Composable
fun HomeScreen(
    schedule: List<ScheduleDay>,
    dailyWish: String,
    holidays: List<PublicHoliday>,
    holidaysLoading: Boolean,
    holidaysError: String?,
    loading: Boolean,
    error: String?,
    onRefresh: () -> Unit
) {
    val today = todayKyiv()
val todayData = findDay(schedule, today)

val dateText = today.format(
    DateTimeFormatter.ofPattern("d MMMM, EEEE", Locale("ru"))
)

val todayHoliday = holidays.firstOrNull {
    it.date == today.toString()
}

Page {
        Text(
            "Lumio",
            fontSize = 30.sp,
            fontWeight = FontWeight.Bold,
            color = DarkTeal
        )

        Text(
            dateText.replaceFirstChar { it.uppercase() },
            fontSize = 15.sp,
            color = TextMuted
        )

        CardBlock {
            Text(
                "СОСТОЯНИЕ ПО ГРАФИКУ",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = TextMuted
            )

            Spacer(Modifier.height(14.dp))

            if (loading && todayData == null) {
                Text("Загружаем расписание...", color = TextMuted)
            } else if (error != null && todayData == null) {
                Text(
                    "Не удалось получить расписание",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = DarkTeal
                )
                Text(error, color = TextMuted, fontSize = 13.sp)
            } else if (todayData == null ||
                todayData.status == "WaitingForSchedule"
            ) {
                Text(
                    "График ещё не опубликован",
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold,
                    color = DarkTeal
                )
                Text(
                    "Ожидаем обновления от поставщика электроэнергии.",
                    color = TextMuted,
                    fontSize = 14.sp
                )
            } else {
                val outage = isOutageNow(todayData)
                val next = nextOutage(todayData)

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(14.dp)
                            .background(
                                if (outage) Amber else Teal,
                                CircleShape
                            )
                    )

                    Spacer(Modifier.width(10.dp))

                    Text(
                        if (outage) "По графику сейчас отключение"
                        else "По графику сейчас свет должен быть",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = DarkTeal
                    )
                }

                Spacer(Modifier.height(10.dp))

                if (outage) {
                    val current = todayData.slots.firstOrNull {
                        val now = LocalTime.now(KyivZone)
                        val minutes = now.hour * 60 + now.minute
                        minutes >= it.first && minutes < it.second
                    }

                    Text(
                        current?.let {
                            "Плановое отключение до ${formatTime(it.second)}"
                        } ?: "Плановое отключение",
                        fontSize = 14.sp,
                        color = TextMuted
                    )
                } else if (next != null) {
                    Text(
                        "Ближайшее отключение: ${formatTime(next.first)}",
                        fontSize = 14.sp,
                        color = TextMuted
                    )
                } else {
                    Text(
                        "Больше плановых отключений сегодня нет.",
                        fontSize = 14.sp,
                        color = TextMuted
                    )
                }
            }
        }

        CardBlock {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("!", fontSize = 23.sp, color = Amber)
                Spacer(Modifier.width(10.dp))

                Column {
                    Text(
                        "Плановые отключения",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = DarkTeal
                    )

                    Text(
                        if (todayData == null) {
                            "Информация пока недоступна"
                        } else if (todayData.status == "WaitingForSchedule") {
                            "Расписание ещё не опубликовано"
                        } else if (todayData.slots.isEmpty()) {
                            "Плановых отключений нет"
                        } else {
                            "Сегодня запланировано ${todayData.slots.size} периода отключения"
                        },
                        fontSize = 14.sp,
                        color = TextMuted
                    )
                }
            }
        }

        SectionTitle("Сегодняшний график")

        if (todayData != null && todayData.status == "ScheduleApplies") {
            ScheduleTimeline(todayData)
        } else {
            CardBlock {
                Text(
                    if (loading) "Загружаем график..."
                    else "График на сегодня пока недоступен.",
                    color = TextMuted,
                    fontSize = 15.sp
                )
            }
        }

        SectionTitle("Праздник дня")

CardBlock {
    when {
        holidaysLoading && todayHoliday == null -> {
            Text(
                "Загружаем календарь праздников...",
                fontSize = 15.sp,
                color = TextMuted
            )
        }

        holidaysError != null && todayHoliday == null -> {
            Text(
                "Не удалось загрузить календарь праздников.",
                fontSize = 15.sp,
                color = TextMuted
            )
        }

        todayHoliday != null -> {
            var showHolidayInfo by remember(todayHoliday.date) {
                mutableStateOf(false)
            }

            Text(
                todayHoliday.localName.ifBlank { todayHoliday.name },
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = DarkTeal,
                modifier = Modifier.clickable {
                    showHolidayInfo = !showHolidayInfo
                }
            )

            Text(
                "Праздничная дата в Украине",
                fontSize = 13.sp,
                color = TextMuted
            )

            if (showHolidayInfo) {
    Spacer(Modifier.height(8.dp))
    Text(
        getHolidayDescription(todayHoliday),
        fontSize = 14.sp,
        lineHeight = 21.sp,
        color = TextDark
    )
}

            Text(
                "Нажмите на название, чтобы узнать больше.",
                fontSize = 12.sp,
                color = TextMuted
            )
        }

        else -> {
            Text(
                "Сегодня нет праздников.",
                fontSize = 15.sp,
                color = TextDark
            )
        }
    }
}

        SectionTitle("Пожелание дня")

CardBlock {
    Text(
        dailyWish,
        fontSize = 17.sp,
        lineHeight = 25.sp,
        fontWeight = FontWeight.Medium,
        color = DarkTeal
    )
}

        RefreshButton(loading, onRefresh)
    }
}

@Composable
fun ScheduleScreen(
    schedule: List<ScheduleDay>,
    loading: Boolean,
    error: String?,
    onRefresh: () -> Unit
) {
    val today = todayKyiv()
    val tomorrow = today.plusDays(1)

    Page {
        Text(
            "График отключений",
            fontSize = 27.sp,
            fontWeight = FontWeight.Bold,
            color = DarkTeal
        )

        Text(
            "Группа 12.1 · Кривой Рог",
            fontSize = 15.sp,
            color = TextMuted
        )

        if (error != null && schedule.isEmpty()) {
            CardBlock {
                Text(
                    "Не удалось загрузить расписание",
                    fontWeight = FontWeight.Bold,
                    color = DarkTeal
                )
                Text(error, color = TextMuted, fontSize = 13.sp)
            }
        }

        ScheduleDateCard(
            "Сегодня",
            findDay(schedule, today),
            loading
        )

        ScheduleDateCard(
            "Завтра",
            findDay(schedule, tomorrow),
            loading
        )

        RefreshButton(loading, onRefresh)

        Text(
            "Информация основана на плановом графике поставщика электроэнергии.",
            fontSize = 12.sp,
            color = TextMuted,
            lineHeight = 18.sp
        )
    }
}

@Composable
fun ScheduleDateCard(
    title: String,
    day: ScheduleDay?,
    loading: Boolean
) {
    CardBlock {
        Text(
            title,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = DarkTeal
        )

        Spacer(Modifier.height(12.dp))

        when {
            day == null && loading -> {
                Text("Загружаем данные...", color = TextMuted)
            }

            day == null -> {
                Text("Нет данных за этот день.", color = TextMuted)
            }

            day.status == "WaitingForSchedule" -> {
                Text(
                    "Расписание ещё не опубликовано",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = DarkTeal
                )
            }

            day.slots.isEmpty() -> {
                Text(
                    "Плановых отключений нет.",
                    fontSize = 15.sp,
                    color = Teal
                )
            }

            else -> {
                ScheduleTimeline(day)

                Spacer(Modifier.height(14.dp))

                day.slots.forEachIndexed { index, slot ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            Modifier
                                .size(9.dp)
                                .background(Amber, CircleShape)
                        )

                        Spacer(Modifier.width(10.dp))

                        Text(
                            "${formatTime(slot.first)} — ${formatTime(slot.second)}",
                            fontSize = 16.sp,
                            color = TextDark,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ScheduleTimeline(day: ScheduleDay) {
    Column {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(18.dp)
        ) {
            drawRoundRect(
                color = Teal,
                size = size,
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(
                    20.dp.toPx()
                )
            )

            day.slots.forEach { slot ->
                val start = slot.first.coerceIn(0, 1440)
                val end = slot.second.coerceIn(0, 1440)

                if (end > start) {
                    drawRect(
                        color = Amber,
                        topLeft = Offset(
                            x = size.width * start / 1440f,
                            y = 0f
                        ),
                        size = Size(
                            width = size.width * (end - start) / 1440f,
                            height = size.height
                        )
                    )
                }
            }
        }

        Spacer(Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("00:00", color = TextMuted, fontSize = 11.sp)
            Text("06:00", color = TextMuted, fontSize = 11.sp)
            Text("12:00", color = TextMuted, fontSize = 11.sp)
            Text("18:00", color = TextMuted, fontSize = 11.sp)
            Text("24:00", color = TextMuted, fontSize = 11.sp)
        }

        Spacer(Modifier.height(10.dp))

        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier
                    .size(9.dp)
                    .background(Teal, CircleShape)
            )
            Spacer(Modifier.width(6.dp))
            Text("Свет по графику", fontSize = 12.sp, color = TextMuted)

            Spacer(Modifier.width(16.dp))

            Box(
                Modifier
                    .size(9.dp)
                    .background(Amber, CircleShape)
            )
            Spacer(Modifier.width(6.dp))
            Text("Отключение", fontSize = 12.sp, color = TextMuted)
        }
    }
}

@Composable
fun RefreshButton(
    loading: Boolean,
    onRefresh: () -> Unit
) {
    Button(
        onClick = onRefresh,
        enabled = !loading,
        modifier = Modifier.fillMaxWidth(),
        colors = ButtonDefaults.buttonColors(
            containerColor = Teal
        ),
        shape = RoundedCornerShape(16.dp)
    ) {
        Text(
            if (loading) "Обновляем..." else "Обновить расписание",
            fontSize = 15.sp
        )
    }
}


fun findCalendarDay(
    schedule: List<ScheduleDay>,
    changes: List<ScheduleChange>,
    date: LocalDate
): ScheduleDay? {
    val scheduled = findDay(schedule, date)

    if (scheduled != null && scheduled.status == "ScheduleApplies") {
        return scheduled
    }

    val change = changes
        .filter { it.day == date.toString() }
        .maxByOrNull { it.detectedAt }

    if (change != null) {
        return ScheduleDay(
            day = date.toString(),
            status = "ScheduleApplies",
            slots = change.newSlots
        )
    }

    return scheduled
}

fun hasCalendarRecord(
    schedule: List<ScheduleDay>,
    changes: List<ScheduleChange>,
    date: LocalDate
): Boolean {
    return schedule.any {
        it.day == date.toString() &&
            it.status == "ScheduleApplies"
    } || changes.any {
        it.day == date.toString()
    }
}

@Composable
fun CalendarScreen(
    schedule: List<ScheduleDay>,
    changes: List<ScheduleChange>,
    loading: Boolean,
    historyError: String?,
    onRefresh: () -> Unit
) {
    var selectedDate by remember {
        mutableStateOf(todayKyiv())
    }

    val month = selectedDate.format(
        DateTimeFormatter.ofPattern("LLLL yyyy", Locale("ru"))
    )

    val selectedDay = findCalendarDay(
        schedule,
        changes,
        selectedDate
    )

    Page {
        Text(
            "Календарь",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            color = DarkTeal
        )

        Text(
            "Сохранённые графики отключений",
            fontSize = 15.sp,
            color = TextMuted
        )

        CardBlock {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    month.replaceFirstChar { it.uppercase() },
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold,
                    color = DarkTeal
                )

                Row {
                    Text(
                        "‹",
                        fontSize = 30.sp,
                        color = Teal,
                        modifier = Modifier.clickable {
                            selectedDate = selectedDate.minusMonths(1)
                        }
                    )

                    Spacer(Modifier.width(22.dp))

                    Text(
                        "›",
                        fontSize = 30.sp,
                        color = Teal,
                        modifier = Modifier.clickable {
                            selectedDate = selectedDate.plusMonths(1)
                        }
                    )
                }
            }

            Spacer(Modifier.height(16.dp))

            val weekdays = listOf(
                "Пн", "Вт", "Ср", "Чт", "Пт", "Сб", "Вс"
            )

            Row(Modifier.fillMaxWidth()) {
                weekdays.forEach {
                    Box(
                        Modifier.weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            it,
                            color = TextMuted,
                            fontSize = 12.sp
                        )
                    }
                }
            }

            Spacer(Modifier.height(10.dp))

            val firstDay = selectedDate.withDayOfMonth(1)
            val offset = firstDay.dayOfWeek.value - 1
            val days = firstDay.lengthOfMonth()

            for (week in 0 until 6) {
                Row(Modifier.fillMaxWidth()) {
                    for (day in 0 until 7) {
                        val number = week * 7 + day - offset + 1
                        val valid = number in 1..days

                        val date = if (valid) {
                            firstDay.withDayOfMonth(number)
                        } else {
                            null
                        }

                        val isSelected = date == selectedDate
                        val hasRecord = date?.let {
                            hasCalendarRecord(schedule, changes, it)
                        } == true

                        val dayData = date?.let {
                            findCalendarDay(schedule, changes, it)
                        }

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .aspectRatio(1f)
                                .padding(2.dp)
                                .background(
                                    if (isSelected) Color(0xFFE5EFEB)
                                    else Color.Transparent,
                                    RoundedCornerShape(12.dp)
                                )
                                .clickable {
                                    if (date != null) {
                                        selectedDate = date
                                    }
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            if (valid) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    Text(
                                        number.toString(),
                                        color = if (isSelected) Teal
                                        else TextDark,
                                        fontWeight = if (isSelected) {
                                            FontWeight.Bold
                                        } else {
                                            FontWeight.Normal
                                        }
                                    )

                                    if (hasRecord) {
                                        Spacer(Modifier.height(3.dp))

                                        Box(
                                            Modifier
                                                .size(5.dp)
                                                .background(
                                                    if (dayData?.slots?.isNotEmpty() == true) {
                                                        Amber
                                                    } else {
                                                        Teal
                                                    },
                                                    CircleShape
                                                )
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier
                        .size(8.dp)
                        .background(Amber, CircleShape)
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    "Есть отключения по графику",
                    fontSize = 11.sp,
                    color = TextMuted
                )

                Spacer(Modifier.width(14.dp))

                Box(
                    Modifier
                        .size(8.dp)
                        .background(Teal, CircleShape)
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    "График без отключений",
                    fontSize = 11.sp,
                    color = TextMuted
                )
            }
        }

        CardBlock {
            Text(
                selectedDate.format(
                    DateTimeFormatter.ofPattern(
                        "d MMMM yyyy",
                        Locale("ru")
                    )
                ).replaceFirstChar { it.uppercase() },
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = DarkTeal
            )

            Spacer(Modifier.height(12.dp))

            when {
                selectedDay == null &&
                    loading -> {
                    Text(
                        "Загружаем данные...",
                        color = TextMuted
                    )
                }

                selectedDay == null -> {
                    Text(
                        "За эту дату нет сохранённых данных о графике.",
                        fontSize = 15.sp,
                        color = TextMuted,
                        lineHeight = 22.sp
                    )
                }

                selectedDay.status == "WaitingForSchedule" -> {
                    Text(
                        "График на эту дату ещё не опубликован.",
                        fontSize = 15.sp,
                        color = TextMuted
                    )
                }

                selectedDay.slots.isEmpty() -> {
                    Text(
                        "По сохранённому графику плановых отключений нет.",
                        fontSize = 15.sp,
                        color = Teal
                    )
                }

                else -> {
                    Text(
                        "Плановые отключения:",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = DarkTeal
                    )

                    Spacer(Modifier.height(8.dp))

                    selectedDay.slots.forEach { slot ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                Modifier
                                    .size(9.dp)
                                    .background(Amber, CircleShape)
                            )

                            Spacer(Modifier.width(10.dp))

                            Text(
                                "${formatTime(slot.first)} — ${formatTime(slot.second)}",
                                fontSize = 16.sp,
                                color = TextDark
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            Text(
                "Данные показывают плановый график, а не подтверждённое фактическое отключение электричества.",
                fontSize = 12.sp,
                color = TextMuted,
                lineHeight = 18.sp
            )

            if (historyError != null) {
                Spacer(Modifier.height(8.dp))
                Text(
                    "Не удалось обновить историю: $historyError",
                    fontSize = 12.sp,
                    color = TextMuted
                )
            }
        }

        RefreshButton(loading, onRefresh)
    }
}



@Composable
fun SettingsScreen() {
    val context = LocalContext.current

    val notificationsEnabled = remember {
        mutableStateOf(
            NotificationManagerCompat.from(context).areNotificationsEnabled()
        )
    }

    Page {
        Text(
            "Настройки",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            color = DarkTeal
        )

        CardBlock {
            Text(
                "Группа отключений",
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                color = DarkTeal
            )

            Spacer(Modifier.height(8.dp))

            Text("12.1", fontSize = 16.sp, color = TextDark)
            Text("Кривой Рог, Украина", fontSize = 14.sp, color = TextMuted)
        }

        CardBlock {
            Text(
                "Работа приложения",
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                color = DarkTeal
            )

            Spacer(Modifier.height(12.dp))

            Text(
                "Уведомления",
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
                color = TextDark
            )

            Text(
                if (notificationsEnabled.value) "Включены" else "Выключены",
                fontSize = 14.sp,
                color = if (notificationsEnabled.value) DarkTeal else TextMuted
            )

            Spacer(Modifier.height(8.dp))

            Button(
                onClick = {
                    val intent = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                        .putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
                    context.startActivity(intent)
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Настроить уведомления")
            }

            OutlinedButton(
                onClick = {
                    notificationsEnabled.value =
                        NotificationManagerCompat.from(context).areNotificationsEnabled()
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Обновить статус")
            }

            Spacer(Modifier.height(16.dp))

            Text(
                "Автозапуск и работа в фоне",
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
                color = TextDark
            )

            Text(
                "Проверьте, что автозапуск и работа в фоне разрешены в настройках телефона.",
                fontSize = 14.sp,
                color = TextMuted
            )

            Spacer(Modifier.height(8.dp))

            Button(
                onClick = {
                    val intent = Intent(
                        Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                        Uri.parse("package:${context.packageName}")
                    )
                    context.startActivity(intent)
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Открыть настройки приложения")
            }
        }

        CardBlock {
            Text(
                "О приложении",
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                color = DarkTeal
            )

            Spacer(Modifier.height(8.dp))

            Text("Lumio", fontSize = 16.sp, color = TextDark)
            Text("Версия 1.0", fontSize = 14.sp, color = TextMuted)
        }
    }
}


@Composable
fun SectionTitle(title: String) {
    Text(
        title,
        fontSize = 20.sp,
        fontWeight = FontWeight.Bold,
        color = DarkTeal
    )
}

@Composable
fun CardBlock(content: @Composable ColumnScope.() -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(
            containerColor = CardWhite
        ),
        border = androidx.compose.foundation.BorderStroke(1.dp, Border),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            content = content
        )
    }
}
