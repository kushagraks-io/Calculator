package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

enum class AppleButtonType {
    NUMBER,     // #333333
    OPERATOR,   // #FF9F0A
    FUNCTION,   // #A5A5A5
    SCIENTIFIC  // #2C2C2E
}

@Composable
fun AppleButton(
    text: String,
    type: AppleButtonType,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isActiveOperator: Boolean = false,
    fontSize: TextUnit = 28.sp,
    aspectRatioVal: Float? = 1.0f,
    testTagStr: String = ""
) {
    val haptic = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.92f else 1.0f,
        animationSpec = tween(durationMillis = 80),
        label = "buttonScale"
    )

    // Apple Calculator Color Tokens
    val backgroundColor = when {
        isActiveOperator -> Color.White
        type == AppleButtonType.OPERATOR -> Color(0xFFFF9F0A)
        type == AppleButtonType.FUNCTION -> Color(0xFFA5A5A5)
        type == AppleButtonType.NUMBER -> Color(0xFF333333)
        type == AppleButtonType.SCIENTIFIC -> Color(0xFF2C2C2E)
        else -> Color(0xFF333333)
    }

    val textColor = when {
        isActiveOperator -> Color(0xFFFF9F0A)
        type == AppleButtonType.FUNCTION -> Color.Black
        else -> Color.White
    }

    Box(
        modifier = modifier
            .scale(scale)
            .let {
                if (aspectRatioVal != null && aspectRatioVal > 0f) {
                    it.aspectRatio(aspectRatioVal)
                } else {
                    it
                }
            }
            .clip(RoundedCornerShape(50))
            .background(backgroundColor)
            .clickable(
                interactionSource = interactionSource,
                indication = null
            ) {
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                onClick()
            }
            .let { if (testTagStr.isNotEmpty()) it.testTag(testTagStr) else it },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = textColor,
            fontSize = fontSize,
            fontWeight = if (type == AppleButtonType.FUNCTION) FontWeight.Medium else FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Clip
        )
    }
}
