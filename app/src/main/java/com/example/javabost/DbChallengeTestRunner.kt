package com.example.javabost

data class DbTestCaseOutcome(
    val testCase: DbChallengeTestCase,
    val passed: Boolean,
    val actualOutput: String,
    val detail: String
)

data class DbChallengeEvaluationResult(
    val allPassed: Boolean,
    val outcomes: List<DbTestCaseOutcome>
)

object DbChallengeTestRunner {

    suspend fun runTests(
        userSourceCode: String,
        testCases: List<DbChallengeTestCase>,
        lang: String
    ): DbChallengeEvaluationResult {
        if (testCases.isEmpty()) {
            return DbChallengeEvaluationResult(allPassed = false, outcomes = emptyList())
        }

        val outcomes = testCases.map { tc ->
            val executableProgram = buildJavaTestHarness(userSourceCode, tc.invocationCode)
            val rawOutput = executeCodeRemotely(executableProgram, "java").trim()

            val isCompilationOrRuntimeError =
                rawOutput.startsWith("Error de compilación o ejecución:") ||
                        rawOutput.startsWith("Error del servidor HTTP:") ||
                        rawOutput.startsWith("Error de conexión:")

            when (tc.caseType.lowercase()) {
                "error_case" -> {
                    val expected = tc.expectedOutput.trim()
                    val matchedExpectedErrorOutput = !isCompilationOrRuntimeError &&
                            (rawOutput == expected || rawOutput.endsWith("\n$expected"))
                    DbTestCaseOutcome(
                        testCase = tc,
                        passed = matchedExpectedErrorOutput,
                        actualOutput = rawOutput,
                        detail = if (matchedExpectedErrorOutput) {
                            if (lang == "en") "Handled error case as expected" else "Caso de error manejado correctamente"
                        } else {
                            if (lang == "en") "Expected '$expected' for invalid/error input" else "Se esperaba '$expected' ante entrada inválida/error"
                        }
                    )
                }
                "null_case" -> {
                    val expected = tc.expectedOutput.trim()
                    val passed = !isCompilationOrRuntimeError &&
                            (rawOutput == expected || rawOutput.endsWith("\n$expected"))
                    DbTestCaseOutcome(
                        testCase = tc,
                        passed = passed,
                        actualOutput = rawOutput,
                        detail = if (passed) {
                            if (lang == "en") "Null input handled properly" else "Valor nulo gestionado correctamente"
                        } else {
                            if (lang == "en") "Expected '$expected' on null input" else "Se esperaba '$expected' al recibir null"
                        }
                    )
                }
                else -> { // "valid"
                    val expected = tc.expectedOutput.trim()
                    val passed = !isCompilationOrRuntimeError &&
                            (rawOutput == expected || rawOutput.endsWith("\n$expected"))
                    DbTestCaseOutcome(
                        testCase = tc,
                        passed = passed,
                        actualOutput = rawOutput,
                        detail = if (passed) {
                            if (lang == "en") "Valid test case passed" else "Caso válido superado"
                        } else {
                            if (lang == "en") "Expected '$expected' but got '$rawOutput'" else "Se esperaba '$expected' pero se obtuvo '$rawOutput'"
                        }
                    )
                }
            }
        }

        return DbChallengeEvaluationResult(
            allPassed = outcomes.all { it.passed },
            outcomes = outcomes
        )
    }

    private fun buildJavaTestHarness(userCode: String, invocationSnippet: String): String {
        val withoutMainMethod = userCode.replace(
            Regex("""public\s+static\s+void\s+main\s*\(\s*String\s*\[\s*\]\s+\w+\s*\)\s*\{[\s\S]*?\n\s*\}"""),
            ""
        )
        val sanitizedUserCode = withoutMainMethod.replace(
            Regex("""\bpublic\s+class\s+Main\b"""),
            "class UserMain"
        )

        return """
        $sanitizedUserCode

        public class Main {
            public static void main(String[] args) {
                try {
                    $invocationSnippet
                } catch (Exception e) {
                    System.out.println("EXCEPTION: " + e.getClass().getSimpleName());
                }
            }
        }
    """.trimIndent()
    }
}