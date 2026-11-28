package com.example.javabost

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Spa
import androidx.compose.ui.graphics.vector.ImageVector

enum class ChallengeDifficulty(
    val key: String,
    val badgeEs: String,
    val badgeEn: String,
    val icon: ImageVector,
    val pointsReward: Int
) {
    BASIC("basic", "Básico", "Basic", Icons.Default.Spa, 30),
    NORMAL("normal", "Normal", "Normal", Icons.Default.Bolt, 60),
    HARD("hard", "Difícil", "Hard", Icons.Default.LocalFireDepartment, 100);

    fun badge(lang: String): String = if (lang == "en") badgeEn else badgeEs
}

enum class ChallengeStatus {
    COMPLETED,
    PENDING,
    NOT_STARTED
}

data class ChallengeExample(
    val input: String,
    val output: String
)

data class ChallengeTestCase(
    val nameEs: String,
    val nameEn: String,
    val inputDescriptionEs: String,
    val inputDescriptionEn: String,
    val expectedOutput: String
) {
    fun name(lang: String): String = if (lang == "en") nameEn else nameEs
    fun inputDescription(lang: String): String = if (lang == "en") inputDescriptionEn else inputDescriptionEs
}

data class DailyChallenge(
    val id: String,
    val difficulty: ChallengeDifficulty,
    val titleEs: String,
    val titleEn: String,
    val completionRatePercent: Int,
    val tagsEs: List<String>,
    val tagsEn: List<String>,
    val descriptionEs: String,
    val descriptionEn: String,
    val examples: List<ChallengeExample>,
    val closingNoteEs: String,
    val closingNoteEn: String,
    val starterCode: String,
    val testCases: List<ChallengeTestCase>
) {
    fun title(lang: String): String = if (lang == "en") titleEn else titleEs
    fun tags(lang: String): List<String> = if (lang == "en") tagsEn else tagsEs
    fun description(lang: String): String = if (lang == "en") descriptionEn else descriptionEs
    fun closingNote(lang: String): String = if (lang == "en") closingNoteEn else closingNoteEs
}

object DailyChallengeCatalog {
    val challenges = listOf(
        DailyChallenge(
            id = "basic_hello_poo",
            difficulty = ChallengeDifficulty.BASIC,
            titleEs = "Saludo desde un Objeto",
            titleEn = "Greeting from an Object",
            completionRatePercent = 91,
            tagsEs = listOf("CLASES", "MÉTODOS"),
            tagsEn = listOf("CLASSES", "METHODS"),
            descriptionEs = "Tu equipo está armando una utilidad base en Java y necesita que una instancia de la clase Saludo entregue el mensaje exacto de bienvenida.",
            descriptionEn = "Your team is building a core Java utility and needs a Saludo instance to return the exact welcome message.",
            examples = listOf(
                ChallengeExample(input = "s.saludar()", output = "Hola JavaBoost")
            ),
            closingNoteEs = "Crea la clase Saludo con el método público saludar() que retorne exactamente \"Hola JavaBoost\" e imprímelo en main.",
            closingNoteEn = "Create the Saludo class with a public saludar() method returning \"Hola JavaBoost\" and print it in main.",
            starterCode = """
                public class Main {
                    public static void main(String[] args) {
                        Saludo s = new Saludo();
                        System.out.println(s.saludar());
                    }
                }

                class Saludo {
                    public String saludar() {
                        return "";
                    }
                }
            """.trimIndent(),
            testCases = listOf(
                ChallengeTestCase(
                    nameEs = "Prueba 1: Saludo estándar",
                    nameEn = "Test 1: Standard greeting",
                    inputDescriptionEs = "s.saludar()",
                    inputDescriptionEn = "s.saludar()",
                    expectedOutput = "Hola JavaBoost"
                )
            )
        ),
        DailyChallenge(
            id = "normal_rectangulo_area",
            difficulty = ChallengeDifficulty.NORMAL,
            titleEs = "Encapsulamiento: Área de Rectángulo",
            titleEn = "Encapsulation: Rectangle Area",
            completionRatePercent = 76,
            tagsEs = listOf("ENCAPSULAMIENTO", "CONSTRUCTORES"),
            tagsEn = listOf("ENCAPSULATION", "CONSTRUCTORS"),
            descriptionEs = "Necesitas modelar figuras geométricas protegiendo sus dimensiones internas con atributos privados y calculando su área mediante un método de instancia.",
            descriptionEn = "You need to model geometric shapes by keeping dimensions private and computing the area through an instance method.",
            examples = listOf(
                ChallengeExample(input = "Rectangulo(6, 4).area()", output = "24"),
                ChallengeExample(input = "Rectangulo(5, 3).area()", output = "15")
            ),
            closingNoteEs = "Mantén base y altura como atributos privados, inicialízalos en el constructor y retorna base * altura en area().",
            closingNoteEn = "Keep base and altura private, initialize them in the constructor, and return base * altura in area().",
            starterCode = """
                public class Main {
                    public static void main(String[] args) {
                        Rectangulo r = new Rectangulo(6, 4);
                        System.out.println(r.area());
                    }
                }

                class Rectangulo {
                    private int base;
                    private int altura;

                    public Rectangulo(int base, int altura) {
                        this.base = base;
                        this.altura = altura;
                    }

                    public int area() {
                        return 0;
                    }
                }
            """.trimIndent(),
            testCases = listOf(
                ChallengeTestCase(
                    nameEs = "Prueba 1: Base 6 x Altura 4",
                    nameEn = "Test 1: Base 6 x Height 4",
                    inputDescriptionEs = "Rectangulo(6, 4).area()",
                    inputDescriptionEn = "Rectangulo(6, 4).area()",
                    expectedOutput = "24"
                )
            )
        ),
        DailyChallenge(
            id = "hard_polimorfismo_pago",
            difficulty = ChallengeDifficulty.HARD,
            titleEs = "Polimorfismo: Cálculo de Comisión",
            titleEn = "Polymorphism: Fee Calculation",
            completionRatePercent = 58,
            tagsEs = listOf("HERENCIA", "POLIMORFISMO"),
            tagsEn = listOf("INHERITANCE", "POLYMORPHISM"),
            descriptionEs = "El sistema de cobros aplica una comisión base de 5.0 en Pago, pero los clientes VIP tienen una comisión preferencial de 2.0 en PagoVIP.",
            descriptionEn = "The billing system applies a base fee of 5.0 in Pago, while VIP clients receive a preferred fee of 2.0 in PagoVIP.",
            examples = listOf(
                ChallengeExample(input = "Pago base (100.0)", output = "105.0"),
                ChallengeExample(input = "PagoVIP (100.0)", output = "102.0")
            ),
            closingNoteEs = "Sobrescribe calcularTotal(double monto) en PagoVIP para retornar monto + 2.0 e imprime el resultado desde main.",
            closingNoteEn = "Override calcularTotal(double monto) in PagoVIP to return monto + 2.0 and print the result from main.",
            starterCode = """
                public class Main {
                    public static void main(String[] args) {
                        Pago p = new PagoVIP();
                        System.out.println(p.calcularTotal(100.0));
                    }
                }

                class Pago {
                    public double calcularTotal(double monto) {
                        return monto + 5.0;
                    }
                }

                class PagoVIP extends Pago {
                    @Override
                    public double calcularTotal(double monto) {
                        return 0.0;
                    }
                }
            """.trimIndent(),
            testCases = listOf(
                ChallengeTestCase(
                    nameEs = "Prueba 1: Despacho polimórfico PagoVIP(100.0)",
                    nameEn = "Test 1: Polymorphic dispatch PagoVIP(100.0)",
                    inputDescriptionEs = "Pago p = new PagoVIP(); p.calcularTotal(100.0)",
                    inputDescriptionEn = "Pago p = new PagoVIP(); p.calcularTotal(100.0)",
                    expectedOutput = "102.0"
                )
            )
        )
    )

    fun challengeFor(difficulty: ChallengeDifficulty): DailyChallenge {
        return challenges.firstOrNull { it.difficulty == difficulty } ?: challenges.first()
    }
}