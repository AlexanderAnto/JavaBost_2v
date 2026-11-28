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
import androidx.compose.material.icons.filled.FileOpen
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FreeCodeEditorScreen(
    isDarkMode: Boolean,
    loadedFileName: String?,
    externalLoadedCode: String?,
    onExternalCodeConsumed: () -> Unit,
    onSaveJavaFile: (currentCode: String, suggestedFileName: String) -> Unit,
    onOpenJavaFile: () -> Unit,
    onBack: () -> Unit,
    viewModel: CodeEditorViewModel = viewModel()
) {
    val savedCodeState by viewModel.codeState.collectAsState()
    var textState by remember { mutableStateOf(savedCodeState) }
    var currentFileName by remember(loadedFileName) {
        mutableStateOf(loadedFileName ?: extractJavaFileName(savedCodeState.text))
    }

    var outputResult by remember { mutableStateOf("") }
    var isRunning by remember { mutableStateOf(false) }

    val scope = rememberCoroutineScope()
    val scrollState = rememberScrollState()

    // Cuando el usuario carga un archivo .java desde el almacenamiento del dispositivo
    LaunchedEffect(externalLoadedCode) {
        if (externalLoadedCode != null) {
            val newValue = TextFieldValue(
                text = externalLoadedCode,
                selection = TextRange(externalLoadedCode.length)
            )
            textState = newValue
            viewModel.updateCode(newValue)
            currentFileName = loadedFileName ?: extractJavaFileName(externalLoadedCode)
            outputResult = ""
            onExternalCodeConsumed()
        }
    }

    val suggestions = listOf(
        "public ", "class ", "static ", "void ", "main",
        "String[]", "System.out.println", "{ }", "( )", ";"
    )

    val editorBg = if (isDarkMode) Color(0xFF0F172A) else Color(0xFFF8FAFC)
    val topBarBg = if (isDarkMode) Color(0xFF1E293B) else Color(0xFFE2E8F0)
    val barBg = if (isDarkMode) Color(0xFF1E293B) else Color(0xFFE2E8F0)
    val chipColor = if (isDarkMode) Color(0xFF334155) else Color(0xFFFFFFFF)
    val consoleBg = if (isDarkMode) Color(0xFF020617) else Color(0xFF1E293B)
    val textColor = if (isDarkMode) Color.White else Color(0xFF0F172A)
    val subTextColor = if (isDarkMode) Color(0xFF94A3B8) else Color(0xFF475569)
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
                Column {
                    Text(
                        text = "Editor Java",
                        color = textColor,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = currentFileName,
                        color = subTextColor,
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            },
            navigationIcon = {
                IconButton(onClick = onBack) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Regresar", tint = textColor)
                }
            },
            actions = {
                // Botón Cargar archivo .java
                IconButton(onClick = onOpenJavaFile) {
                    Icon(
                        imageVector = Icons.Default.FileOpen,
                        contentDescription = "Abrir archivo .java",
                        tint = textColor
                    )
                }
                // Botón Guardar archivo .java
                IconButton(
                    onClick = {
                        val suggested = extractJavaFileName(textState.text)
                        currentFileName = suggested
                        onSaveJavaFile(textState.text, suggested)
                    }
                ) {
                    Icon(
                        imageVector = Icons.Default.Save,
                        contentDescription = "Guardar archivo .java",
                        tint = Color(0xFF38BDF8)
                    )
                }
                // Botón Ejecutar en OnlineCompiler.io
                Button(
                    onClick = {
                        scope.launch {
                            isRunning = true
                            outputResult = "Compilando y ejecutando..."
                            outputResult = executeCodeRemotely(textState.text, "java")
                            isRunning = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF22C55E)),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                    modifier = Modifier
                        .height(34.dp)
                        .padding(end = 8.dp),
                    enabled = !isRunning
                ) {
                    if (isRunning) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            color = Color.White,
                            strokeWidth = 2.dp
                        )
                    } else {
                        Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(text = "Ejecutar", fontSize = 12.sp)
                    }
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = topBarBg)
        )

        // Área del editor con números de línea y resaltado de sintaxis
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
                        viewModel.updateCode(newValue)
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

        // Barra rápida de tokens Java
        Surface(color = barBg, modifier = Modifier.fillMaxWidth()) {
            LazyRow(
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(suggestions) { suggestion ->
                    Button(
                        onClick = {
                            textState = insertTextAtCursor(textState, suggestion)
                            viewModel.updateCode(textState)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = chipColor),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                        modifier = Modifier.height(32.dp)
                    ) {
                        Text(
                            text = suggestion,
                            color = textColor,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }

        // Consola de salida
        if (outputResult.isNotEmpty()) {
            Surface(
                color = consoleBg,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(150.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(8.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    Text(
                        text = "Consola de Salida:",
                        color = Color(0xFF94A3B8),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = outputResult,
                        color = Color(0xFF38BDF8),
                        fontSize = 12.sp,
                        fontFamily = FontFamily.Monospace
                    )
                }
            }
        }
    }
}

private fun extractJavaFileName(sourceCode: String): String {
    val match = Regex("""public\s+class\s+([A-Za-z_][A-Za-z0-9_]*)""").find(sourceCode)
    val className = match?.groupValues?.getOrNull(1) ?: "Main"
    return "$className.java"
}