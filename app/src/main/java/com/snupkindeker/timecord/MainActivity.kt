package com.snupkindeker.timecord

import android.content.ClipData
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.ClipEntry
import androidx.compose.ui.platform.LocalClipboard
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.snupkindeker.timecord.ui.theme.TimecordTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZoneOffset
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import androidx.compose.ui.res.stringResource

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val clipboard = LocalClipboard.current
    val locale = LocalConfiguration.current.locales[0]

    var date by remember { mutableStateOf(LocalDate.now()) }
    var time by remember { mutableStateOf(LocalTime.now().withSecond(0).withNano(0)) }
    var zone by remember { mutableStateOf(ZoneId.systemDefault()) }

    var showDatePicker by remember { mutableStateOf(false) }
    var showTimePicker by remember { mutableStateOf(false) }
    var showZonePicker by remember { mutableStateOf(false) }

    val zdt = remember(date, time, zone) {
        ZonedDateTime.of(date, time, zone)
    }

    Column(
        Modifier
            .fillMaxSize()
            .systemBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(stringResource(R.string.app_name), style = MaterialTheme.typography.headlineMedium)

        OutlinedButton(onClick = { showDatePicker = true }, modifier = Modifier.fillMaxWidth()) {
            Text(stringResource(
                R.string.label_date,
                date.format(DateTimeFormatter.ofPattern("dd.MM.yyyy"))
            ))
        }

        OutlinedButton(onClick = { showTimePicker = true }, modifier = Modifier.fillMaxWidth()) {
            Text(stringResource(
                R.string.label_time,
                time.format(DateTimeFormatter.ofPattern("HH:mm"))
            ))
        }

        OutlinedButton(onClick = { showZonePicker = true }, modifier = Modifier.fillMaxWidth()) {
            Text(stringResource(R.string.label_timezone, zone.id))
        }

        Spacer(Modifier.height(4.dp))
        Text(stringResource(R.string.section_discord_preview), style = MaterialTheme.typography.titleMedium)
        Text(
            stringResource(R.string.section_discord_hint),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        TimestampGenerator.styles.forEach { style ->
            val ts = TimestampGenerator.generate(zdt.toEpochSecond(), style)
            val preview = TimestampGenerator.preview(zdt, style, locale)
            val copiedMessage = stringResource(R.string.toast_copied, ts)

            TimestampStyleCard(
                preview = preview,
                timestamp = ts,
                onCopy = {
                    scope.launch {
                        clipboard.setClipEntry(
                            ClipEntry(ClipData.newPlainText("timestamp", ts))
                        )
                    }
                    Toast.makeText(
                        context,
                        copiedMessage,
                        Toast.LENGTH_SHORT
                    ).show()
                }
            )
        }

        Spacer(Modifier.height(8.dp))
    }

    // ---------- Диалоги ----------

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
                        date = Instant.ofEpochMilli(it).atZone(ZoneOffset.UTC).toLocalDate()
                    }
                    showDatePicker = false
                }) { Text(stringResource(R.string.dialog_ok)) }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text(stringResource(R.string.dialog_cancel)) }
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
                }) { Text(stringResource(R.string.dialog_ok)) }
            },
            dismissButton = {
                TextButton(onClick = { showTimePicker = false }) { Text(stringResource(R.string.dialog_cancel)) }
            },
            text = { TimePicker(state = state) }
        )
    }

    if (showZonePicker) {
        AlertDialog(
            onDismissRequest = { showZonePicker = false },
            confirmButton = {},
            title = { Text(stringResource(R.string.dialog_timezone_title)) },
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

@Composable
private fun TimestampStyleCard(
    preview: String,
    timestamp: String,
    onCopy: () -> Unit
) {
    var justCopied by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 8.dp, top = 12.dp, bottom = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f)) {
                // Крупно — как увидит собеседник в Discord
                Text(
                    preview,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Medium
                )
                Spacer(Modifier.height(4.dp))
                // Мелко — сам тег, который уйдёт в чат
                Text(
                    timestamp,
                    fontFamily = FontFamily.Monospace,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            TextButton(
                onClick = {
                    onCopy()
                    justCopied = true
                    scope.launch {
                        delay(1500)
                        justCopied = false
                    }
                }
            ) {
                Text(if (justCopied) stringResource(R.string.button_copied) else stringResource(R.string.button_copy))
            }
        }
    }
}