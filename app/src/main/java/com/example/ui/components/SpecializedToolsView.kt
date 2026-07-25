package com.example.ui.components

import android.app.DatePickerDialog
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.tools.BmiResult
import com.example.tools.BodyFatResult
import com.example.tools.DateDifferenceResult
import com.example.tools.LoanResult
import com.example.tools.TipDiscountResult
import com.example.ui.SpecializedToolType
import java.time.LocalDate

@Composable
fun SpecializedToolsView(
    activeTool: SpecializedToolType,
    onToolSelected: (SpecializedToolType) -> Unit,
    // Loan inputs
    loanPrincipal: String,
    loanRate: String,
    loanYears: String,
    loanResult: LoanResult,
    onLoanChanged: (p: String, r: String, y: String) -> Unit,
    // BMI inputs
    bmiWeight: String,
    bmiHeight: String,
    bmiResult: BmiResult,
    onBmiChanged: (w: String, h: String) -> Unit,
    // Body Fat inputs
    bodyFatIsMale: Boolean,
    bodyFatWeight: String,
    bodyFatHeight: String,
    bodyFatWaist: String,
    bodyFatNeck: String,
    bodyFatHip: String,
    bodyFatResult: BodyFatResult,
    onBodyFatChanged: (isMale: Boolean, w: String, h: String, waist: String, neck: String, hip: String) -> Unit,
    // Tip/Discount inputs
    tipBill: String,
    tipPercent: String,
    tipPeople: String,
    discountPercent: String,
    tipDiscountResult: TipDiscountResult,
    onTipDiscountChanged: (b: String, t: String, p: String, d: String) -> Unit,
    // Date inputs
    startDate: LocalDate,
    endDate: LocalDate,
    dateResult: DateDifferenceResult,
    onDateChanged: (start: LocalDate, end: LocalDate) -> Unit,
    modifier: Modifier = Modifier
) {
    val scrollState = rememberScrollState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Tool Selection Segment Tabs
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            items(SpecializedToolType.values()) { tool ->
                val isSelected = tool == activeTool
                val title = when (tool) {
                    SpecializedToolType.LOAN -> "Loan / Mortgage"
                    SpecializedToolType.BMI -> "BMI"
                    SpecializedToolType.BODY_FAT -> "Body Fat %"
                    SpecializedToolType.DISCOUNT_TIP -> "Tip & Discount"
                    SpecializedToolType.DATE -> "Age & Date"
                }
                Surface(
                    onClick = { onToolSelected(tool) },
                    shape = RoundedCornerShape(20.dp),
                    color = if (isSelected) Color(0xFFFF9F0A) else Color(0xFF2C2C2E),
                    modifier = Modifier.testTag("tool_${tool.name}")
                ) {
                    Text(
                        text = title,
                        color = if (isSelected) Color.Black else Color.White,
                        fontSize = 14.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                    )
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            when (activeTool) {
                SpecializedToolType.LOAN -> {
                    LoanForm(
                        principal = loanPrincipal,
                        rate = loanRate,
                        years = loanYears,
                        result = loanResult,
                        onChanged = onLoanChanged
                    )
                }
                SpecializedToolType.BMI -> {
                    BmiForm(
                        weight = bmiWeight,
                        height = bmiHeight,
                        result = bmiResult,
                        onChanged = onBmiChanged
                    )
                }
                SpecializedToolType.BODY_FAT -> {
                    BodyFatForm(
                        isMale = bodyFatIsMale,
                        weight = bodyFatWeight,
                        height = bodyFatHeight,
                        waist = bodyFatWaist,
                        neck = bodyFatNeck,
                        hip = bodyFatHip,
                        result = bodyFatResult,
                        onChanged = onBodyFatChanged
                    )
                }
                SpecializedToolType.DISCOUNT_TIP -> {
                    TipDiscountForm(
                        bill = tipBill,
                        tip = tipPercent,
                        people = tipPeople,
                        discount = discountPercent,
                        result = tipDiscountResult,
                        onChanged = onTipDiscountChanged
                    )
                }
                SpecializedToolType.DATE -> {
                    DateAgeForm(
                        startDate = startDate,
                        endDate = endDate,
                        result = dateResult,
                        onChanged = onDateChanged
                    )
                }
            }
        }
    }
}

@Composable
fun LoanForm(
    principal: String,
    rate: String,
    years: String,
    result: LoanResult,
    onChanged: (String, String, String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        ToolInputField("Loan Principal ($)", principal, { onChanged(it, rate, years) }, "input_loan_p")
        ToolInputField("Annual Interest Rate (%)", rate, { onChanged(principal, it, years) }, "input_loan_r")
        ToolInputField("Term (Years)", years, { onChanged(principal, rate, it) }, "input_loan_y")

        Spacer(modifier = Modifier.height(8.dp))

        // Results Box
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(Color(0xFF1C1C1E))
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("CALCULATED LOAN SUMMARY", color = Color(0xFF8E8E93), fontSize = 12.sp, fontWeight = FontWeight.Bold)
            ResultRow("Monthly Payment", String.format("$%.2f", result.monthlyPayment), isHighlight = true)
            ResultRow("Total Interest Paid", String.format("$%.2f", result.totalInterest))
            ResultRow("Total Payments", String.format("$%.2f", result.totalPayment))
        }
    }
}

@Composable
fun BodyFatForm(
    isMale: Boolean,
    weight: String,
    height: String,
    waist: String,
    neck: String,
    hip: String,
    result: BodyFatResult,
    onChanged: (Boolean, String, String, String, String, String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // Gender Selector
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                onClick = { onChanged(true, weight, height, waist, neck, hip) },
                shape = RoundedCornerShape(16.dp),
                color = if (isMale) Color(0xFFFF9F0A) else Color(0xFF2C2C2E),
                modifier = Modifier.weight(1f).testTag("gender_male")
            ) {
                Text(
                    text = "Male",
                    color = if (isMale) Color.Black else Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    modifier = Modifier.padding(vertical = 12.dp),
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                )
            }
            Surface(
                onClick = { onChanged(false, weight, height, waist, neck, hip) },
                shape = RoundedCornerShape(16.dp),
                color = if (!isMale) Color(0xFFFF9F0A) else Color(0xFF2C2C2E),
                modifier = Modifier.weight(1f).testTag("gender_female")
            ) {
                Text(
                    text = "Female",
                    color = if (!isMale) Color.Black else Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    modifier = Modifier.padding(vertical = 12.dp),
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                )
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            ToolInputField("Weight (kg)", weight, { onChanged(isMale, it, height, waist, neck, hip) }, "input_bf_w", Modifier.weight(1f))
            ToolInputField("Height (cm)", height, { onChanged(isMale, weight, it, waist, neck, hip) }, "input_bf_h", Modifier.weight(1f))
        }

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            ToolInputField("Waist (cm)", waist, { onChanged(isMale, weight, height, it, neck, hip) }, "input_bf_waist", Modifier.weight(1f))
            ToolInputField("Neck (cm)", neck, { onChanged(isMale, weight, height, waist, it, hip) }, "input_bf_neck", Modifier.weight(1f))
        }

        if (!isMale) {
            ToolInputField("Hip (cm)", hip, { onChanged(isMale, weight, height, waist, neck, it) }, "input_bf_hip")
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Results Box
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(Color(0xFF1C1C1E))
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("BODY FAT SUMMARY (US NAVY)", color = Color(0xFF8E8E93), fontSize = 12.sp, fontWeight = FontWeight.Bold)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Body Fat %", color = Color.White, fontSize = 16.sp)
                Text(
                    text = String.format("%.1f%%", result.bodyFatPercentage),
                    color = Color(0xFFFF9F0A),
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            // Category Badge
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = Color(result.categoryColorHex)
            ) {
                Text(
                    text = result.category,
                    color = Color.Black,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                )
            }

            if (result.bodyFatMassKg > 0) {
                ResultRow("Fat Mass", String.format("%.1f kg", result.bodyFatMassKg))
                ResultRow("Lean Body Mass", String.format("%.1f kg", result.leanMassKg))
            }
        }
    }
}

@Composable
fun BmiForm(
    weight: String,
    height: String,
    result: BmiResult,
    onChanged: (String, String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        ToolInputField("Weight (kg)", weight, { onChanged(it, height) }, "input_bmi_w")
        ToolInputField("Height (cm)", height, { onChanged(weight, it) }, "input_bmi_h")

        Spacer(modifier = Modifier.height(8.dp))

        // Results Box
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(Color(0xFF1C1C1E))
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("BMI HEALTH SUMMARY", color = Color(0xFF8E8E93), fontSize = 12.sp, fontWeight = FontWeight.Bold)
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("BMI Value", color = Color.White, fontSize = 16.sp)
                Text(
                    text = String.format("%.1f", result.bmi),
                    color = Color.White,
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            // Category Badge
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = Color(result.categoryColorHex)
            ) {
                Text(
                    text = result.category,
                    color = Color.Black,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                )
            }

            if (result.minHealthyWeightKg > 0) {
                ResultRow(
                    "Healthy Weight Range",
                    String.format("%.1f - %.1f kg", result.minHealthyWeightKg, result.maxHealthyWeightKg)
                )
            }
        }
    }
}

@Composable
fun TipDiscountForm(
    bill: String,
    tip: String,
    people: String,
    discount: String,
    result: TipDiscountResult,
    onChanged: (String, String, String, String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        ToolInputField("Bill / Original Price ($)", bill, { onChanged(it, tip, people, discount) }, "input_tip_bill")
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            ToolInputField("Tip (%)", tip, { onChanged(bill, it, people, discount) }, "input_tip_pct", Modifier.weight(1f))
            ToolInputField("Split (People)", people, { onChanged(bill, tip, it, discount) }, "input_tip_people", Modifier.weight(1f))
        }
        ToolInputField("Discount (%)", discount, { onChanged(bill, tip, people, it) }, "input_discount_pct")

        Spacer(modifier = Modifier.height(8.dp))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(Color(0xFF1C1C1E))
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("TIP & BILL SPLIT", color = Color(0xFF8E8E93), fontSize = 12.sp, fontWeight = FontWeight.Bold)
            ResultRow("Tip Amount", String.format("$%.2f", result.tipAmount))
            ResultRow("Total with Tip", String.format("$%.2f", result.totalWithTip))
            ResultRow("Per Person Amount", String.format("$%.2f", result.perPersonAmount), isHighlight = true)

            Spacer(modifier = Modifier.height(8.dp))

            Text("DISCOUNT SUMMARY", color = Color(0xFF8E8E93), fontSize = 12.sp, fontWeight = FontWeight.Bold)
            ResultRow("You Save", String.format("$%.2f", result.discountSavings))
            ResultRow("Final Discounted Price", String.format("$%.2f", result.discountedPrice), isHighlight = true)
        }
    }
}

@Composable
fun DateAgeForm(
    startDate: LocalDate,
    endDate: LocalDate,
    result: DateDifferenceResult,
    onChanged: (LocalDate, LocalDate) -> Unit
) {
    val context = LocalContext.current

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // Start / Birth Date Picker
        Surface(
            onClick = {
                DatePickerDialog(
                    context,
                    { _, y, m, d -> onChanged(LocalDate.of(y, m + 1, d), endDate) },
                    startDate.year,
                    startDate.monthValue - 1,
                    startDate.dayOfMonth
                ).show()
            },
            shape = RoundedCornerShape(16.dp),
            color = Color(0xFF2C2C2E),
            modifier = Modifier.fillMaxWidth().testTag("picker_start_date")
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Start / Birth Date", color = Color(0xFF8E8E93), fontSize = 14.sp)
                Text(startDate.toString(), color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
        }

        // Target Date Picker
        Surface(
            onClick = {
                DatePickerDialog(
                    context,
                    { _, y, m, d -> onChanged(startDate, LocalDate.of(y, m + 1, d)) },
                    endDate.year,
                    endDate.monthValue - 1,
                    endDate.dayOfMonth
                ).show()
            },
            shape = RoundedCornerShape(16.dp),
            color = Color(0xFF2C2C2E),
            modifier = Modifier.fillMaxWidth().testTag("picker_end_date")
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("End / Target Date", color = Color(0xFF8E8E93), fontSize = 14.sp)
                Text(endDate.toString(), color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(Color(0xFF1C1C1E))
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("AGE & DURATION RESULT", color = Color(0xFF8E8E93), fontSize = 12.sp, fontWeight = FontWeight.Bold)
            ResultRow("Age / Duration", "${result.years} years, ${result.months} months, ${result.days} days", isHighlight = true)
            ResultRow("Total Days", "${result.totalDays} days")
            ResultRow("Target Day of Week", result.dayOfWeek)
        }
    }
}

@Composable
fun ToolInputField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    testTagStr: String,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label, color = Color(0xFF8E8E93)) },
        singleLine = true,
        colors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = Color.White,
            unfocusedTextColor = Color.White,
            focusedBorderColor = Color(0xFFFF9F0A),
            unfocusedBorderColor = Color(0xFF333333),
            focusedContainerColor = Color(0xFF1C1C1E),
            unfocusedContainerColor = Color(0xFF1C1C1E)
        ),
        shape = RoundedCornerShape(14.dp),
        modifier = modifier
            .fillMaxWidth()
            .testTag(testTagStr)
    )
}

@Composable
fun ResultRow(
    label: String,
    value: String,
    isHighlight: Boolean = false
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, color = Color(0xFF8E8E93), fontSize = 14.sp)
        Text(
            text = value,
            color = if (isHighlight) Color(0xFFFF9F0A) else Color.White,
            fontSize = if (isHighlight) 20.sp else 16.sp,
            fontWeight = if (isHighlight) FontWeight.Bold else FontWeight.Medium
        )
    }
}
