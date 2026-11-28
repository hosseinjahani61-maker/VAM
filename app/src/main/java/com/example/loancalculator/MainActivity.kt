package com.example.loancalculator

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale
import kotlin.math.pow

data class LoanCalculationResult(
    val monthlyInstallment: Double,
    val totalInterest: Double,
    val totalPayment: Double
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                MaterialTheme(
                    colorScheme = lightColorScheme(
                        primary = Color(0xFF0D47A1),
                        secondary = Color(0xFF00796B)
                    )
                ) {
                    Surface(
                        modifier = Modifier.fillMaxSize(),
                        color = MaterialTheme.colorScheme.background
                    ) {
                        LoanCalculatorScreen()
                    }
                }
            }
        }
    }
}

fun formatMoney(amount: Double): String {
    val symbols = DecimalFormatSymbols(Locale.US)
    val formatter = DecimalFormat("#,###", symbols)
    return formatter.format(amount)
}

@Composable
fun LoanCalculatorScreen() {
    var principalInput by remember { mutableStateOf("100000000") }
    var annualRateInput by remember { mutableStateOf("23") }
    var monthsInput by remember { mutableStateOf("36") }

    var result by remember { mutableStateOf<LoanCalculationResult?>(null) }
    var errorText by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "محاسبه‌گر قسط وام بانکی",
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = "محاسبه اقساط مساوی ماهانه (فرمول استاندارد بانکی)",
            fontSize = 13.sp,
            color = Color.Gray,
            modifier = Modifier.padding(bottom = 24.dp)
        )

        OutlinedTextField(
            value = principalInput,
            onValueChange = { principalInput = it.filter { ch -> ch.isDigit() || ch == '.' } },
            label = { Text("مبلغ اصل وام (تومان / ریال)") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(14.dp))

        OutlinedTextField(
            value = annualRateInput,
            onValueChange = { annualRateInput = it },
            label = { Text("نرخ بهره سالانه (درصد %)") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(14.dp))

        OutlinedTextField(
            value = monthsInput,
            onValueChange = { monthsInput = it.filter { ch -> ch.isDigit() } },
            label = { Text("تعداد اقساط ماهانه (ماه)") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = {
                errorText = null
                result = null

                val p = principalInput.toDoubleOrNull()
                val annualRate = annualRateInput.toDoubleOrNull()
                val n = monthsInput.toIntOrNull()

                when {
                    p == null || annualRate == null || n == null -> {
                        errorText = "لطفاً تمامی فیلدها را با مقادیر عددی معتبر پر کنید."
                    }
                    p <= 0 -> {
                        errorText = "مبلغ اصل وام باید بزرگ‌تر از صفر باشد."
                    }
                    annualRate < 0 -> {
                        errorText = "نرخ بهره نمی‌تواند منفی باشد."
                    }
                    n <= 0 -> {
                        errorText = "تعداد اقساط باید حداقل ۱ ماه باشد."
                    }
                    else -> {
                        val monthlyInstallment = if (annualRate == 0.0) {
                            p / n
                        } else {
                            val r = (annualRate / 100.0) / 12.0
                            val factor = (1.0 + r).pow(n)
                            p * (r * factor) / (factor - 1.0)
                        }
                        val totalPayment = monthlyInstallment * n
                        val totalInterest = totalPayment - p

                        result = LoanCalculationResult(
                            monthlyInstallment = monthlyInstallment,
                            totalInterest = totalInterest,
                            totalPayment = totalPayment
                        )
                    }
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
        ) {
            Text(text = "محاسبه قسط وام", fontSize = 16.sp, fontWeight = FontWeight.Bold)
        }

        Spacer(modifier = Modifier.height(24.dp))

        errorText?.let { error ->
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFFFFEBEE)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = error,
                    color = Color(0xFFC62828),
                    modifier = Modifier.padding(16.dp),
                    fontWeight = FontWeight.Medium
                )
            }
        }

        result?.let { res ->
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFFE3F2FD)),
                modifier = Modifier.fillMaxWidth(),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Column(
                    modifier = Modifier
                        .padding(20.dp)
                        .fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "مبلغ هر قسط ماهانه:",
                        fontSize = 15.sp,
                        color = Color(0xFF1565C0)
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = formatMoney(res.monthlyInstallment),
                        fontSize = 30.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF0D47A1)
                    )

                    HorizontalDivider(modifier = Modifier.padding(vertical = 14.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(text = "کل سود وام:", color = Color.DarkGray, fontSize = 14.sp)
                        Text(
                            text = formatMoney(res.totalInterest),
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFC62828),
                            fontSize = 15.sp
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(text = "مجموع اصل و سود بازپرداخت:", color = Color.DarkGray, fontSize = 14.sp)
                        Text(
                            text = formatMoney(res.totalPayment),
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF1B5E20),
                            fontSize = 15.sp
                        )
                    }
                }
            }
        }
    }
}
