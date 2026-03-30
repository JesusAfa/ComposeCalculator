package com.example.composecalculator

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.composecalculator.ui.theme.ComposeCalculatorTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ComposeCalculatorTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    Calculadora(modifier = Modifier.padding(innerPadding))
                }
            }
        }
    }
}

@Composable
fun Calculadora(modifier: Modifier = Modifier) {
    var result by remember { mutableStateOf("") }

    Surface(
        modifier = modifier.fillMaxSize(),
        color = Color(0xFFF4F4F4) // Fondo gris muy claro tipo Xiaomi
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = 32.dp, start = 16.dp, end = 16.dp)
        ) {
            // Pantalla de resultados (Xiaomi suele tener mucho espacio arriba)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.BottomEnd
            ) {
                Text(
                    text = if (result.isEmpty()) "0" else result,
                    fontSize = 64.sp,
                    fontWeight = FontWeight.Light,
                    color = Color.Black,
                    modifier = Modifier.padding(vertical = 32.dp, horizontal = 8.dp),
                    textAlign = TextAlign.End,
                    lineHeight = 70.sp
                )
            }

            // Botones
            val buttons = listOf(
                "C", "/", "*", "-",
                "7", "8", "9", "+",
                "4", "5", "6", "=",
                "1", "2", "3", "0"
            )
            
            // Re-organización para que se vea más natural (Xiaomi Style)
            val xiaomiButtons = listOf(
                listOf("C", "/", "*", "-"),
                listOf("7", "8", "9", "+"),
                listOf("4", "5", "6", "="),
                listOf("1", "2", "3", "0")
            )

            xiaomiButtons.forEach { row ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    row.forEach { button ->
                        CalculatorButton(
                            text = button,
                            modifier = Modifier.weight(1f),
                            onClick = { result = calculateResult(result, button) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun CalculatorButton(
    text: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    // Definición de colores estilo Xiaomi
    val isOperator = text in listOf("/", "*", "-", "+", "=")
    val isSpecial = text == "C"
    
    val backgroundColor = when {
        isOperator -> Color(0xFFFF9800) // Naranja Xiaomi para operadores
        isSpecial -> Color(0xFFE0E0E0)   // Gris claro para C
        else -> Color.White              // Blanco para números
    }
    
    val contentColor = when {
        isOperator -> Color.White
        else -> Color.Black
    }

    Button(
        onClick = onClick,
        modifier = modifier
            .aspectRatio(1f), // Botones cuadrados/circulares
        shape = CircleShape,
        colors = ButtonDefaults.buttonColors(
            containerColor = backgroundColor,
            contentColor = contentColor
        ),
        contentPadding = PaddingValues(0.dp),
        elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp)
    ) {
        Text(
            text = text,
            fontSize = 28.sp,
            fontWeight = FontWeight.Medium
        )
    }
}

fun calculateResult(currentResult: String, input: String): String {
    return when (input) {
        "C" -> ""
        "=" -> {
            if (currentResult.isEmpty()) return ""
            try {
                evaluateExpression(currentResult)
            } catch (e: Exception) {
                "Error"
            }
        }
        else -> {
            if (currentResult == "Error") return input
            if (currentResult.isEmpty() && (input == "/" || input == "*" || input == "+")) {
                currentResult
            } else {
                currentResult + input
            }
        }
    }
}

fun evaluateExpression(expression: String): String {
    val operators = charArrayOf('+', '-', '*', '/')
    val searchExpression = if (expression.startsWith("-")) expression.substring(1) else expression
    val opIndexInSearch = searchExpression.indexOfAny(operators)
    
    if (opIndexInSearch == -1) return expression
    
    val opIndex = if (expression.startsWith("-")) opIndexInSearch + 1 else opIndexInSearch
    val operator = expression[opIndex]
    val parts = listOf(expression.substring(0, opIndex), expression.substring(opIndex + 1))
    
    if (parts.size < 2 || parts[1].isEmpty()) return expression
    
    val num1 = parts[0].toDoubleOrNull() ?: 0.0
    val num2 = parts[1].toDoubleOrNull() ?: 0.0
    
    val res = when (operator) {
        '+' -> num1 + num2
        '-' -> num1 - num2
        '*' -> num1 * num2
        '/' -> if (num2 != 0.0) num1 / num2 else Double.NaN
        else -> 0.0
    }
    
    return if (res.isNaN()) {
        "Error"
    } else if (res % 1.0 == 0.0) {
        res.toLong().toString()
    } else {
        "%.4f".format(java.util.Locale.US, res).trimEnd('0').trimEnd('.')
    }
}

@Preview(showBackground = true)
@Composable
fun CalculadoraPreview() {
    ComposeCalculatorTheme {
        Calculadora()
    }
}
