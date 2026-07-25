package com.example.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.History
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun DisplayArea(
    expression: String,
    currentInput: String,
    liveResult: String,
    isDegreeMode: Boolean,
    onToggleDegreeMode: () -> Unit,
    onOpenHistory: () -> Unit,
    onBackspace: () -> Unit,
    historyCount: Int,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var totalDrag by remember { mutableFloatStateOf(0f) }

    // Dynamic auto-scaling font size based on input character length
    val inputFontSize = when {
        currentInput.length <= 6 -> 64.sp
        currentInput.length <= 9 -> 48.sp
        currentInput.length <= 12 -> 36.sp
        else -> 28.sp
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.End
    ) {
        // Top Toolbar Row: RAD/DEG Toggle + History Icon
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Angle Mode Pill (RAD/DEG)
            Surface(
                onClick = onToggleDegreeMode,
                shape = RoundedCornerShape(16.dp),
                color = Color(0xFF2C2C2E),
                modifier = Modifier.testTag("deg_rad_toggle")
            ) {
                Text(
                    text = if (isDegreeMode) "DEG" else "RAD",
                    color = Color(0xFFFF9F0A),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }

            // History Drawer Button
            IconButton(
                onClick = onOpenHistory,
                modifier = Modifier.testTag("history_button")
            ) {
                if (historyCount > 0) {
                    BadgedBox(
                        badge = {
                            Badge(containerColor = Color(0xFFFF9F0A)) {
                                Text(
                                    text = historyCount.toString(),
                                    color = Color.White,
                                    fontSize = 10.sp
                                )
                            }
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.History,
                            contentDescription = "Calculation History",
                            tint = Color.White
                        )
                    }
                } else {
                    Icon(
                        imageVector = Icons.Outlined.History,
                        contentDescription = "Calculation History",
                        tint = Color.White
                    )
                }
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        // Previous Expression Line
        Text(
            text = expression,
            color = Color(0xFF8E8E93),
            fontSize = 20.sp,
            fontWeight = FontWeight.Normal,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.End,
            modifier = Modifier.fillMaxWidth().testTag("expression_text")
        )

        Spacer(modifier = Modifier.height(4.dp))

        // Live Preview Result Line
        AnimatedVisibility(
            visible = liveResult.isNotEmpty(),
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            Text(
                text = "= $liveResult",
                color = Color(0xFFFF9F0A).copy(alpha = 0.85f),
                fontSize = 24.sp,
                fontWeight = FontWeight.Medium,
                textAlign = TextAlign.End,
                modifier = Modifier.fillMaxWidth()
            )
        }

        Spacer(modifier = Modifier.height(4.dp))

        // Main Display Value (With Swipe-to-Delete gesture & Long Press to Copy)
        Text(
            text = currentInput,
            color = Color.White,
            fontSize = inputFontSize,
            fontWeight = FontWeight.Light,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.End,
            lineHeight = inputFontSize,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("calculator_display")
                .pointerInput(Unit) {
                    detectHorizontalDragGestures(
                        onDragEnd = {
                            if (kotlin.math.abs(totalDrag) > 40) {
                                onBackspace()
                            }
                            totalDrag = 0f
                        },
                        onHorizontalDrag = { _, dragAmount ->
                            totalDrag += dragAmount
                        }
                    )
                }
                .clickable {
                    // Copy to clipboard
                    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                    val clip = ClipData.newPlainText("Calculator Result", currentInput)
                    clipboard.setPrimaryClip(clip)
                    Toast.makeText(context, "Copied to clipboard", Toast.LENGTH_SHORT).show()
                }
        )
    }
}
