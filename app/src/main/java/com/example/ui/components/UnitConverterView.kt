package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.SwapVert
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.converters.ConversionUnit
import com.example.converters.UnitCategory
import com.example.converters.UnitConverterEngine

import androidx.compose.ui.text.style.TextOverflow

@Composable
fun UnitConverterView(
    selectedCategory: UnitCategory,
    fromUnit: ConversionUnit,
    toUnit: ConversionUnit,
    inputVal: String,
    outputVal: String,
    onCategorySelected: (UnitCategory) -> Unit,
    onFromUnitSelected: (ConversionUnit) -> Unit,
    onToUnitSelected: (ConversionUnit) -> Unit,
    onSwapUnits: () -> Unit,
    onInputChanged: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val categoryUnits = UnitConverterEngine.unitsMap[selectedCategory] ?: emptyList()

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Category Selection Pills
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            items(UnitCategory.values()) { category ->
                val isSelected = category == selectedCategory
                Surface(
                    onClick = { onCategorySelected(category) },
                    shape = RoundedCornerShape(20.dp),
                    color = if (isSelected) Color(0xFFFF9F0A) else Color(0xFF2C2C2E),
                    modifier = Modifier.testTag("cat_${category.name}")
                ) {
                    Text(
                        text = category.displayName,
                        color = if (isSelected) Color.Black else Color.White,
                        fontSize = 14.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                    )
                }
            }
        }

        // Conversion Card Area
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(Color(0xFF1C1C1E))
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // "FROM" Box
            UnitBox(
                title = "From",
                unit = fromUnit,
                value = inputVal,
                availableUnits = categoryUnits,
                onUnitSelected = onFromUnitSelected,
                isInput = true,
                testTagStr = "from_unit_picker"
            )

            // Swap Button Row
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(Color(0xFF2C2C2E))
                        .clickable { onSwapUnits() }
                        .padding(10.dp)
                        .testTag("swap_units_btn")
                ) {
                    Icon(
                        imageVector = Icons.Default.SwapVert,
                        contentDescription = "Swap Units",
                        tint = Color(0xFFFF9F0A)
                    )
                }
            }

            // "TO" Box
            UnitBox(
                title = "To",
                unit = toUnit,
                value = outputVal,
                availableUnits = categoryUnits,
                onUnitSelected = onToUnitSelected,
                isInput = false,
                testTagStr = "to_unit_picker"
            )
        }

        Spacer(modifier = Modifier.weight(1f))

        // Keypad for Unit Converter Entry
        UnitConverterKeypad(
            currentInput = inputVal,
            onDigit = { d ->
                if (inputVal == "0") onInputChanged(d) else onInputChanged(inputVal + d)
            },
            onDecimal = {
                if (!inputVal.contains(".")) onInputChanged("$inputVal.")
            },
            onBackspace = {
                if (inputVal.length > 1) onInputChanged(inputVal.dropLast(1)) else onInputChanged("0")
            },
            onClear = { onInputChanged("0") }
        )
    }
}

@Composable
fun UnitBox(
    title: String,
    unit: ConversionUnit,
    value: String,
    availableUnits: List<ConversionUnit>,
    onUnitSelected: (ConversionUnit) -> Unit,
    isInput: Boolean,
    testTagStr: String
) {
    var expanded by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxWidth()) {
        Text(text = title.uppercase(), color = Color(0xFF8E8E93), fontSize = 12.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(4.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Unit Dropdown Trigger
            Box {
                Surface(
                    onClick = { expanded = true },
                    shape = RoundedCornerShape(12.dp),
                    color = Color(0xFF2C2C2E),
                    modifier = Modifier.testTag(testTagStr)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${unit.name} (${unit.symbol})",
                            color = Color.White,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Medium
                        )
                        Text(
                            text = " ▾",
                            color = Color(0xFFFF9F0A),
                            fontSize = 14.sp
                        )
                    }
                }

                DropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false },
                    modifier = Modifier.background(Color(0xFF2C2C2E))
                ) {
                    availableUnits.forEach { u ->
                        DropdownMenuItem(
                            text = {
                                Text(
                                    text = "${u.name} (${u.symbol})",
                                    color = if (u == unit) Color(0xFFFF9F0A) else Color.White
                                )
                            },
                            onClick = {
                                onUnitSelected(u)
                                expanded = false
                            }
                        )
                    }
                }
            }

            // Value Text
            Text(
                text = value,
                color = if (isInput) Color.White else Color(0xFFFF9F0A),
                fontSize = if (value.length > 10) 20.sp else 28.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.End,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .weight(1f, fill = false)
                    .padding(start = 8.dp)
            )
        }
    }
}

@Composable
fun UnitConverterKeypad(
    currentInput: String,
    onDigit: (String) -> Unit,
    onDecimal: () -> Unit,
    onBackspace: () -> Unit,
    onClear: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            AppleButton("7", AppleButtonType.NUMBER, { onDigit("7") }, Modifier.weight(1f), fontSize = 22.sp)
            AppleButton("8", AppleButtonType.NUMBER, { onDigit("8") }, Modifier.weight(1f), fontSize = 22.sp)
            AppleButton("9", AppleButtonType.NUMBER, { onDigit("9") }, Modifier.weight(1f), fontSize = 22.sp)
            AppleButton("C", AppleButtonType.FUNCTION, onClear, Modifier.weight(1f), fontSize = 20.sp)
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            AppleButton("4", AppleButtonType.NUMBER, { onDigit("4") }, Modifier.weight(1f), fontSize = 22.sp)
            AppleButton("5", AppleButtonType.NUMBER, { onDigit("5") }, Modifier.weight(1f), fontSize = 22.sp)
            AppleButton("6", AppleButtonType.NUMBER, { onDigit("6") }, Modifier.weight(1f), fontSize = 22.sp)
            AppleButton("⌫", AppleButtonType.FUNCTION, onBackspace, Modifier.weight(1f), fontSize = 20.sp)
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            AppleButton("1", AppleButtonType.NUMBER, { onDigit("1") }, Modifier.weight(1f), fontSize = 22.sp)
            AppleButton("2", AppleButtonType.NUMBER, { onDigit("2") }, Modifier.weight(1f), fontSize = 22.sp)
            AppleButton("3", AppleButtonType.NUMBER, { onDigit("3") }, Modifier.weight(1f), fontSize = 22.sp)
            AppleButton(".", AppleButtonType.NUMBER, onDecimal, Modifier.weight(1f), fontSize = 22.sp)
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            AppleButton("0", AppleButtonType.NUMBER, { onDigit("0") }, Modifier.weight(2.05f), aspectRatioVal = 2.1f, fontSize = 22.sp)
            AppleButton("00", AppleButtonType.NUMBER, { onDigit("00") }, Modifier.weight(1f), fontSize = 20.sp)
            AppleButton(".", AppleButtonType.NUMBER, onDecimal, Modifier.weight(1f), fontSize = 22.sp)
        }
    }
}
