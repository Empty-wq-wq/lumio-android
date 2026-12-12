
package com.lumio.app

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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.time.LocalDate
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

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            LumioApp()
        }
    }
}


@Composable
fun LumioApp() {
    var selectedTab by remember { mutableIntStateOf(0) }

    var schedule by remember {
        mutableStateOf<List<ScheduleDay>>(emptyList())
    }

    var loading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        OutageRepository.loadSchedule { result ->
            result.onSuccess {
                schedule = it
                error = null
                loading = false
            }.onFailure {
                error = it.message ?: "Не удалось загрузить расписание"
                loading = false
            }
        }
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
                    0 -> HomeScreen()
                    1 -> ScheduleScreen()
                    2 -> CalendarScreen()
                    3 -> SettingsScreen()
                }
            }
        }
    }
}


@Composable
fun Page(
    content: @Composable ColumnScope.() -> Unit
) {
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
            Column(content = content)
        }
    }
}

@Composable
fun HomeScreen() {
    val today = LocalDate.now()
    val dateText = today.format(
        DateTimeFormatter.ofPattern(
            "d MMMM, EEEE",
            Locale("ru")
        )
    )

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

        Spacer(Modifier.height(2.dp))

        CardBlock {
            Text(
                "ТЕКУЩИЙ СТАТУС",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = TextMuted
            )

            Spacer(Modifier.height(14.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier.size(112.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(Modifier.fillMaxSize()) {
                        drawArc(
                            color = Border,
                            startAngle = -90f,
                            sweepAngle = 360f,
                            useCenter = false,
                            style = androidx.compose.ui.graphics.drawscope.Stroke(
                                width = 10.dp.toPx(),
                                cap = StrokeCap.Round
                            )
                        )
                        drawArc(
                            color = Amber,
                            startAngle = -90f,
                            sweepAngle = 90f,
                            useCenter = false,
                            style = androidx.compose.ui.graphics.drawscope.Stroke(
                                width = 10.dp.toPx(),
                                cap = StrokeCap.Round
                            )
                        )
                    }

                    Text("—", fontSize = 30.sp, color = TextMuted)
                }

                Spacer(Modifier.width(18.dp))

                Column {
                    Text(
                        "Статус уточняется",
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Bold,
                        color = DarkTeal
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "Ожидаем данные о наличии электричества",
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
                        "Информация появится после загрузки графика",
                        fontSize = 14.sp,
                        color = TextMuted
                    )
                }
            }
        }

        SectionTitle("Сегодняшний график")

        CardBlock {
            Text(
                "Расписание пока загружается",
                fontSize = 15.sp,
                color = TextMuted
            )
        }

        SectionTitle("Праздник дня")

        CardBlock {
            Text(
                "Информация о праздниках появится после подключения календаря.",
                fontSize = 15.sp,
                color = TextDark
            )
        }

        SectionTitle("Пожелание дня")

        CardBlock {
            Text(
                "Желаем вам хорошего дня, крепкого здоровья и приятных новостей.",
                fontSize = 17.sp,
                lineHeight = 25.sp,
                fontWeight = FontWeight.Medium,
                color = DarkTeal
            )
        }
    }
}

@Composable
fun ScheduleScreen() {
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

        ScheduleDayCard("Сегодня")
        ScheduleDayCard("Завтра")
    }
}

@Composable
fun ScheduleDayCard(title: String) {
    CardBlock {
        Text(
            title,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = DarkTeal
        )

        Spacer(Modifier.height(12.dp))

        Text(
            "График будет показан после подключения источника данных.",
            fontSize = 15.sp,
            color = TextMuted,
            lineHeight = 22.sp
        )

        Spacer(Modifier.height(14.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("00:00", color = TextMuted, fontSize = 12.sp)
            Text("06:00", color = TextMuted, fontSize = 12.sp)
            Text("12:00", color = TextMuted, fontSize = 12.sp)
            Text("18:00", color = TextMuted, fontSize = 12.sp)
            Text("24:00", color = TextMuted, fontSize = 12.sp)
        }

        Spacer(Modifier.height(7.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(13.dp)
                .background(Border, CircleShape)
        ) {
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(13.dp)
                    .background(Color(0xFFE8E3D9), CircleShape)
            )
        }

        Spacer(Modifier.height(8.dp))

        Text(
            "Данные пока недоступны",
            fontSize = 13.sp,
            color = TextMuted
        )
    }
}

@Composable
fun CalendarScreen() {
    var selectedDate by remember { mutableStateOf(LocalDate.now()) }
    val month = selectedDate.format(
        DateTimeFormatter.ofPattern("LLLL yyyy", Locale("ru"))
    )

    Page {
        Text(
            "Календарь",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            color = DarkTeal
        )

        Text(
            "История отключений электричества",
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

            val weekdays = listOf("Пн", "Вт", "Ср", "Чт", "Пт", "Сб", "Вс")

            Row(Modifier.fillMaxWidth()) {
                weekdays.forEach {
                    Box(
                        Modifier.weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(it, color = TextMuted, fontSize = 12.sp)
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
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .aspectRatio(1f)
                                .padding(2.dp)
                                .background(
                                    if (
                                        number == LocalDate.now().dayOfMonth &&
                                        selectedDate.month == LocalDate.now().month &&
                                        selectedDate.year == LocalDate.now().year
                                    ) Color(0xFFE5EFEB)
                                    else Color.Transparent,
                                    RoundedCornerShape(12.dp)
                                )
                                .clickable {
                                    if (number in 1..days) {
                                        selectedDate = selectedDate.withDayOfMonth(number)
                                    }
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            if (number in 1..days) {
                                Text(
                                    number.toString(),
                                    color = if (
                                        number == selectedDate.dayOfMonth
                                    ) Teal else TextDark,
                                    fontWeight = if (
                                        number == selectedDate.dayOfMonth
                                    ) FontWeight.Bold else FontWeight.Normal
                                )
                            }
                        }
                    }
                }
            }
        }

        CardBlock {
            Text(
                selectedDate.format(
                    DateTimeFormatter.ofPattern("d MMMM yyyy", Locale("ru"))
                ).replaceFirstChar { it.uppercase() },
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = DarkTeal
            )

            Spacer(Modifier.height(10.dp))

            Text(
                "История отключений появится после подключения данных.",
                fontSize = 15.sp,
                color = TextMuted,
                lineHeight = 22.sp
            )
        }
    }
}

@Composable
fun SettingsScreen() {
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
            Text(
                "12.1",
                fontSize = 16.sp,
                color = TextDark
            )
            Text(
                "Кривой Рог, Украина",
                fontSize = 14.sp,
                color = TextMuted
            )
        }

        CardBlock {
            Text(
                "О приложении",
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                color = DarkTeal
            )
            Spacer(Modifier.height(8.dp))
            Text(
                "Lumio",
                fontSize = 16.sp,
                color = TextDark
            )
            Text(
                "Версия 1.0",
                fontSize = 14.sp,
                color = TextMuted
            )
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
fun CardBlock(
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(
            containerColor = CardWhite
        ),
        border = androidx.compose.foundation.BorderStroke(
            1.dp,
            Border
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 0.dp
        )
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            content = content
        )
    }
}
