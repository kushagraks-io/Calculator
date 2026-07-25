package com.example.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun ScientificKeypad(
    currentInput: String,
    activeOperator: String?,
    isDegreeMode: Boolean,
    onToggleDegreeMode: () -> Unit,
    onDigit: (String) -> Unit,
    onDecimal: () -> Unit,
    onOperator: (String) -> Unit,
    onScientificFunction: (String) -> Unit,
    onToggleSign: () -> Unit,
    onPercent: () -> Unit,
    onClear: () -> Unit,
    onEqual: () -> Unit,
    onMemoryClear: () -> Unit,
    onMemoryRecall: () -> Unit,
    onMemoryAdd: () -> Unit,
    onMemorySubtract: () -> Unit,
    modifier: Modifier = Modifier
) {
    var is2ndPage by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(6.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Scientific Row 1: Memory & Parentheses
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            AppleButton(
                text = "(",
                type = AppleButtonType.SCIENTIFIC,
                onClick = { onScientificFunction("(") },
                fontSize = 18.sp,
                aspectRatioVal = null,
                modifier = Modifier.weight(1f)
            )
            AppleButton(
                text = ")",
                type = AppleButtonType.SCIENTIFIC,
                onClick = { onScientificFunction(")") },
                fontSize = 18.sp,
                aspectRatioVal = null,
                modifier = Modifier.weight(1f)
            )
            AppleButton(
                text = "mc",
                type = AppleButtonType.SCIENTIFIC,
                onClick = onMemoryClear,
                fontSize = 16.sp,
                aspectRatioVal = null,
                modifier = Modifier.weight(1f)
            )
            AppleButton(
                text = "m+",
                type = AppleButtonType.SCIENTIFIC,
                onClick = onMemoryAdd,
                fontSize = 16.sp,
                aspectRatioVal = null,
                modifier = Modifier.weight(1f)
            )
            AppleButton(
                text = "m-",
                type = AppleButtonType.SCIENTIFIC,
                onClick = onMemorySubtract,
                fontSize = 16.sp,
                aspectRatioVal = null,
                modifier = Modifier.weight(1f)
            )
            AppleButton(
                text = "mr",
                type = AppleButtonType.SCIENTIFIC,
                onClick = onMemoryRecall,
                fontSize = 16.sp,
                aspectRatioVal = null,
                modifier = Modifier.weight(1f)
            )
        }

        // Scientific Row 2: Powers & Exponents
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            AppleButton(
                text = if (is2ndPage) "1ˢᵗ" else "2ⁿᵈ",
                type = AppleButtonType.SCIENTIFIC,
                onClick = { is2ndPage = !is2ndPage },
                fontSize = 16.sp,
                aspectRatioVal = null,
                modifier = Modifier.weight(1f)
            )
            AppleButton(
                text = "x²",
                type = AppleButtonType.SCIENTIFIC,
                onClick = { onScientificFunction("x²") },
                fontSize = 18.sp,
                aspectRatioVal = null,
                modifier = Modifier.weight(1f)
            )
            AppleButton(
                text = "x³",
                type = AppleButtonType.SCIENTIFIC,
                onClick = { onScientificFunction("x³") },
                fontSize = 18.sp,
                aspectRatioVal = null,
                modifier = Modifier.weight(1f)
            )
            AppleButton(
                text = "xʸ",
                type = AppleButtonType.SCIENTIFIC,
                onClick = { onScientificFunction("xʸ") },
                fontSize = 18.sp,
                aspectRatioVal = null,
                modifier = Modifier.weight(1f)
            )
            AppleButton(
                text = "eˣ",
                type = AppleButtonType.SCIENTIFIC,
                onClick = { onScientificFunction("eˣ") },
                fontSize = 18.sp,
                aspectRatioVal = null,
                modifier = Modifier.weight(1f)
            )
            AppleButton(
                text = "10ˣ",
                type = AppleButtonType.SCIENTIFIC,
                onClick = { onScientificFunction("10ˣ") },
                fontSize = 18.sp,
                aspectRatioVal = null,
                modifier = Modifier.weight(1f)
            )
        }

        // Scientific Row 3: Roots & Logarithms
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            AppleButton(
                text = "1/x",
                type = AppleButtonType.SCIENTIFIC,
                onClick = { onScientificFunction("1/x") },
                fontSize = 16.sp,
                aspectRatioVal = null,
                modifier = Modifier.weight(1f)
            )
            AppleButton(
                text = "√x",
                type = AppleButtonType.SCIENTIFIC,
                onClick = { onScientificFunction("sqrt") },
                fontSize = 18.sp,
                aspectRatioVal = null,
                modifier = Modifier.weight(1f)
            )
            AppleButton(
                text = "³√x",
                type = AppleButtonType.SCIENTIFIC,
                onClick = { onScientificFunction("cbrt") },
                fontSize = 18.sp,
                aspectRatioVal = null,
                modifier = Modifier.weight(1f)
            )
            AppleButton(
                text = "ln",
                type = AppleButtonType.SCIENTIFIC,
                onClick = { onScientificFunction("ln") },
                fontSize = 18.sp,
                aspectRatioVal = null,
                modifier = Modifier.weight(1f)
            )
            AppleButton(
                text = "log₁₀",
                type = AppleButtonType.SCIENTIFIC,
                onClick = { onScientificFunction("log") },
                fontSize = 16.sp,
                aspectRatioVal = null,
                modifier = Modifier.weight(1f)
            )
            AppleButton(
                text = "x!",
                type = AppleButtonType.SCIENTIFIC,
                onClick = { onScientificFunction("n!") },
                fontSize = 18.sp,
                aspectRatioVal = null,
                modifier = Modifier.weight(1f)
            )
        }

        // Scientific Row 4: Trig Functions & Constants
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            AppleButton(
                text = if (is2ndPage) "sin⁻¹" else "sin",
                type = AppleButtonType.SCIENTIFIC,
                onClick = { onScientificFunction(if (is2ndPage) "asin" else "sin") },
                fontSize = 16.sp,
                aspectRatioVal = null,
                modifier = Modifier.weight(1f)
            )
            AppleButton(
                text = if (is2ndPage) "cos⁻¹" else "cos",
                type = AppleButtonType.SCIENTIFIC,
                onClick = { onScientificFunction(if (is2ndPage) "acos" else "cos") },
                fontSize = 16.sp,
                aspectRatioVal = null,
                modifier = Modifier.weight(1f)
            )
            AppleButton(
                text = if (is2ndPage) "tan⁻¹" else "tan",
                type = AppleButtonType.SCIENTIFIC,
                onClick = { onScientificFunction(if (is2ndPage) "atan" else "tan") },
                fontSize = 16.sp,
                aspectRatioVal = null,
                modifier = Modifier.weight(1f)
            )
            AppleButton(
                text = "e",
                type = AppleButtonType.SCIENTIFIC,
                onClick = { onScientificFunction("e") },
                fontSize = 18.sp,
                aspectRatioVal = null,
                modifier = Modifier.weight(1f)
            )
            AppleButton(
                text = "π",
                type = AppleButtonType.SCIENTIFIC,
                onClick = { onScientificFunction("π") },
                fontSize = 18.sp,
                aspectRatioVal = null,
                modifier = Modifier.weight(1f)
            )
            AppleButton(
                text = "Rand",
                type = AppleButtonType.SCIENTIFIC,
                onClick = { onDigit(String.format("%.4f", Math.random())) },
                fontSize = 14.sp,
                aspectRatioVal = null,
                modifier = Modifier.weight(1f)
            )
        }

        // Embedded Standard Keypad for immediate evaluation
        StandardKeypad(
            currentInput = currentInput,
            activeOperator = activeOperator,
            onDigit = onDigit,
            onDecimal = onDecimal,
            onOperator = onOperator,
            onToggleSign = onToggleSign,
            onPercent = onPercent,
            onClear = onClear,
            onEqual = onEqual,
            isCompact = true
        )
    }
}
