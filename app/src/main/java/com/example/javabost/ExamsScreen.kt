package com.example.javabost

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.jan.supabase.postgrest.from
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

const val PASSING_SCORE_THRESHOLD = 70.0

@Serializable
data class DbExamQuestion(
    val prompt: String = "",
    val options: List<String> = emptyList(),
    @SerialName("correct_index") val correctIndex: Int = 0
)

@Serializable
data class DbExamRecord(
    val id: String = "",
    @SerialName("module_id") val moduleId: String? = null,
    val title: String = "",
    val meta: String = "",
    @SerialName("exam_type") val examType: String = "theoretical", // "theoretical" | "practical"
    val status: String = "No iniciado",
    @SerialName("btn_text") val btnText: String = "",
    @SerialName("is_locked") val isLocked: Boolean = false,
    val instructions: String = "",
    @SerialName("starter_code") val starterCode: String = """
        public class Main {
            public static void main(String[] args) {
                // TODO: Resuelve el reto de programación en Java
            }
        }
    """.trimIndent(),
    @SerialName("expected_output") val expectedOutput: String = "",
    val questions: List<DbExamQuestion> = emptyList(),
    @SerialName("sort_order") val sortOrder: Int = 0
)

@Composable
fun ExamsScreen(
    isDarkMode: Boolean,
    localizationManager: LocalizationManager,
    onStartPracticalExam: (
        examId: String,
        starterCode: String,
        title: String,
        instructions: String,
        expectedOutput: String
    ) -> Unit = { _, _, _, _, _ -> },
    focusModuleId: String? = null
) {
    val bgColor = if (isDarkMode) Color(0xFF070B14) else Color(0xFFF8FAFC)
    val cardBg = if (isDarkMode) Color(0xFF10162B) else Color(0xFFFFFFFF)
    val textColor = if (isDarkMode) Color.White else Color(0xFF0F172A)
    val secondaryTextColor = if (isDarkMode) Color(0xFF94A3B8) else Color(0xFF64748B)
    val borderColor = if (isDarkMode) Color(0xFF1E293B) else Color(0xFFE2E8F0)

    var filter by remember { mutableStateOf("") }
    var exams by remember { mutableStateOf<List<DbExamRecord>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var reloadTrigger by remember { mutableIntStateOf(0) }
    var activeTheoreticalExam by remember { mutableStateOf<DbExamRecord?>(null) }

    LaunchedEffect(reloadTrigger) {
        isLoading = true
        val loadedExams = loadExamsFromDatabase(localizationManager)
        val resultsMap = ExamResultsRepository.getUserExamResults()

        exams = loadedExams.map { exam ->
            val savedResult = resultsMap[exam.id]
            val isApproved = savedResult != null &&
                    (savedResult.score >= PASSING_SCORE_THRESHOLD || savedResult.passed)

            if (isApproved) {
                val formattedScore = "%.0f".format(savedResult.score)
                exam.copy(
                    status = "Calificación: $formattedScore%",
                    btnText = "Bloqueado",
                    isLocked = true
                )
            } else if (savedResult != null) {
                val formattedScore = "%.0f".format(savedResult.score)
                exam.copy(
                    status = "Última calificación: $formattedScore% (Mín. 70%)",
                    btnText = localizationManager.getString("start_exam"),
                    isLocked = false
                )
            } else {
                exam
            }
        }
        isLoading = false
    }

    val filteredExams = remember(exams, filter) {
        if (filter.isBlank()) exams
        else exams.filter {
            it.title.contains(filter, ignoreCase = true) ||
                    it.meta.contains(filter, ignoreCase = true) ||
                    it.examType.contains(filter, ignoreCase = true)
        }
    }

    if (activeTheoreticalExam != null) {
        TheoreticalExamDialogView(
            exam = activeTheoreticalExam!!,
            bgColor = bgColor,
            cardBg = cardBg,
            borderColor = borderColor,
            textColor = textColor,
            secondaryTextColor = secondaryTextColor,
            onResultSaved = { reloadTrigger++ },
            onDismiss = {
                activeTheoreticalExam = null
                reloadTrigger++
            }
        )
        return
    }

    val examsWithFocus = remember(exams, focusModuleId) {
        if (focusModuleId.isNullOrBlank()) {
            exams
        } else {
            val matching = exams.filter { it.moduleId == focusModuleId }
            val others = exams.filter { it.moduleId != focusModuleId }
            if (matching.isNotEmpty()) {
                matching + others
            } else {
                val fallback = DbExamRecord(
                    id = "exam_module_$focusModuleId",
                    moduleId = focusModuleId,
                    title = "Examen del Módulo",
                    meta = "10 min • 1 pregunta • Opción múltiple",
                    examType = "theoretical",
                    status = "No iniciado",
                    btnText = localizationManager.getString("start_exam"),
                    questions = listOf(
                        DbExamQuestion(
                            prompt = "¿Qué palabra clave define una constante en Java?",
                            options = listOf("final", "static", "const"),
                            correctIndex = 0
                        )
                    )
                )
                listOf(fallback) + exams
            }
        }
    }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(bgColor)
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Text(
            text = localizationManager.getString("exams_certifications_title"),
            color = textColor,
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = localizationManager.getString("exams_certifications_subtitle"),
            color = secondaryTextColor,
            fontSize = 12.sp
        )

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = filter,
            onValueChange = { filter = it },
            placeholder = {
                Text(
                    text = localizationManager.getString("search_exams_hint"),
                    color = secondaryTextColor,
                    fontSize = 12.sp
                )
            },
            leadingIcon = {
                Icon(Icons.Default.Search, contentDescription = null, tint = secondaryTextColor)
            },
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = cardBg,
                unfocusedContainerColor = cardBg,
                focusedBorderColor = Color(0xFF6366F1),
                unfocusedBorderColor = borderColor,
                focusedTextColor = textColor,
                unfocusedTextColor = textColor
            ),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(16.dp))

        if (isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 32.dp),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = Color(0xFF6366F1))
            }
        } else {
            filteredExams.forEach { exam ->
                val isApprovedLocked = exam.isLocked && exam.status.startsWith("Calificación:", ignoreCase = true)
                val accentColor = when {
                    isApprovedLocked -> Color(0xFF10B981)
                    exam.isLocked || exam.status.equals("Bloqueado", ignoreCase = true) -> secondaryTextColor
                    exam.status.equals("En Progreso", ignoreCase = true) -> Color(0xFF3B82F6)
                    else -> Color(0xFF6366F1)
                }
                val buttonLabel = when {
                    isApprovedLocked -> "Calificación: ${exam.status.substringAfter("Calificación:").trim()}"
                    exam.btnText.isNotBlank() -> exam.btnText
                    exam.isLocked -> "Bloqueado"
                    exam.status.equals("En Progreso", ignoreCase = true) -> localizationManager.getString("continue_button")
                    else -> localizationManager.getString("start_exam")
                }

                ExamCard(
                    title = exam.title,
                    meta = exam.meta,
                    status = exam.status,
                    btnText = buttonLabel,
                    accentColor = accentColor,
                    isDarkMode = isDarkMode,
                    cardBg = cardBg,
                    borderColor = borderColor,
                    textColor = textColor,
                    enabled = !exam.isLocked,
                    showLockIcon = isApprovedLocked,
                    onClick = {
                        if (!exam.isLocked) {
                            if (exam.examType.equals("practical", ignoreCase = true)) {
                                val resolvedInstructions = exam.instructions.ifBlank {
                                    "Resuelve el reto práctico de programación en Java siguiendo las instrucciones y verifica la salida."
                                }
                                onStartPracticalExam(
                                    exam.id,
                                    exam.starterCode,
                                    exam.title,
                                    resolvedInstructions,
                                    exam.expectedOutput
                                )
                            } else {
                                activeTheoreticalExam = exam
                            }
                        }
                    }
                )
            }
        }
    }
}

@Composable
fun ExamCard(
    title: String,
    meta: String,
    status: String,
    btnText: String,
    accentColor: Color,
    isDarkMode: Boolean,
    cardBg: Color,
    borderColor: Color,
    textColor: Color,
    enabled: Boolean = true,
    showLockIcon: Boolean = false,
    onClick: () -> Unit = {}
) {
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = cardBg),
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
            .border(1.dp, borderColor, RoundedCornerShape(12.dp))
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(text = title, color = textColor, fontSize = 14.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = meta, color = Color(0xFF94A3B8), fontSize = 11.sp)
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = status, color = accentColor, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(10.dp))
            Button(
                onClick = onClick,
                enabled = enabled,
                colors = ButtonDefaults.buttonColors(
                    containerColor = accentColor,
                    disabledContainerColor = if (showLockIcon) accentColor.copy(alpha = 0.25f) else accentColor.copy(alpha = 0.4f),
                    disabledContentColor = if (showLockIcon) accentColor else Color.White
                ),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                if (showLockIcon) {
                    Icon(
                        imageVector = Icons.Default.Lock,
                        contentDescription = null,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                }
                Text(text = btnText, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
private fun TheoreticalExamDialogView(
    exam: DbExamRecord,
    bgColor: Color,
    cardBg: Color,
    borderColor: Color,
    textColor: Color,
    secondaryTextColor: Color,
    onResultSaved: () -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val selectedOptions = remember(exam.id) { mutableStateMapOf<Int, Int>() }
    var scoreResult by remember(exam.id) { mutableStateOf<Int?>(null) }
    var isSaving by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(bgColor)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(text = exam.title, color = textColor, fontSize = 20.sp, fontWeight = FontWeight.Bold)
        Text(text = exam.meta, color = secondaryTextColor, fontSize = 12.sp)

        if (scoreResult != null) {
            Card(
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = cardBg),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, Color(0xFF10B981), RoundedCornerShape(12.dp))
            ) {
                Text(
                    text = "Resultado: $scoreResult / ${exam.questions.size}",
                    color = Color(0xFF10B981),
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    modifier = Modifier.padding(14.dp)
                )
            }
        }

        exam.questions.forEachIndexed { qIndex, question ->
            val picked = selectedOptions[qIndex]
            Card(
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = cardBg),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, borderColor, RoundedCornerShape(12.dp))
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = question.prompt,
                        color = textColor,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    question.options.forEachIndexed { optIndex, optionText ->
                        val isPicked = picked == optIndex
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 3.dp)
                                .clickable(enabled = scoreResult == null && !isSaving) {
                                    selectedOptions[qIndex] = optIndex
                                }
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = isPicked,
                                onClick = null,
                                enabled = scoreResult == null && !isSaving
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(text = optionText, color = textColor, fontSize = 12.sp)
                        }
                    }
                }
            }
        }

        if (scoreResult == null && exam.questions.isNotEmpty()) {
            Button(
                enabled = !isSaving,
                onClick = {
                    val correctCount = exam.questions.indices.count { idx ->
                        selectedOptions[idx] == exam.questions[idx].correctIndex
                    }
                    val percentage = (correctCount.toDouble() / exam.questions.size.toDouble()) * 100.0

                    scope.launch {
                        isSaving = true
                        val saveRes = ExamResultsRepository.saveExamResult(
                            examId = exam.id,
                            moduleId = exam.moduleId,
                            score = percentage,
                            passingThreshold = PASSING_SCORE_THRESHOLD
                        )
                        isSaving = false
                        scoreResult = correctCount
                        saveRes.onSuccess {
                            onResultSaved()
                            val msg = if (percentage >= PASSING_SCORE_THRESHOLD) {
                                "¡Aprobado con ${"%.0f".format(percentage)}%! Examen bloqueado."
                            } else {
                                "Calificación: ${"%.0f".format(percentage)}% (Mínimo 70% para aprobar)"
                            }
                            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                        }.onFailure { err ->
                            Toast.makeText(
                                context,
                                "No se pudo guardar en BD: ${err.localizedMessage}",
                                Toast.LENGTH_LONG
                            ).show()
                        }
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6366F1)),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = if (isSaving) "Guardando..." else "Calificar examen",
                    color = Color.White,
                    fontSize = 13.sp
                )
            }
        }

        OutlinedButton(
            onClick = onDismiss,
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Volver a exámenes", color = textColor, fontSize = 13.sp)
        }
    }
}

private suspend fun loadExamsFromDatabase(
    localizationManager: LocalizationManager
): List<DbExamRecord> = withContext(Dispatchers.IO) {
    try {
        val remoteExams = SupabaseClient.client
            .from("exams")
            .select()
            .decodeList<DbExamRecord>()
            .sortedBy { it.sortOrder }

        if (remoteExams.isNotEmpty()) {
            remoteExams
        } else {
            defaultExams(localizationManager)
        }
    } catch (_: Exception) {
        defaultExams(localizationManager)
    }
}

private fun defaultExams(localizationManager: LocalizationManager): List<DbExamRecord> = listOf(
    DbExamRecord(
        id = "exam_1",
        title = localizationManager.getString("exam_1_title"),
        meta = localizationManager.getString("exam_1_meta"),
        examType = "theoretical",
        status = "No iniciado",
        btnText = localizationManager.getString("start_exam"),
        questions = listOf(
            DbExamQuestion(
                prompt = "¿Qué palabra clave evita que una variable cambie de valor?",
                options = listOf("final", "static", "public"),
                correctIndex = 0
            )
        )
    ),
    DbExamRecord(
        id = "exam_2",
        title = localizationManager.getString("exam_2_title"),
        meta = localizationManager.getString("exam_2_meta"),
        examType = "practical",
        status = "No iniciado",
        btnText = localizationManager.getString("start_exam"),
        instructions = "Completa el ciclo para sumar los números pares del 1 al 10 e imprime 30.",
        starterCode = """
            public class Main {
                public static void main(String[] args) {
                    int suma = 0;
                    // TODO: Suma los números pares del 1 al 10
                    System.out.println(suma);
                }
            }
        """.trimIndent(),
        expectedOutput = "30"
    ),
    DbExamRecord(
        id = "exam_3",
        title = localizationManager.getString("exam_3_title"),
        meta = localizationManager.getString("exam_3_meta"),
        examType = "theoretical",
        status = "No iniciado",
        btnText = localizationManager.getString("start_exam")
    ),
    DbExamRecord(
        id = "exam_4",
        title = localizationManager.getString("exam_4_title"),
        meta = localizationManager.getString("exam_4_meta"),
        examType = "practical",
        status = "No iniciado",
        btnText = localizationManager.getString("start_exam"),
        instructions = "Invierte la cadena \"JavaBoost\" e imprime tsooBavaJ.",
        starterCode = """
            public class Main {
                public static void main(String[] args) {
                    String texto = "JavaBoost";
                    String resultado = "";
                    // TODO: Invierte el texto carácter por carácter
                    System.out.println(resultado);
                }
            }
        """.trimIndent(),
        expectedOutput = "tsooBavaJ"
    ),
    DbExamRecord(
        id = "exam_5",
        title = localizationManager.getString("exam_5_title"),
        meta = localizationManager.getString("exam_5_meta"),
        examType = "theoretical",
        status = "Bloqueado",
        btnText = "Bloqueado",
        isLocked = true
    ),
    DbExamRecord(
        id = "exam_7",
        title = localizationManager.getString("exam_7_title"),
        meta = localizationManager.getString("exam_7_meta"),
        examType = "practical",
        status = "Bloqueado",
        btnText = "Bloqueado",
        isLocked = true
    )
)