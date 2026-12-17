package com.snupkindeker.timecord

import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.ClipEntry
import androidx.compose.ui.platform.LocalClipboard
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.snupkindeker.timecord.ui.theme.TimecordTheme
import kotlinx.coroutines.launch
import java.time.format.DateTimeFormatter
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.platform.LocalConfiguration

class ProcessTextActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        var rawText = intent.getCharSequenceExtra(Intent.EXTRA_PROCESS_TEXT)?.toString()
            ?: intent.getCharSequenceExtra(Intent.EXTRA_PROCESS_TEXT_READONLY)?.toString()
            ?: intent.getStringExtra(Intent.EXTRA_TEXT)

        if (rawText.isNullOrBlank() && intent.getBooleanExtra("EXTRA_READ_CLIPBOARD", false)) {
            val cm = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            rawText = cm.primaryClip?.getItemAt(0)?.coerceToText(this)?.toString()
        }

        val textToParse = rawText.orEmpty()

        setContent {
            TimecordTheme {
                Dialog(onDismissRequest = { finish() }) {
                    Surface(
                        shape = MaterialTheme.shapes.large,
                        tonalElevation = 6.dp
                    ) {
                        ProcessTextContent(textToParse) { finish() }
                    }
                }
            }
        }
    }
}

@Composable
private fun ProcessTextContent(rawText: String, onDone: () -> Unit) {
    val context = LocalContext.current
    val clipboard = LocalClipboard.current
    val scope = rememberCoroutineScope()

    val result = remember(rawText) { TimestampParser.parse(rawText) }

    Column(Modifier.padding(20.dp)) {
        Text(stringResource(R.string.process_text_title), style = MaterialTheme.typography.titleLarge)
        Spacer(Modifier.height(12.dp))

        when {
            !result.success -> {
                val errorText = when (result.error) {
                    ParseError.EMPTY -> stringResource(R.string.parser_error_empty)
                    ParseError.UNRECOGNIZED -> stringResource(
                        R.string.parser_error_unrecognized,
                        result.errorArg.orEmpty()
                    )
                    null -> ""
                }
                Text(
                    stringResource(R.string.process_text_error, errorText),
                    color = MaterialTheme.colorScheme.error
                )
                Spacer(Modifier.height(16.dp))
                TextButton(onClick = onDone) { Text(stringResource(R.string.process_text_close)) }
            }
            else -> {
                val zdt = result.zonedDateTime!!
                val locale = LocalConfiguration.current.locales[0]
                Text(
                    zdt.format(DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm zzz", locale)),
                    style = MaterialTheme.typography.bodyMedium
                )
                Spacer(Modifier.height(12.dp))
                Text(stringResource(R.string.process_text_choose_style), style = MaterialTheme.typography.labelMedium)
                Spacer(Modifier.height(8.dp))

                TimestampGenerator.styles.forEach { s ->
                    val ts = TimestampGenerator.generate(zdt.toEpochSecond(), s)
                    OutlinedButton(
                        onClick = {
                            scope.launch {
                                val clipData = android.content.ClipData.newPlainText("timestamp", ts)
                                clipboard.setClipEntry(ClipEntry(clipData))
                            }
                            Toast.makeText(
                                context,
                                context.getString(R.string.toast_copied, ts),
                                Toast.LENGTH_SHORT
                            ).show()
                            onDone()
                        },
                        modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp)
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