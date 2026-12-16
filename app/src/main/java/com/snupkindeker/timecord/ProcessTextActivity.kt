package com.snupkindeker.timecord

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.snupkindeker.timecord.ui.theme.TimecordTheme
import java.time.format.DateTimeFormatter

class ProcessTextActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val rawText = intent.getCharSequenceExtra(Intent.EXTRA_PROCESS_TEXT)?.toString()
            ?: intent.getCharSequenceExtra(Intent.EXTRA_PROCESS_TEXT_READONLY)?.toString()
            ?: ""

        setContent {
            TimecordTheme {
                Dialog(onDismissRequest = { finish() }) {
                    Surface(
                        shape = MaterialTheme.shapes.large,
                        tonalElevation = 6.dp
                    ) {
                        ProcessTextContent(rawText) { finish() }
                    }
                }
            }
        }
    }
}

@Composable
private fun ProcessTextContent(rawText: String, onDone: () -> Unit) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current

    val result = remember(rawText) { TimestampParser.parse(rawText) }

    Column(Modifier.padding(20.dp)) {
        Text("Timecord", style = MaterialTheme.typography.titleLarge)
        Spacer(Modifier.height(12.dp))

        when {
            !result.success -> {
                Text(
                    "Ошибка: ${result.error}",
                    color = MaterialTheme.colorScheme.error
                )
                Spacer(Modifier.height(16.dp))
                TextButton(onClick = onDone) { Text("Закрыть") }
            }
            else -> {
                val zdt = result.zonedDateTime!!
                Text(
                    zdt.format(DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm zzz")),
                    style = MaterialTheme.typography.bodyMedium
                )
                Spacer(Modifier.height(12.dp))

                Text("Выберите стиль:", style = MaterialTheme.typography.labelMedium)
                Spacer(Modifier.height(8.dp))

                TimestampGenerator.styles.forEach { (s, _) ->
                    val ts = TimestampGenerator.generate(zdt.toEpochSecond(), s)
                    OutlinedButton(
                        onClick = {
                            clipboard.setText(AnnotatedString(ts))
                            Toast.makeText(context, "Скопировано: $ts", Toast.LENGTH_SHORT).show()
                            onDone()
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 2.dp)
                    ) {
                        Text(
                            "$s — $ts",
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }
    }
}