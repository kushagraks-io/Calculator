package com.example.tools

import java.time.LocalDate
import java.time.Period
import java.time.temporal.ChronoUnit
import kotlin.math.pow

data class LoanResult(
    val monthlyPayment: Double,
    val totalPayment: Double,
    val totalInterest: Double
)

data class BmiResult(
    val bmi: Double,
    val category: String,
    val categoryColorHex: Long,
    val minHealthyWeightKg: Double,
    val maxHealthyWeightKg: Double
)

data class TipDiscountResult(
    val tipAmount: Double,
    val totalWithTip: Double,
    val perPersonAmount: Double,
    val discountSavings: Double,
    val discountedPrice: Double
)

data class DateDifferenceResult(
    val years: Int,
    val months: Int,
    val days: Int,
    val totalDays: Long,
    val dayOfWeek: String
)

data class BodyFatResult(
    val bodyFatPercentage: Double,
    val bodyFatMassKg: Double,
    val leanMassKg: Double,
    val category: String,
    val categoryColorHex: Long
)

object SpecializedCalculators {

    fun calculateLoan(
        principal: Double,
        annualInterestRatePercent: Double,
        termYears: Double
    ): LoanResult {
        if (principal <= 0 || termYears <= 0) {
            return LoanResult(0.0, 0.0, 0.0)
        }
        if (annualInterestRatePercent <= 0) {
            val totalMonths = termYears * 12
            val monthly = principal / totalMonths
            return LoanResult(monthly, principal, 0.0)
        }

        val monthlyRate = annualInterestRatePercent / 100.0 / 12.0
        val totalPayments = termYears * 12.0

        val monthlyPayment = principal * (monthlyRate * (1 + monthlyRate).pow(totalPayments)) /
                ((1 + monthlyRate).pow(totalPayments) - 1)
        val totalPayment = monthlyPayment * totalPayments
        val totalInterest = totalPayment - principal

        return LoanResult(monthlyPayment, totalPayment, totalInterest)
    }

    fun calculateBmi(
        weightKg: Double,
        heightCm: Double
    ): BmiResult {
        if (weightKg <= 0 || heightCm <= 0) {
            return BmiResult(0.0, "Invalid Input", 0xFF8E8E93, 0.0, 0.0)
        }

        val heightM = heightCm / 100.0
        val bmi = weightKg / (heightM * heightM)

        val (category, color) = when {
            bmi < 18.5 -> "Underweight" to 0xFF64D2FF // Light blue
            bmi in 18.5..24.9 -> "Normal weight" to 0xFF30D158 // Apple Green
            bmi in 25.0..29.9 -> "Overweight" to 0xFFFF9F0A // Apple Orange
            else -> "Obesity" to 0xFFFF453A // Apple Red
        }

        // Healthy BMI range 18.5 to 24.9
        val minHealthy = 18.5 * (heightM * heightM)
        val maxHealthy = 24.9 * (heightM * heightM)

        return BmiResult(bmi, category, color, minHealthy, maxHealthy)
    }

    fun calculateTipAndDiscount(
        billAmount: Double,
        tipPercent: Double,
        splitPeople: Int,
        discountPercent: Double
    ): TipDiscountResult {
        val validBill = if (billAmount < 0) 0.0 else billAmount
        val validPeople = if (splitPeople < 1) 1 else splitPeople

        val tipAmount = validBill * (tipPercent / 100.0)
        val totalWithTip = validBill + tipAmount
        val perPerson = totalWithTip / validPeople

        val savings = validBill * (discountPercent / 100.0)
        val finalDiscountPrice = validBill - savings

        return TipDiscountResult(tipAmount, totalWithTip, perPerson, savings, finalDiscountPrice)
    }

    fun calculateDateDiff(
        startDate: LocalDate,
        endDate: LocalDate
    ): DateDifferenceResult {
        val period = Period.between(startDate, endDate)
        val totalDays = ChronoUnit.DAYS.between(startDate, endDate)
        val dayOfWeek = endDate.dayOfWeek.name.lowercase().replaceFirstChar { it.uppercase() }

        return DateDifferenceResult(
            years = kotlin.math.abs(period.years),
            months = kotlin.math.abs(period.months),
            days = kotlin.math.abs(period.days),
            totalDays = kotlin.math.abs(totalDays),
            dayOfWeek = dayOfWeek
        )
    }

    fun calculateBodyFat(
        isMale: Boolean,
        weightKg: Double,
        heightCm: Double,
        waistCm: Double,
        neckCm: Double,
        hipCm: Double
    ): BodyFatResult {
        if (weightKg <= 0 || heightCm <= 0 || waistCm <= 0 || neckCm <= 0) {
            return BodyFatResult(0.0, 0.0, 0.0, "Invalid Input", 0xFF8E8E93)
        }

        val bfPercent = if (isMale) {
            val waistMinusNeck = waistCm - neckCm
            if (waistMinusNeck <= 0) return BodyFatResult(0.0, 0.0, 0.0, "Invalid Input", 0xFF8E8E93)
            495.0 / (1.0324 - 0.19077 * kotlin.math.log10(waistMinusNeck) + 0.15456 * kotlin.math.log10(heightCm)) - 450.0
        } else {
            val waistHipMinusNeck = waistCm + hipCm - neckCm
            if (waistHipMinusNeck <= 0 || hipCm <= 0) return BodyFatResult(0.0, 0.0, 0.0, "Invalid Input", 0xFF8E8E93)
            495.0 / (1.29579 - 0.35004 * kotlin.math.log10(waistHipMinusNeck) + 0.22100 * kotlin.math.log10(heightCm)) - 450.0
        }

        val safeBf = bfPercent.coerceIn(2.0, 60.0)
        val fatMass = weightKg * (safeBf / 100.0)
        val leanMass = weightKg - fatMass

        val (category, color) = if (isMale) {
            when {
                safeBf < 6.0 -> "Essential Fat" to 0xFF64D2FF
                safeBf in 6.0..13.9 -> "Athletes" to 0xFF30D158
                safeBf in 14.0..17.9 -> "Fitness" to 0xFF30D158
                safeBf in 18.0..24.9 -> "Average" to 0xFFFF9F0A
                else -> "Obese" to 0xFFFF453A
            }
        } else {
            when {
                safeBf < 14.0 -> "Essential Fat" to 0xFF64D2FF
                safeBf in 14.0..20.9 -> "Athletes" to 0xFF30D158
                safeBf in 21.0..24.9 -> "Fitness" to 0xFF30D158
                safeBf in 25.0..31.9 -> "Average" to 0xFFFF9F0A
                else -> "Obese" to 0xFFFF453A
            }
        }

        return BodyFatResult(safeBf, fatMass, leanMass, category, color)
    }
}
