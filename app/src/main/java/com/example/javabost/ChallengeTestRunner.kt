package com.example.javabost

data class TestCaseResult(
    val testCase: ChallengeTestCase,
    val passed: Boolean,
    val actualOutput: String
)

data class ChallengeEvaluationReport(
    val allPassed: Boolean,
    val results: List<TestCaseResult>,
    val runtimeError: String? = null
)

object ChallengeTestRunner {

    suspend fun evaluate(
        challenge: DailyChallenge,
        sourceCode: String,
        language: String = "java"
    ): ChallengeEvaluationReport {
        val rawOutput = executeCodeRemotely(sourceCode, language).trim()

        val isError = rawOutput.startsWith("Error de compilación o ejecución:") ||
                rawOutput.startsWith("Error del servidor HTTP:") ||
                rawOutput.startsWith("Error de conexión:")

        if (isError) {
            return ChallengeEvaluationReport(
                allPassed = false,
                results = challenge.testCases.map { tc ->
                    TestCaseResult(
                        testCase = tc,
                        passed = false,
                        actualOutput = rawOutput
                    )
                },
                runtimeError = rawOutput
            )
        }

        val normalizedActual = rawOutput.lines().joinToString("\n").trim()
        val caseResults = challenge.testCases.map { tc ->
            val expected = tc.expectedOutput.trim()
            val passed = normalizedActual == expected || normalizedActual.endsWith("\n$expected")
            TestCaseResult(
                testCase = tc,
                passed = passed,
                actualOutput = normalizedActual
            )
        }

        return ChallengeEvaluationReport(
            allPassed = caseResults.isNotEmpty() && caseResults.all { it.passed },
            results = caseResults
        )
    }
}