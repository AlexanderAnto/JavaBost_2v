package com.example.javabost

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch

@Composable
fun ActivityExecutionScreen(
    isDarkMode: Boolean,
    activityId: String,
    activityType: String, // "practice", "exam", "streak"
    moduleId: String? = null,
    activityTitle: String = when (activityType) {
        "exam" -> "Examen Práctico de Java"
        "streak" -> "Reto Diario de Java"
        else -> "Práctica de Java"
    },
    activityInstructions: String = when (activityType) {
        "exam" -> "Resuelve el reto de programación en Java siguiendo las indicaciones y verifica la salida."
        "streak" -> "Completa el reto diario en Java y comprueba el resultado."
        else -> "Realiza un programa en el que se genere una clase Animal y una clase de tipo Perro que herede de Animal, y prueba su funcionamiento en main."
    },
    expectedOutput: String = "",
    starterCode: String = """
        public class Main {
            public static void main(String[] args) {
                // TODO: Escribe aquí tu solución en Java
            }
        }
    """.trimIndent(),
    onExitActivity: () -> Unit,
    onActivityPassed: (activityId: String, submittedCode: String) -> Unit = { _, _ -> onExitActivity() }
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val badgeLabel = when (activityType) {
        "exam" -> "EXAMEN"
        "streak" -> "RETO DE RACHA"
        else -> "PRÁCTICA"
    }
    val badgeColor = when (activityType) {
        "exam" -> Color(0xFFEF4444)
        "streak" -> Color(0xFFF59E0B)
        else -> Color(0xFF6366F1)
    }

    val bannerBg = if (isDarkMode) Color(0xFF0F172A) else Color(0xFFF1F5F9)
    val boxBg = if (isDarkMode) Color(0xFF162036) else Color(0xFFFFFFFF)
    val borderColor = if (isDarkMode) Color(0xFF263554) else Color(0xFFCBD5E1)
    val titleColor = if (isDarkMode) Color.White else Color(0xFF0F172A)
    val bodyColor = if (isDarkMode) Color(0xFFCBD5E1) else Color(0xFF334155)

    var instructionsExpanded by remember { mutableStateOf(true) }
    var currentCode by remember(starterCode) { mutableStateOf(TextFieldValue(starterCode)) }
    var executionPassed by remember { mutableStateOf(false) }
    var lastCompilerOutput by remember { mutableStateOf<String?>(null) }
    var calculatedScore by remember { mutableStateOf(0.0) }
    var isSaving by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxSize()) {
        Surface(
            color = bannerBg,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Surface(
                            color = badgeColor.copy(alpha = 0.2f),
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text(
                                text = badgeLabel,
                                color = badgeColor,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = activityTitle,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = titleColor,
                            maxLines = 1
                        )
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (executionPassed) {
                            Button(
                                enabled = !isSaving,
                                onClick = {
                                    if (activityType == "exam") {
                                        scope.launch {
                                            isSaving = true
                                            val result = ExamResultsRepository.saveExamResult(
                                                examId = activityId,
                                                moduleId = moduleId,
                                                score = calculatedScore,
                                                passingThreshold = PASSING_SCORE_THRESHOLD,
                                                submittedCode = currentCode.text,
                                                compilerOutput = lastCompilerOutput
                                            )
                                            isSaving = false
                                            result.onSuccess {
                                                val formattedScore = String.format(java.util.Locale.getDefault(), "%.0f", it.score)
                                                val msg = if (it.passed) {
                                                    "¡Examen aprobado ($formattedScore%)! Intento #${it.attemptNumber}"
                                                } else {
                                                    "Calificación: $formattedScore% (Mín. 70%). Intento #${it.attemptNumber}"
                                                }

                                                Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
                                                onActivityPassed(activityId, currentCode.text)
                                            }.onFailure { err ->
                                                Toast.makeText(
                                                    context,
                                                    "Error al guardar examen: ${err.localizedMessage}",
                                                    Toast.LENGTH_LONG
                                                ).show()
                                            }
                                        }
                                    } else {
                                        onActivityPassed(activityId, currentCode.text)
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981)),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                                modifier = Modifier.height(30.dp)
                            ) {
                                Text(
                                    text = if (isSaving) "Guardando..." else "Enviar",
                                    fontSize = 12.sp,
                                    color = Color.White,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                            Spacer(modifier = Modifier.width(4.dp))
                        }

                        IconButton(
                            onClick = { instructionsExpanded = !instructionsExpanded },
                            modifier = Modifier.size(30.dp)
                        ) {
                            Icon(
                                imageVector = if (instructionsExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                contentDescription = if (instructionsExpanded) "Ocultar indicaciones" else "Mostrar indicaciones",
                                tint = bodyColor
                            )
                        }
                    }
                }

                if (instructionsExpanded) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(boxBg, RoundedCornerShape(10.dp))
                            .border(1.dp, borderColor, RoundedCornerShape(10.dp))
                            .padding(10.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Lightbulb,
                                contentDescription = null,
                                tint = Color(0xFFFBBF24),
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Indicaciones",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = titleColor
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = activityInstructions,
                            fontSize = 12.sp,
                            lineHeight = 17.sp,
                            color = bodyColor
                        )
                        if (expectedOutput.isNotBlank()) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Salida esperada: $expectedOutput",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color(0xFF38BDF8)
                            )
                        }
                    }
                }
            }
        }

        Box(modifier = Modifier.weight(1f)) {
            CodeEditorWithExecutionScreen(
                initialCode = starterCode,
                isDarkMode = isDarkMode,
                language = "java",
                onBack = onExitActivity,
                onCodeChange = { updated: TextFieldValue -> currentCode = updated },
                onExecutionSuccess = {
                    val codeModified = currentCode.text.trim() != starterCode.trim()
                    val normalizedActual = (lastCompilerOutput ?: "").trim().replace("\r\n", "\n")
                    val normalizedExpected = expectedOutput.trim().replace("\r\n", "\n")

                    calculatedScore = when {
                        normalizedExpected.isNotEmpty() && normalizedActual == normalizedExpected -> 100.0
                        normalizedExpected.isNotEmpty() -> 40.0
                        codeModified -> 100.0
                        else -> 0.0
                    }

                    executionPassed = calculatedScore > 0.0
                    if (!executionPassed) {
                        Toast.makeText(
                            context,
                            "Escribe tu código según las indicaciones antes de enviar.",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
            )
        }
    }
}