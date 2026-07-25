package com.example.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun StandardKeypad(
    currentInput: String,
    activeOperator: String?,
    onDigit: (String) -> Unit,
    onDecimal: () -> Unit,
    onOperator: (String) -> Unit,
    onToggleSign: () -> Unit,
    onPercent: () -> Unit,
    onClear: () -> Unit,
    onEqual: () -> Unit,
    modifier: Modifier = Modifier,
    isCompact: Boolean = false
) {
    val clearText = if (currentInput == "0" || currentInput.isEmpty()) "AC" else "C"
    val btnFontSize = if (isCompact) 20.sp else 28.sp
    val funcFontSize = if (isCompact) 18.sp else 24.sp
    val rowSpacing = if (isCompact) 6.dp else 10.dp
    val aspectVal = if (isCompact) null else 1.0f

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(if (isCompact) 2.dp else 8.dp),
        verticalArrangement = Arrangement.spacedBy(rowSpacing)
    ) {
        // Row 1: AC/C, ±, %, ÷
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(if (isCompact) 6.dp else 10.dp)
        ) {
            AppleButton(
                text = clearText,
                type = AppleButtonType.FUNCTION,
                onClick = onClear,
                fontSize = funcFontSize,
                aspectRatioVal = aspectVal,
                modifier = Modifier.weight(1f),
                testTagStr = "btn_clear"
            )
            AppleButton(
                text = "±",
                type = AppleButtonType.FUNCTION,
                onClick = onToggleSign,
                fontSize = funcFontSize,
                aspectRatioVal = aspectVal,
                modifier = Modifier.weight(1f),
                testTagStr = "btn_sign"
            )
            AppleButton(
                text = "%",
                type = AppleButtonType.FUNCTION,
                onClick = onPercent,
                fontSize = funcFontSize,
                aspectRatioVal = aspectVal,
                modifier = Modifier.weight(1f),
                testTagStr = "btn_percent"
            )
            AppleButton(
                text = "÷",
                type = AppleButtonType.OPERATOR,
                onClick = { onOperator("÷") },
                isActiveOperator = activeOperator == "÷",
                fontSize = btnFontSize,
                aspectRatioVal = aspectVal,
                modifier = Modifier.weight(1f),
                testTagStr = "btn_divide"
            )
        }

        // Row 2: 7, 8, 9, ×
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(if (isCompact) 6.dp else 10.dp)
        ) {
            AppleButton(
                text = "7",
                type = AppleButtonType.NUMBER,
                onClick = { onDigit("7") },
                fontSize = btnFontSize,
                aspectRatioVal = aspectVal,
                modifier = Modifier.weight(1f),
                testTagStr = "btn_7"
            )
            AppleButton(
                text = "8",
                type = AppleButtonType.NUMBER,
                onClick = { onDigit("8") },
                fontSize = btnFontSize,
                aspectRatioVal = aspectVal,
                modifier = Modifier.weight(1f),
                testTagStr = "btn_8"
            )
            AppleButton(
                text = "9",
                type = AppleButtonType.NUMBER,
                onClick = { onDigit("9") },
                fontSize = btnFontSize,
                aspectRatioVal = aspectVal,
                modifier = Modifier.weight(1f),
                testTagStr = "btn_9"
            )
            AppleButton(
                text = "×",
                type = AppleButtonType.OPERATOR,
                onClick = { onOperator("×") },
                isActiveOperator = activeOperator == "×",
                fontSize = btnFontSize,
                aspectRatioVal = aspectVal,
                modifier = Modifier.weight(1f),
                testTagStr = "btn_multiply"
            )
        }

        // Row 3: 4, 5, 6, −
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(if (isCompact) 6.dp else 10.dp)
        ) {
            AppleButton(
                text = "4",
                type = AppleButtonType.NUMBER,
                onClick = { onDigit("4") },
                fontSize = btnFontSize,
                aspectRatioVal = aspectVal,
                modifier = Modifier.weight(1f),
                testTagStr = "btn_4"
            )
            AppleButton(
                text = "5",
                type = AppleButtonType.NUMBER,
                onClick = { onDigit("5") },
                fontSize = btnFontSize,
                aspectRatioVal = aspectVal,
                modifier = Modifier.weight(1f),
                testTagStr = "btn_5"
            )
            AppleButton(
                text = "6",
                type = AppleButtonType.NUMBER,
                onClick = { onDigit("6") },
                fontSize = btnFontSize,
                aspectRatioVal = aspectVal,
                modifier = Modifier.weight(1f),
                testTagStr = "btn_6"
            )
            AppleButton(
                text = "−",
                type = AppleButtonType.OPERATOR,
                onClick = { onOperator("−") },
                isActiveOperator = activeOperator == "−",
                fontSize = btnFontSize,
                aspectRatioVal = aspectVal,
                modifier = Modifier.weight(1f),
                testTagStr = "btn_subtract"
            )
        }

        // Row 4: 1, 2, 3, +
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(if (isCompact) 6.dp else 10.dp)
        ) {
            AppleButton(
                text = "1",
                type = AppleButtonType.NUMBER,
                onClick = { onDigit("1") },
                fontSize = btnFontSize,
                aspectRatioVal = aspectVal,
                modifier = Modifier.weight(1f),
                testTagStr = "btn_1"
            )
            AppleButton(
                text = "2",
                type = AppleButtonType.NUMBER,
                onClick = { onDigit("2") },
                fontSize = btnFontSize,
                aspectRatioVal = aspectVal,
                modifier = Modifier.weight(1f),
                testTagStr = "btn_2"
            )
            AppleButton(
                text = "3",
                type = AppleButtonType.NUMBER,
                onClick = { onDigit("3") },
                fontSize = btnFontSize,
                aspectRatioVal = aspectVal,
                modifier = Modifier.weight(1f),
                testTagStr = "btn_3"
            )
            AppleButton(
                text = "+",
                type = AppleButtonType.OPERATOR,
                onClick = { onOperator("+") },
                isActiveOperator = activeOperator == "+",
                fontSize = btnFontSize,
                aspectRatioVal = aspectVal,
                modifier = Modifier.weight(1f),
                testTagStr = "btn_add"
            )
        }

        // Row 5: 0 (double wide), ., =
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(if (isCompact) 6.dp else 10.dp)
        ) {
            AppleButton(
                text = "0",
                type = AppleButtonType.NUMBER,
                onClick = { onDigit("0") },
                fontSize = btnFontSize,
                modifier = Modifier.weight(2.05f),
                aspectRatioVal = if (isCompact) null else 2.1f,
                testTagStr = "btn_0"
            )
            AppleButton(
                text = ".",
                type = AppleButtonType.NUMBER,
                onClick = onDecimal,
                fontSize = btnFontSize,
                aspectRatioVal = aspectVal,
                modifier = Modifier.weight(1f),
                testTagStr = "btn_decimal"
            )
            AppleButton(
                text = "=",
                type = AppleButtonType.OPERATOR,
                onClick = onEqual,
                fontSize = btnFontSize,
                aspectRatioVal = aspectVal,
                modifier = Modifier.weight(1f),
                testTagStr = "btn_equals"
            )
        }
    }
}
