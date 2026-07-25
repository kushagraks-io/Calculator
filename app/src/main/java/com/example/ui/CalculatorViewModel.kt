package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.calculator.ExpressionEvaluator
import com.example.converters.ConversionUnit
import com.example.converters.UnitCategory
import com.example.converters.UnitConverterEngine
import com.example.data.AppDatabase
import com.example.data.HistoryEntity
import com.example.tools.BmiResult
import com.example.tools.BodyFatResult
import com.example.tools.DateDifferenceResult
import com.example.tools.LoanResult
import com.example.tools.SpecializedCalculators
import com.example.tools.TipDiscountResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate

enum class CalculatorMode {
    STANDARD,
    SCIENTIFIC,
    CONVERTER,
    TOOLS
}

enum class SpecializedToolType {
    LOAN,
    BMI,
    BODY_FAT,
    DISCOUNT_TIP,
    DATE
}

class CalculatorViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getDatabase(application)
    private val historyDao = db.historyDao()

    val historyList: StateFlow<List<HistoryEntity>> = historyDao.getAllHistory()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // --- Mode State ---
    private val _mode = MutableStateFlow(CalculatorMode.STANDARD)
    val mode: StateFlow<CalculatorMode> = _mode.asStateFlow()

    fun setMode(newMode: CalculatorMode) {
        _mode.value = newMode
    }

    // --- Calculator State ---
    private val _expression = MutableStateFlow("")
    val expression: StateFlow<String> = _expression.asStateFlow()

    private val _currentInput = MutableStateFlow("0")
    val currentInput: StateFlow<String> = _currentInput.asStateFlow()

    private val _liveResult = MutableStateFlow("")
    val liveResult: StateFlow<String> = _liveResult.asStateFlow()

    private val _isDegreeMode = MutableStateFlow(true)
    val isDegreeMode: StateFlow<Boolean> = _isDegreeMode.asStateFlow()

    private val _activeOperator = MutableStateFlow<String?>(null)
    val activeOperator: StateFlow<String?> = _activeOperator.asStateFlow()

    private val _memoryValue = MutableStateFlow(0.0)
    val memoryValue: StateFlow<Double> = _memoryValue.asStateFlow()

    private val _isHistoryOpen = MutableStateFlow(false)
    val isHistoryOpen: StateFlow<Boolean> = _isHistoryOpen.asStateFlow()

    private var isEvaluated = false

    // --- Unit Converter State ---
    private val _selectedUnitCategory = MutableStateFlow(UnitCategory.LENGTH)
    val selectedUnitCategory: StateFlow<UnitCategory> = _selectedUnitCategory.asStateFlow()

    private val _fromUnit = MutableStateFlow(UnitConverterEngine.unitsMap[UnitCategory.LENGTH]!![0])
    val fromUnit: StateFlow<ConversionUnit> = _fromUnit.asStateFlow()

    private val _toUnit = MutableStateFlow(UnitConverterEngine.unitsMap[UnitCategory.LENGTH]!![1])
    val toUnit: StateFlow<ConversionUnit> = _toUnit.asStateFlow()

    private val _converterInput = MutableStateFlow("1")
    val converterInput: StateFlow<String> = _converterInput.asStateFlow()

    private val _converterOutput = MutableStateFlow("")
    val converterOutput: StateFlow<String> = _converterOutput.asStateFlow()

    // --- Tools State ---
    private val _activeTool = MutableStateFlow(SpecializedToolType.LOAN)
    val activeTool: StateFlow<SpecializedToolType> = _activeTool.asStateFlow()

    // Loan inputs
    val loanPrincipal = MutableStateFlow("250000")
    val loanRate = MutableStateFlow("6.5")
    val loanYears = MutableStateFlow("30")
    private val _loanResult = MutableStateFlow(LoanResult(0.0, 0.0, 0.0))
    val loanResult: StateFlow<LoanResult> = _loanResult.asStateFlow()

    // BMI inputs
    val bmiWeight = MutableStateFlow("70")
    val bmiHeight = MutableStateFlow("175")
    private val _bmiResult = MutableStateFlow(BmiResult(0.0, "", 0L, 0.0, 0.0))
    val bmiResult: StateFlow<BmiResult> = _bmiResult.asStateFlow()

    // Body Fat inputs
    val bodyFatIsMale = MutableStateFlow(true)
    val bodyFatWeight = MutableStateFlow("75")
    val bodyFatHeight = MutableStateFlow("178")
    val bodyFatWaist = MutableStateFlow("85")
    val bodyFatNeck = MutableStateFlow("38")
    val bodyFatHip = MutableStateFlow("95")
    private val _bodyFatResult = MutableStateFlow(BodyFatResult(0.0, 0.0, 0.0, "", 0L))
    val bodyFatResult: StateFlow<BodyFatResult> = _bodyFatResult.asStateFlow()

    // Tip & Discount inputs
    val tipBill = MutableStateFlow("85.00")
    val tipPercent = MutableStateFlow("18")
    val tipPeople = MutableStateFlow("2")
    val discountPercent = MutableStateFlow("20")
    private val _tipDiscountResult = MutableStateFlow(TipDiscountResult(0.0, 0.0, 0.0, 0.0, 0.0))
    val tipDiscountResult: StateFlow<TipDiscountResult> = _tipDiscountResult.asStateFlow()

    // Date inputs
    val startDate = MutableStateFlow(LocalDate.now().minusYears(25))
    val endDate = MutableStateFlow(LocalDate.now())
    private val _dateResult = MutableStateFlow(DateDifferenceResult(0, 0, 0, 0L, ""))
    val dateResult: StateFlow<DateDifferenceResult> = _dateResult.asStateFlow()

    init {
        updateUnitConversion()
        recalculateLoan()
        recalculateBmi()
        recalculateBodyFat()
        recalculateTipDiscount()
        recalculateDate()
    }

    fun toggleDegreeMode() {
        _isDegreeMode.value = !_isDegreeMode.value
        updateLivePreview()
    }

    fun toggleHistory() {
        _isHistoryOpen.value = !_isHistoryOpen.value
    }

    // --- Calculator Actions ---
    fun onDigit(digit: String) {
        _activeOperator.value = null
        if (isEvaluated) {
            _expression.value = ""
            _currentInput.value = digit
            isEvaluated = false
        } else {
            if (_currentInput.value == "0") {
                _currentInput.value = digit
            } else {
                _currentInput.value += digit
            }
        }
        updateLivePreview()
    }

    fun onDecimal() {
        _activeOperator.value = null
        if (isEvaluated) {
            _expression.value = ""
            _currentInput.value = "0."
            isEvaluated = false
        } else if (!_currentInput.value.contains(".")) {
            _currentInput.value += "."
        }
        updateLivePreview()
    }

    fun onOperator(op: String) {
        _activeOperator.value = op
        val current = _currentInput.value
        
        if (isEvaluated) {
            _expression.value = "$current $op "
            _currentInput.value = "0"
            isEvaluated = false
        } else {
            if (current != "0" && current != "Error") {
                _expression.value += "$current $op "
                _currentInput.value = "0"
            } else if (_expression.value.isNotEmpty()) {
                // Replace trailing operator if user taps a different operator
                val trimmed = _expression.value.trimEnd()
                if (trimmed.endsWith("+") || trimmed.endsWith("−") || trimmed.endsWith("×") || trimmed.endsWith("÷")) {
                    val lastSpace = trimmed.lastIndexOf(" ")
                    val base = if (lastSpace != -1) trimmed.substring(0, lastSpace) else ""
                    _expression.value = if (base.isEmpty()) "$op " else "$base $op "
                }
            }
        }
    }

    fun onScientificFunction(func: String) {
        _activeOperator.value = null
        if (isEvaluated) {
            _expression.value = ""
            isEvaluated = false
        }
        
        when (func) {
            "sin", "cos", "tan", "asin", "acos", "atan", "sinh", "cosh", "tanh", "log", "ln", "sqrt", "cbrt", "abs" -> {
                if (_currentInput.value != "0" && _currentInput.value != "Error") {
                    _expression.value += "$func(${_currentInput.value}) "
                    _currentInput.value = "0"
                } else {
                    _expression.value += "$func("
                }
            }
            "π" -> {
                _currentInput.value = "3.14159265"
            }
            "e" -> {
                _currentInput.value = "2.71828182"
            }
            "x²" -> {
                val input = _currentInput.value
                if (input != "0") {
                    _currentInput.value = ExpressionEvaluator.evaluate("($input)^2", _isDegreeMode.value)
                }
            }
            "x³" -> {
                val input = _currentInput.value
                if (input != "0") {
                    _currentInput.value = ExpressionEvaluator.evaluate("($input)^3", _isDegreeMode.value)
                }
            }
            "xʸ" -> {
                onOperator("^")
            }
            "10ˣ" -> {
                val input = _currentInput.value
                _currentInput.value = ExpressionEvaluator.evaluate("10^($input)", _isDegreeMode.value)
            }
            "eˣ" -> {
                val input = _currentInput.value
                _currentInput.value = ExpressionEvaluator.evaluate("e^($input)", _isDegreeMode.value)
            }
            "1/x" -> {
                val input = _currentInput.value
                _currentInput.value = ExpressionEvaluator.evaluate("1/($input)", _isDegreeMode.value)
            }
            "n!" -> {
                val input = _currentInput.value
                _expression.value += "$input! "
                _currentInput.value = "0"
            }
            "(" -> {
                if (_currentInput.value != "0") {
                    _expression.value += "${_currentInput.value} × ("
                    _currentInput.value = "0"
                } else {
                    _expression.value += "("
                }
            }
            ")" -> {
                if (_currentInput.value != "0") {
                    _expression.value += "${_currentInput.value}) "
                    _currentInput.value = "0"
                } else {
                    _expression.value += ") "
                }
            }
        }
        updateLivePreview()
    }

    fun onToggleSign() {
        if (_currentInput.value != "0" && _currentInput.value != "Error") {
            if (_currentInput.value.startsWith("-")) {
                _currentInput.value = _currentInput.value.substring(1)
            } else {
                _currentInput.value = "-${_currentInput.value}"
            }
            updateLivePreview()
        }
    }

    fun onPercent() {
        val input = _currentInput.value.toDoubleOrNull()
        if (input != null) {
            val res = input / 100.0
            _currentInput.value = ExpressionEvaluator.formatResult(res)
            updateLivePreview()
        }
    }

    fun onBackspace() {
        if (_currentInput.value.length > 1) {
            _currentInput.value = _currentInput.value.dropLast(1)
        } else {
            _currentInput.value = "0"
        }
        updateLivePreview()
    }

    fun onClear() {
        _activeOperator.value = null
        _expression.value = ""
        _currentInput.value = "0"
        _liveResult.value = ""
        isEvaluated = false
    }

    fun onEqual() {
        _activeOperator.value = null
        val fullExpr = if (_expression.value.isNotEmpty()) {
            if (_currentInput.value != "0") {
                "${_expression.value}${_currentInput.value}"
            } else {
                _expression.value.trimEnd()
            }
        } else {
            _currentInput.value
        }

        if (fullExpr.isBlank()) return

        val evaluated = ExpressionEvaluator.evaluate(fullExpr, _isDegreeMode.value)
        
        // Save to Room DB history
        if (evaluated != "Error") {
            viewModelScope.launch {
                historyDao.insertHistory(
                    HistoryEntity(
                        expression = fullExpr,
                        result = evaluated,
                        category = _mode.value.name
                    )
                )
            }
        }

        _expression.value = "$fullExpr ="
        _currentInput.value = evaluated
        _liveResult.value = ""
        isEvaluated = true
    }

    private fun updateLivePreview() {
        if (isEvaluated) return
        val fullExpr = if (_expression.value.isNotEmpty()) {
            if (_currentInput.value != "0") "${_expression.value}${_currentInput.value}" else _expression.value
        } else {
            ""
        }
        if (fullExpr.isNotEmpty() && (fullExpr.contains("+") || fullExpr.contains("−") || fullExpr.contains("×") || fullExpr.contains("÷") || fullExpr.contains("("))) {
            val preview = ExpressionEvaluator.evaluate(fullExpr, _isDegreeMode.value)
            _liveResult.value = if (preview != "Error") preview else ""
        } else {
            _liveResult.value = ""
        }
    }

    // --- Memory Functions ---
    fun onMemoryClear() { _memoryValue.value = 0.0 }
    fun onMemoryRecall() { _currentInput.value = ExpressionEvaluator.formatResult(_memoryValue.value) }
    fun onMemoryAdd() {
        val curr = _currentInput.value.toDoubleOrNull() ?: 0.0
        _memoryValue.value += curr
    }
    fun onMemorySubtract() {
        val curr = _currentInput.value.toDoubleOrNull() ?: 0.0
        _memoryValue.value -= curr
    }

    fun clearHistory() {
        viewModelScope.launch {
            historyDao.clearHistory()
        }
    }

    fun applyHistoryItem(item: HistoryEntity) {
        _expression.value = ""
        _currentInput.value = item.result
        _isHistoryOpen.value = false
        isEvaluated = true
    }

    // --- Unit Converter Actions ---
    fun setUnitCategory(category: UnitCategory) {
        _selectedUnitCategory.value = category
        val units = UnitConverterEngine.unitsMap[category] ?: emptyList()
        if (units.isNotEmpty()) {
            _fromUnit.value = units[0]
            _toUnit.value = if (units.size > 1) units[1] else units[0]
        }
        updateUnitConversion()
    }

    fun setFromUnit(unit: ConversionUnit) {
        _fromUnit.value = unit
        updateUnitConversion()
    }

    fun setToUnit(unit: ConversionUnit) {
        _toUnit.value = unit
        updateUnitConversion()
    }

    fun swapUnits() {
        val temp = _fromUnit.value
        _fromUnit.value = _toUnit.value
        _toUnit.value = temp
        updateUnitConversion()
    }

    fun onConverterInputChanged(input: String) {
        _converterInput.value = input
        updateUnitConversion()
    }

    private fun updateUnitConversion() {
        val inputVal = _converterInput.value.toDoubleOrNull() ?: 0.0
        val converted = UnitConverterEngine.convert(
            _selectedUnitCategory.value,
            _fromUnit.value,
            _toUnit.value,
            inputVal
        )
        _converterOutput.value = UnitConverterEngine.formatConvertedValue(converted)
    }

    // --- Specialized Tools Actions ---
    fun setTool(tool: SpecializedToolType) {
        _activeTool.value = tool
    }

    fun recalculateLoan() {
        val p = loanPrincipal.value.toDoubleOrNull() ?: 0.0
        val r = loanRate.value.toDoubleOrNull() ?: 0.0
        val y = loanYears.value.toDoubleOrNull() ?: 0.0
        _loanResult.value = SpecializedCalculators.calculateLoan(p, r, y)
    }

    fun recalculateBmi() {
        val w = bmiWeight.value.toDoubleOrNull() ?: 0.0
        val h = bmiHeight.value.toDoubleOrNull() ?: 0.0
        _bmiResult.value = SpecializedCalculators.calculateBmi(w, h)
    }

    fun recalculateBodyFat() {
        val isMale = bodyFatIsMale.value
        val w = bodyFatWeight.value.toDoubleOrNull() ?: 0.0
        val h = bodyFatHeight.value.toDoubleOrNull() ?: 0.0
        val waist = bodyFatWaist.value.toDoubleOrNull() ?: 0.0
        val neck = bodyFatNeck.value.toDoubleOrNull() ?: 0.0
        val hip = bodyFatHip.value.toDoubleOrNull() ?: 0.0
        _bodyFatResult.value = SpecializedCalculators.calculateBodyFat(isMale, w, h, waist, neck, hip)
    }

    fun recalculateTipDiscount() {
        val b = tipBill.value.toDoubleOrNull() ?: 0.0
        val t = tipPercent.value.toDoubleOrNull() ?: 0.0
        val p = tipPeople.value.toIntOrNull() ?: 1
        val d = discountPercent.value.toDoubleOrNull() ?: 0.0
        _tipDiscountResult.value = SpecializedCalculators.calculateTipAndDiscount(b, t, p, d)
    }

    fun recalculateDate() {
        _dateResult.value = SpecializedCalculators.calculateDateDiff(startDate.value, endDate.value)
    }
}
