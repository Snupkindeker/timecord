package com.snupkindeker.timecord

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.snupkindeker.timecord.ui.theme.TimecordTheme
import java.time.*
import java.time.format.DateTimeFormatter

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            TimecordTheme {
                Surface(Modifier.fillMaxSize()) {
                    MainScreen()
                }
            }
        }
    }
}

private val COMMON_ZONES: List<Pair<String, ZoneId>> = listOf(
    "System default" to ZoneId.systemDefault(),
    "UTC" to ZoneId.of("UTC"),
    "МСК · Europe/Moscow" to ZoneId.of("Europe/Moscow"),
    "МСК-1 · Europe/Kaliningrad" to ZoneId.of("Europe/Kaliningrad"),
    "МСК+1 · Europe/Samara" to ZoneId.of("Europe/Samara"),
    "МСК+2 · Asia/Yekaterinburg" to ZoneId.of("Asia/Yekaterinburg"),
    "МСК+3 · Asia/Omsk" to ZoneId.of("Asia/Omsk"),
    "МСК+4 · Asia/Novosibirsk" to ZoneId.of("Asia/Novosibirsk"),
    "МСК+5 · Asia/Irkutsk" to ZoneId.of("Asia/Irkutsk"),
    "МСК+6 · Asia/Yakutsk" to ZoneId.of("Asia/Yakutsk"),
    "МСК+7 · Asia/Vladivostok" to ZoneId.of("Asia/Vladivostok"),
    "МСК+8 · Asia/Magadan" to ZoneId.of("Asia/Magadan"),
    "МСК+9 · Asia/Kamchatka" to ZoneId.of("Asia/Kamchatka"),
    "Europe/London" to ZoneId.of("Europe/London"),
    "Europe/Berlin" to ZoneId.of("Europe/Berlin"),
    "America/New_York" to ZoneId.of("America/New_York"),
    "America/Los_Angeles" to ZoneId.of("America/Los_Angeles"),
    "Asia/Tokyo" to ZoneId.of("Asia/Tokyo"),
    "Asia/Shanghai" to ZoneId.of("Asia/Shanghai"),
)

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun MainScreen() {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current

    var date by remember { mutableStateOf(LocalDate.now()) }
    var time by remember { mutableStateOf(LocalTime.now().withSecond(0).withNano(0)) }
    var zone by remember { mutableStateOf(ZoneId.systemDefault()) }
    var style by remember { mutableStateOf('f') }

    var showDatePicker by remember { mutableStateOf(false) }
    var showTimePicker by remember { mutableStateOf(false) }
    var showZonePicker by remember { mutableStateOf(false) }

    val zdt = remember(date, time, zone) {
        ZonedDateTime.of(date, time, zone)
    }
    val timestamp = remember(zdt, style) {
        TimestampGenerator.generate(zdt.toEpochSecond(), style)
    }

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Timecord", style = MaterialTheme.typography.headlineMedium)

        OutlinedButton(
            onClick = { showDatePicker = true },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Дата: ${date.format(DateTimeFormatter.ofPattern("dd.MM.yyyy"))}")
        }

        OutlinedButton(
            onClick = { showTimePicker = true },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Время: ${time.format(DateTimeFormatter.ofPattern("HH:mm"))}")
        }

        OutlinedButton(
            onClick = { showZonePicker = true },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Пояс: ${zone.id}")
        }

        Text("Стиль отображения", style = MaterialTheme.typography.titleMedium)

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            TimestampGenerator.styles.forEach { (s, _) ->
                FilterChip(
                    selected = style == s,
                    onClick = { style = s },
                    label = { Text(s.uppercase()) }
                )
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant
            )
        ) {
            Column(Modifier.padding(16.dp)) {
                Text(
                    "Превью",
                    style = MaterialTheme.typography.labelMedium
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    timestamp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleLarge
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    zdt.format(DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm zzz")),
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }

        Button(
            onClick = {
                clipboard.setText(AnnotatedString(timestamp))
                Toast.makeText(context, "Скопировано", Toast.LENGTH_SHORT).show()
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Копировать timestamp")
        }
    }

    // --- Диалоги ---

    if (showDatePicker) {
        val state = rememberDatePickerState(
            initialSelectedDateMillis = date
                .atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    state.selectedDateMillis?.let {
                        date = Instant.ofEpochMilli(it)
                            .atZone(ZoneOffset.UTC).toLocalDate()
                    }
                    showDatePicker = false
                }) { Text("OK") }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text("Отмена") }
            }
        ) { DatePicker(state = state) }
    }

    if (showTimePicker) {
        val state = rememberTimePickerState(
            initialHour = time.hour,
            initialMinute = time.minute,
            is24Hour = true
        )
        AlertDialog(
            onDismissRequest = { showTimePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    time = LocalTime.of(state.hour, state.minute)
                    showTimePicker = false
                }) { Text("OK") }
            },
            dismissButton = {
                TextButton(onClick = { showTimePicker = false }) { Text("Отмена") }
            },
            text = { TimePicker(state = state) }
        )
    }

    if (showZonePicker) {
        AlertDialog(
            onDismissRequest = { showZonePicker = false },
            confirmButton = {},
            title = { Text("Часовой пояс") },
            text = {
                Column(Modifier.verticalScroll(rememberScrollState())) {
                    COMMON_ZONES.forEach { (label, z) ->
                        TextButton(
                            onClick = { zone = z; showZonePicker = false },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                label,
                                modifier = Modifier.fillMaxWidth(),
                                color = if (z == zone)
                                    MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        )
    }
}