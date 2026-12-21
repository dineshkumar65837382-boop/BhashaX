package com.bhashax.translator

import android.os.Bundle
import android.content.ClipboardManager
import android.content.ClipData
import android.content.Context
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.google.mlkit.common.model.DownloadConditions
import com.google.mlkit.nl.translate.*

data class Lang(val label: String, val code: String)
val languages = listOf(
    Lang("English", TranslateLanguage.ENGLISH),
    Lang("Hindi", TranslateLanguage.HINDI),
    Lang("Bengali", TranslateLanguage.BENGALI),
    Lang("Tamil", TranslateLanguage.TAMIL),
    Lang("Telugu", TranslateLanguage.TELUGU),
    Lang("Marathi", TranslateLanguage.MARATHI),
    Lang("Gujarati", TranslateLanguage.GUJARATI),
    Lang("Punjabi", TranslateLanguage.PUNJABI),
    Lang("Kannada", TranslateLanguage.KANNADA),
    Lang("Malayalam", TranslateLanguage.MALAYALAM),
    Lang("Urdu", TranslateLanguage.URDU),
    Lang("Arabic", TranslateLanguage.ARABIC),
    Lang("French", TranslateLanguage.FRENCH),
    Lang("German", TranslateLanguage.GERMAN),
    Lang("Spanish", TranslateLanguage.SPANISH),
    Lang("Japanese", TranslateLanguage.JAPANESE),
    Lang("Chinese", TranslateLanguage.CHINESE)
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { BhashaXScreen() }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BhashaXScreen() {
    val context = LocalContext.current
    var source by remember { mutableStateOf(languages[1]) }
    var target by remember { mutableStateOf(languages[0]) }
    var input by remember { mutableStateOf("") }
    var output by remember { mutableStateOf("") }
    var status by remember { mutableStateOf("पहली बार इस्तेमाल करने पर भाषा मॉडल डाउनलोड होगा।") }
    var busy by remember { mutableStateOf(false) }
    var sourceExpanded by remember { mutableStateOf(false) }
    var targetExpanded by remember { mutableStateOf(false) }

    val translator = remember(source.code, target.code) {
        Translation.getClient(
            TranslatorOptions.Builder()
                .setSourceLanguage(source.code)
                .setTargetLanguage(target.code)
                .build()
        )
    }
    DisposableEffect(translator) { onDispose { translator.close() } }

    MaterialTheme(colorScheme = lightColorScheme(
        primary = androidx.compose.ui.graphics.Color(0xFF3157D5),
        secondary = androidx.compose.ui.graphics.Color(0xFF16A085),
        background = androidx.compose.ui.graphics.Color(0xFFF5F7FC)
    )) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        Column {
                            Text("BhashaX", fontWeight = FontWeight.Bold)
                            Text("Offline Translator", style = MaterialTheme.typography.labelSmall)
                        }
                    }
                )
            },
            containerColor = MaterialTheme.colorScheme.background
        ) { padding ->
            Column(
                Modifier.fillMaxSize().padding(padding).padding(16.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Card(shape = RoundedCornerShape(22.dp)) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("Translate between languages", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Box(Modifier.weight(1f)) {
                                OutlinedButton(onClick = { sourceExpanded = true }, modifier = Modifier.fillMaxWidth()) { Text(source.label) }
                                DropdownMenu(expanded = sourceExpanded, onDismissRequest = { sourceExpanded = false }) {
                                    languages.forEach { lang -> DropdownMenuItem(text = { Text(lang.label) }, onClick = { source = lang; sourceExpanded = false; output = "" }) }
                                }
                            }
                            Text("→", modifier = Modifier.padding(top = 12.dp), fontWeight = FontWeight.Bold)
                            Box(Modifier.weight(1f)) {
                                OutlinedButton(onClick = { targetExpanded = true }, modifier = Modifier.fillMaxWidth()) { Text(target.label) }
                                DropdownMenu(expanded = targetExpanded, onDismissRequest = { targetExpanded = false }) {
                                    languages.forEach { lang -> DropdownMenuItem(text = { Text(lang.label) }, onClick = { target = lang; targetExpanded = false; output = "" }) }
                                }
                            }
                        }
                        OutlinedTextField(
                            value = input, onValueChange = { input = it },
                            modifier = Modifier.fillMaxWidth().heightIn(min = 140.dp),
                            label = { Text("Type text here") },
                            placeholder = { Text("अपना टेक्स्ट लिखें…") }
                        )
                        Button(
                            onClick = {
                                if (input.isBlank() || source.code == target.code) {
                                    status = if (input.isBlank()) "पहले कुछ टेक्स्ट लिखें।" else "दो अलग-अलग भाषाएँ चुनें।"
                                } else {
                                    busy = true
                                    status = "Language model जाँचा जा रहा है…"
                                    val conditions = DownloadConditions.Builder().build()
                                    translator.downloadModelIfNeeded(conditions)
                                        .addOnSuccessListener {
                                            status = "अनुवाद हो रहा है…"
                                            translator.translate(input)
                                                .addOnSuccessListener { result ->
                                                    output = result
                                                    status = "अनुवाद पूरा हुआ। अब यह भाषा मॉडल offline इस्तेमाल हो सकता है।"
                                                    busy = false
                                                }
                                                .addOnFailureListener { e -> status = "अनुवाद नहीं हो सका: ${e.localizedMessage}"; busy = false }
                                        }
                                        .addOnFailureListener { e ->
                                            status = "पहली बार मॉडल डाउनलोड करने के लिए इंटरनेट चाहिए: ${e.localizedMessage}"
                                            busy = false
                                        }
                                }
                            },
                            enabled = !busy,
                            modifier = Modifier.fillMaxWidth().height(52.dp),
                            shape = RoundedCornerShape(14.dp)
                        ) { Text(if (busy) "Please wait…" else "Translate") }
                    }
                }
                Card(shape = RoundedCornerShape(22.dp)) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Translation", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text(if (output.isBlank()) "आपका अनुवाद यहाँ दिखाई देगा।" else output, style = MaterialTheme.typography.bodyLarge)
                        OutlinedButton(
                            onClick = {
                                if (output.isNotBlank()) {
                                    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                    clipboard.setPrimaryClip(ClipData.newPlainText("BhashaX translation", output))
                                    status = "Translation copied."
                                }
                            },
                            enabled = output.isNotBlank(),
                            modifier = Modifier.fillMaxWidth()
                        ) { Text("Copy translation") }
                    }
                }
                Text(status, style = MaterialTheme.typography.bodySmall)
                Text(
                    "Note: भाषा मॉडल पहली बार डाउनलोड करने के लिए इंटरनेट चाहिए। डाउनलोड होने के बाद समर्थित भाषा जोड़ी offline अनुवाद कर सकती है। अनुवाद की गुणवत्ता भाषा के अनुसार बदल सकती है।",
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}
