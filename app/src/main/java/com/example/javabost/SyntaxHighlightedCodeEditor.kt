package com.example.javabost

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.util.regex.Matcher
import java.util.regex.Pattern

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CodeEditorWithExecutionScreen(
    initialCode: String,
    isDarkMode: Boolean,
    language: String = "java",
    onBack: () -> Unit,
    onCodeChange: (TextFieldValue) -> Unit,
    onExecutionSuccess: (() -> Unit)? = null
) {
    var textState by remember { mutableStateOf(TextFieldValue(initialCode)) }
    var outputResult by remember { mutableStateOf("") }
    var isRunning by remember { mutableStateOf(false) }

    val scope = rememberCoroutineScope()
    val scrollState = rememberScrollState()

    val suggestions = listOf("public ", "class ", "static ", "void ", "main", "String[]", "System.out.println", "{ }", "( )", ";")

    val editorBg = if (isDarkMode) Color(0xFF0F172A) else Color(0xFFF8FAFC)
    val topBarBg = if (isDarkMode) Color(0xFF1E293B) else Color(0xFFE2E8F0)
    val barBg = if (isDarkMode) Color(0xFF1E293B) else Color(0xFFE2E8F0)
    val chipColor = if (isDarkMode) Color(0xFF334155) else Color(0xFFFFFFFF)
    val consoleBg = if (isDarkMode) Color(0xFF020617) else Color(0xFF1E293B)
    val textColor = if (isDarkMode) Color.White else Color(0xFF0F172A)
    val lineNumColor = if (isDarkMode) Color(0xFF475569) else Color(0xFF94A3B8)

    val keywordColor = Color(0xFFC678DD)
    val stringColor = Color(0xFF98C379)
    val numberColor = Color(0xFFD19A66)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(editorBg)
            .imePadding()
    ) {
        TopAppBar(
            title = {
                Text(
                    text = "Editor ($language)",
                    color = textColor,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            },
            navigationIcon = {
                IconButton(onClick = onBack) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Regresar", tint = textColor)
                }
            },
            actions = {
                Button(
                    onClick = {
                        scope.launch {
                            isRunning = true
                            outputResult = "Compilando y ejecutando..."
                            val result = executeCodeRemotely(textState.text, language)
                            outputResult = result
                            val hasError = result.startsWith("Error de compilación o ejecución:") ||
                                    result.startsWith("Error del servidor HTTP:") ||
                                    result.startsWith("Error de conexión:")
                            if (!hasError) {
                                onExecutionSuccess?.invoke()
                            }
                            isRunning = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF22C55E)),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                    modifier = Modifier
                        .height(36.dp)
                        .padding(end = 8.dp),
                    enabled = !isRunning
                ) {
                    if (isRunning) {
                        CircularProgressIndicator(modifier = Modifier.size(16.dp), color = Color.White, strokeWidth = 2.dp)
                    } else {
                        Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(text = "Ejecutar", fontSize = 12.sp)

                    }
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = topBarBg)
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(8.dp)
                    .verticalScroll(scrollState)
            ) {
                val lineCount = textState.text.count { it == '\n' } + 1
                Column(
                    modifier = Modifier.padding(end = 12.dp),
                    horizontalAlignment = Alignment.End
                ) {
                    for (i in 1..lineCount) {
                        Text(
                            text = i.toString(),
                            color = lineNumColor,
                            fontSize = 14.sp,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }

                BasicTextField(
                    value = textState,
                    onValueChange = { newValue ->
                        textState = newValue
                        onCodeChange(newValue)
                    },
                    textStyle = LocalTextStyle.current.copy(
                        color = textColor,
                        fontSize = 14.sp,
                        fontFamily = FontFamily.Monospace
                    ),
                    modifier = Modifier.fillMaxWidth(),
                    visualTransformation = { text ->
                        val annotatedText = highlightSyntax(
                            text = text.text,
                            defaultColor = textColor,
                            keywordColor = keywordColor,
                            stringColor = stringColor,
                            numberColor = numberColor
                        )
                        TransformedText(annotatedText, OffsetMapping.Identity)
                    }
                )
            }
        }

        Surface(color = barBg, modifier = Modifier.fillMaxWidth()) {
            LazyRow(
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(suggestions) { suggestion ->
                    Button(
                        onClick = {
                            textState = insertTextAtCursor(textState, suggestion)
                            onCodeChange(textState)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = chipColor),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                        modifier = Modifier.height(32.dp)
                    ) {
                        Text(text = suggestion, color = textColor, fontFamily = FontFamily.Monospace, fontSize = 12.sp)
                    }
                }
            }
        }

        if (outputResult.isNotEmpty()) {
            Surface(
                color = consoleBg,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(8.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    Text(text = "Consola de Salida:", color = Color(0xFF94A3B8), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(text = outputResult, color = Color(0xFF38BDF8), fontSize = 12.sp, fontFamily = FontFamily.Monospace)
                }
            }
        }
    }
}

fun highlightSyntax(
    text: String,
    defaultColor: Color,
    keywordColor: Color,
    stringColor: Color,
    numberColor: Color
): AnnotatedString {
    val keywords = listOf("class", "fun", "val", "var", "public", "private", "static", "void", "return", "if", "else", "for", "while", "import", "package")
    val keywordPattern = keywords.joinToString("|") { "\\b$it\\b" }

    val patternString = "($keywordPattern)|(\".*?\")|(\\b\\d+\\b)"
    val pattern: Pattern = Pattern.compile(patternString)
    val matcher: Matcher = pattern.matcher(text)

    return buildAnnotatedString {
        append(text)
        addStyle(SpanStyle(color = defaultColor), 0, text.length)

        while (matcher.find()) {
            val start = matcher.start()
            val end = matcher.end()

            when {
                matcher.group(1) != null -> addStyle(SpanStyle(color = keywordColor), start, end)
                matcher.group(2) != null -> addStyle(SpanStyle(color = stringColor), start, end)
                matcher.group(3) != null -> addStyle(SpanStyle(color = numberColor), start, end)
            }
        }
    }
}

fun insertTextAtCursor(currentValue: TextFieldValue, textToInsert: String): TextFieldValue {
    val selection = currentValue.selection
    val text = currentValue.text
    val newText = text.substring(0, selection.start) + textToInsert + text.substring(selection.end)
    return TextFieldValue(text = newText, selection = TextRange(selection.start + textToInsert.length))
}
suspend fun executeCodeRemotely(sourceCode: String, language: String): String = withContext(Dispatchers.IO) {
    try {
        val url = URL("https://api.onlinecompiler.io/api/run-code-sync/")
        val connection = url.openConnection() as HttpURLConnection
        connection.requestMethod = "POST"
        connection.setRequestProperty("Content-Type", "application/json")
        connection.setRequestProperty("Authorization", "734a7f38767ca61be6f436e597c5c895") // Reemplaza con tu clave de OnlineCompiler.io
        connection.doOutput = true

        // Mapeo correcto de IDs para OnlineCompiler.io
        val compilerId = when {
            language.equals("java", ignoreCase = true) -> "openjdk-25"
            language.equals("kotlin", ignoreCase = true) -> "kotlin-2.4"
            else -> language
        }

        val jsonInputString = JSONObject().apply {
            put("compiler", compilerId)
            put("code", sourceCode)
        }.toString()

        connection.outputStream.use { os ->
            val input = jsonInputString.toByteArray(Charsets.UTF_8)
            os.write(input, 0, input.size)
        }

        if (connection.responseCode == HttpURLConnection.HTTP_OK) {
            val response = connection.inputStream.bufferedReader().use { it.readText() }
            val jsonResponse = JSONObject(response)

            val output = jsonResponse.optString("output", "")
            val error = jsonResponse.optString("error", "")

            if (error.isNotEmpty()) {
                "Error de compilación o ejecución:\n$error"
            } else {
                output.ifEmpty { "El código se ejecutó correctamente sin texto en consola." }
            }
        } else {
            "Error del servidor HTTP: ${connection.responseCode}"
        }
    } catch (e: Exception) {
        "Error de conexión: ${e.localizedMessage}"
    }


}

