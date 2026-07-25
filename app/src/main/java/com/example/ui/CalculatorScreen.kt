package com.example.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.components.DisplayArea
import com.example.ui.components.HistoryDrawer
import com.example.ui.components.ScientificKeypad
import com.example.ui.components.SpecializedToolsView
import com.example.ui.components.StandardKeypad
import com.example.ui.components.UnitConverterView

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalculatorScreen(
    viewModel: CalculatorViewModel = viewModel()
) {
    val mode by viewModel.mode.collectAsState()
    val expression by viewModel.expression.collectAsState()
    val currentInput by viewModel.currentInput.collectAsState()
    val liveResult by viewModel.liveResult.collectAsState()
    val isDegreeMode by viewModel.isDegreeMode.collectAsState()
    val activeOperator by viewModel.activeOperator.collectAsState()
    val isHistoryOpen by viewModel.isHistoryOpen.collectAsState()
    val historyList by viewModel.historyList.collectAsState()

    // Unit Converter State
    val selectedCategory by viewModel.selectedUnitCategory.collectAsState()
    val fromUnit by viewModel.fromUnit.collectAsState()
    val toUnit by viewModel.toUnit.collectAsState()
    val converterInput by viewModel.converterInput.collectAsState()
    val converterOutput by viewModel.converterOutput.collectAsState()

    // Tools State
    val activeTool by viewModel.activeTool.collectAsState()
    val loanPrincipal by viewModel.loanPrincipal.collectAsState()
    val loanRate by viewModel.loanRate.collectAsState()
    val loanYears by viewModel.loanYears.collectAsState()
    val loanResult by viewModel.loanResult.collectAsState()

    val bmiWeight by viewModel.bmiWeight.collectAsState()
    val bmiHeight by viewModel.bmiHeight.collectAsState()
    val bmiResult by viewModel.bmiResult.collectAsState()

    val bodyFatIsMale by viewModel.bodyFatIsMale.collectAsState()
    val bodyFatWeight by viewModel.bodyFatWeight.collectAsState()
    val bodyFatHeight by viewModel.bodyFatHeight.collectAsState()
    val bodyFatWaist by viewModel.bodyFatWaist.collectAsState()
    val bodyFatNeck by viewModel.bodyFatNeck.collectAsState()
    val bodyFatHip by viewModel.bodyFatHip.collectAsState()
    val bodyFatResult by viewModel.bodyFatResult.collectAsState()

    val tipBill by viewModel.tipBill.collectAsState()
    val tipPercent by viewModel.tipPercent.collectAsState()
    val tipPeople by viewModel.tipPeople.collectAsState()
    val discountPercent by viewModel.discountPercent.collectAsState()
    val tipDiscountResult by viewModel.tipDiscountResult.collectAsState()

    val startDate by viewModel.startDate.collectAsState()
    val endDate by viewModel.endDate.collectAsState()
    val dateResult by viewModel.dateResult.collectAsState()

    val sheetState = rememberModalBottomSheetState()

    Scaffold(
        containerColor = Color.Black,
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.statusBars)
            .navigationBarsPadding()
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(Color.Black)
        ) {
            // Mode Segmented Switcher Header
            ModeSelectorHeader(
                currentMode = mode,
                onModeSelected = { viewModel.setMode(it) }
            )

            // Animated Screen Content according to active Mode
            AnimatedContent(
                targetState = mode,
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                label = "mode_transition",
                modifier = Modifier.weight(1f)
            ) { targetMode ->
                when (targetMode) {
                    CalculatorMode.STANDARD -> {
                        Column(modifier = Modifier.fillMaxSize()) {
                            DisplayArea(
                                expression = expression,
                                currentInput = currentInput,
                                liveResult = liveResult,
                                isDegreeMode = isDegreeMode,
                                onToggleDegreeMode = { viewModel.toggleDegreeMode() },
                                onOpenHistory = { viewModel.toggleHistory() },
                                onBackspace = { viewModel.onBackspace() },
                                historyCount = historyList.size,
                                modifier = Modifier.weight(1f)
                            )
                            StandardKeypad(
                                currentInput = currentInput,
                                activeOperator = activeOperator,
                                onDigit = { viewModel.onDigit(it) },
                                onDecimal = { viewModel.onDecimal() },
                                onOperator = { viewModel.onOperator(it) },
                                onToggleSign = { viewModel.onToggleSign() },
                                onPercent = { viewModel.onPercent() },
                                onClear = { viewModel.onClear() },
                                onEqual = { viewModel.onEqual() }
                            )
                        }
                    }
                    CalculatorMode.SCIENTIFIC -> {
                        Column(modifier = Modifier.fillMaxSize()) {
                            DisplayArea(
                                expression = expression,
                                currentInput = currentInput,
                                liveResult = liveResult,
                                isDegreeMode = isDegreeMode,
                                onToggleDegreeMode = { viewModel.toggleDegreeMode() },
                                onOpenHistory = { viewModel.toggleHistory() },
                                onBackspace = { viewModel.onBackspace() },
                                historyCount = historyList.size,
                                modifier = Modifier.weight(0.28f)
                            )
                            ScientificKeypad(
                                currentInput = currentInput,
                                activeOperator = activeOperator,
                                isDegreeMode = isDegreeMode,
                                onToggleDegreeMode = { viewModel.toggleDegreeMode() },
                                onDigit = { viewModel.onDigit(it) },
                                onDecimal = { viewModel.onDecimal() },
                                onOperator = { viewModel.onOperator(it) },
                                onScientificFunction = { viewModel.onScientificFunction(it) },
                                onToggleSign = { viewModel.onToggleSign() },
                                onPercent = { viewModel.onPercent() },
                                onClear = { viewModel.onClear() },
                                onEqual = { viewModel.onEqual() },
                                onMemoryClear = { viewModel.onMemoryClear() },
                                onMemoryRecall = { viewModel.onMemoryRecall() },
                                onMemoryAdd = { viewModel.onMemoryAdd() },
                                onMemorySubtract = { viewModel.onMemorySubtract() },
                                modifier = Modifier.weight(0.72f)
                            )
                        }
                    }
                    CalculatorMode.CONVERTER -> {
                        UnitConverterView(
                            selectedCategory = selectedCategory,
                            fromUnit = fromUnit,
                            toUnit = toUnit,
                            inputVal = converterInput,
                            outputVal = converterOutput,
                            onCategorySelected = { viewModel.setUnitCategory(it) },
                            onFromUnitSelected = { viewModel.setFromUnit(it) },
                            onToUnitSelected = { viewModel.setToUnit(it) },
                            onSwapUnits = { viewModel.swapUnits() },
                            onInputChanged = { viewModel.onConverterInputChanged(it) }
                        )
                    }
                    CalculatorMode.TOOLS -> {
                        SpecializedToolsView(
                            activeTool = activeTool,
                            onToolSelected = { viewModel.setTool(it) },
                            loanPrincipal = loanPrincipal,
                            loanRate = loanRate,
                            loanYears = loanYears,
                            loanResult = loanResult,
                            onLoanChanged = { p, r, y ->
                                viewModel.loanPrincipal.value = p
                                viewModel.loanRate.value = r
                                viewModel.loanYears.value = y
                                viewModel.recalculateLoan()
                            },
                            bmiWeight = bmiWeight,
                            bmiHeight = bmiHeight,
                            bmiResult = bmiResult,
                            onBmiChanged = { w, h ->
                                viewModel.bmiWeight.value = w
                                viewModel.bmiHeight.value = h
                                viewModel.recalculateBmi()
                            },
                            bodyFatIsMale = bodyFatIsMale,
                            bodyFatWeight = bodyFatWeight,
                            bodyFatHeight = bodyFatHeight,
                            bodyFatWaist = bodyFatWaist,
                            bodyFatNeck = bodyFatNeck,
                            bodyFatHip = bodyFatHip,
                            bodyFatResult = bodyFatResult,
                            onBodyFatChanged = { isMale, w, h, waist, neck, hip ->
                                viewModel.bodyFatIsMale.value = isMale
                                viewModel.bodyFatWeight.value = w
                                viewModel.bodyFatHeight.value = h
                                viewModel.bodyFatWaist.value = waist
                                viewModel.bodyFatNeck.value = neck
                                viewModel.bodyFatHip.value = hip
                                viewModel.recalculateBodyFat()
                            },
                            tipBill = tipBill,
                            tipPercent = tipPercent,
                            tipPeople = tipPeople,
                            discountPercent = discountPercent,
                            tipDiscountResult = tipDiscountResult,
                            onTipDiscountChanged = { b, t, p, d ->
                                viewModel.tipBill.value = b
                                viewModel.tipPercent.value = t
                                viewModel.tipPeople.value = p
                                viewModel.discountPercent.value = d
                                viewModel.recalculateTipDiscount()
                            },
                            startDate = startDate,
                            endDate = endDate,
                            dateResult = dateResult,
                            onDateChanged = { start, end ->
                                viewModel.startDate.value = start
                                viewModel.endDate.value = end
                                viewModel.recalculateDate()
                            }
                        )
                    }
                }
            }
        }

        if (isHistoryOpen) {
            HistoryDrawer(
                historyList = historyList,
                sheetState = sheetState,
                onDismiss = { viewModel.toggleHistory() },
                onSelectHistoryItem = { viewModel.applyHistoryItem(it) },
                onClearHistory = { viewModel.clearHistory() }
            )
        }
    }
}

@Composable
fun ModeSelectorHeader(
    currentMode: CalculatorMode,
    onModeSelected: (CalculatorMode) -> Unit
) {
    Surface(
        color = Color(0xFF1C1C1E),
        shape = RoundedCornerShape(24.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .testTag("mode_selector_bar")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(4.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            CalculatorMode.values().forEach { mode ->
                val isSelected = mode == currentMode
                val label = when (mode) {
                    CalculatorMode.STANDARD -> "Standard"
                    CalculatorMode.SCIENTIFIC -> "Scientific"
                    CalculatorMode.CONVERTER -> "Converter"
                    CalculatorMode.TOOLS -> "Tools"
                }

                Surface(
                    onClick = { onModeSelected(mode) },
                    shape = RoundedCornerShape(20.dp),
                    color = if (isSelected) Color(0xFFFF9F0A) else Color.Transparent,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("mode_btn_${mode.name}")
                ) {
                    Text(
                        text = label,
                        color = if (isSelected) Color.Black else Color(0xFF8E8E93),
                        fontSize = 13.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        modifier = Modifier.padding(vertical = 8.dp),
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                }
            }
        }
    }
}
