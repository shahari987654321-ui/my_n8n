package com.khuslah.admin.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Backspace
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.offset
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.khuslah.admin.ui.theme.*
import com.khuslah.admin.viewmodel.PinViewModel

// ─────────────────────────────────────────────────────────────────────────────
// PIN Screen
// ─────────────────────────────────────────────────────────────────────────────

@Composable
fun PinScreen(
    onUnlocked: () -> Unit,
    viewModel: PinViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val haptic = LocalHapticFeedback.current

    // Navigate when unlocked
    LaunchedEffect(uiState.isUnlocked) {
        if (uiState.isUnlocked) onUnlocked()
    }

    // Shake animation on error
    val shakeOffset = remember { Animatable(0f) }
    LaunchedEffect(uiState.isError) {
        if (uiState.isError) {
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            // Shake sequence: right → left × 3 → settle
            for (i in 0 until 3) {
                shakeOffset.animateTo( 18f, animationSpec = tween(60, easing = LinearEasing))
                shakeOffset.animateTo(-18f, animationSpec = tween(60, easing = LinearEasing))
            }
            shakeOffset.animateTo(0f, animationSpec = tween(60))
            viewModel.onErrorAnimationFinished()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MatteBlack),
        contentAlignment = Alignment.Center,
    ) {
        // Subtle radial background glow
        Box(
            modifier = Modifier
                .size(420.dp)
                .align(Alignment.Center)
                .clip(CircleShape)
                .background(
                    Brush.radialGradient(
                        colors = listOf(MatteGold.copy(alpha = 0.06f), Color.Transparent),
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(0.dp),
        ) {

            // ── App Logo ──────────────────────────────────────────────────────
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(MatteGoldAlpha)
                    .border(1.5.dp, MatteGold.copy(alpha = 0.5f), RoundedCornerShape(20.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Filled.Lock,
                    contentDescription = "Lock",
                    tint     = MatteGold,
                    modifier = Modifier.size(36.dp),
                )
            }

            Spacer(Modifier.height(20.dp))

            // ── Title ─────────────────────────────────────────────────────────
            Text(
                text       = "Nova Admin",
                color      = MatteGold,
                fontWeight = FontWeight.Bold,
                fontSize   = 28.sp,
                letterSpacing = 1.sp,
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text  = "أدخل رمز PIN للمتابعة",
                color = LightGray,
                style = MaterialTheme.typography.bodyMedium,
            )

            Spacer(Modifier.height(40.dp))

            // ── PIN Dot Indicators ────────────────────────────────────────────
            Row(
                modifier             = Modifier.offset(x = shakeOffset.value.dp),
                horizontalArrangement = Arrangement.spacedBy(18.dp),
                verticalAlignment    = Alignment.CenterVertically,
            ) {
                repeat(4) { index ->
                    PinDot(
                        filled  = index < uiState.enteredDigits.length,
                        isError = uiState.isError,
                    )
                }
            }

            if (uiState.isError) {
                Spacer(Modifier.height(10.dp))
                Text(
                    text  = "رمز PIN غير صحيح",
                    color = DangerRed,
                    style = MaterialTheme.typography.labelMedium,
                )
            }

            Spacer(Modifier.height(48.dp))

            // ── Number Pad ────────────────────────────────────────────────────
            PinKeypad(
                onDigit     = { digit ->
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    viewModel.onDigitEntered(digit)
                },
                onBackspace = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    viewModel.onBackspace()
                },
            )
        }
    }
}

// ── PIN Dot ───────────────────────────────────────────────────────────────────

@Composable
private fun PinDot(filled: Boolean, isError: Boolean) {
    val scale by animateFloatAsState(
        targetValue   = if (filled) 1f else 0.6f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label         = "dotScale",
    )
    val color = when {
        isError -> DangerRed
        filled  -> MatteGold
        else    -> DimGray
    }
    Box(
        modifier = Modifier
            .size(18.dp)
            .scale(scale)
            .clip(CircleShape)
            .background(color)
            .let {
                if (!filled) it.border(2.dp, DimGray, CircleShape) else it
            }
    )
}

// ── Number Pad ────────────────────────────────────────────────────────────────

private val keypadLayout = listOf(
    listOf('1', '2', '3'),
    listOf('4', '5', '6'),
    listOf('7', '8', '9'),
)

@Composable
private fun PinKeypad(
    onDigit:     (Char) -> Unit,
    onBackspace: () -> Unit,
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        // Rows 1–3
        keypadLayout.forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(24.dp)) {
                row.forEach { digit ->
                    PinKey(label = digit.toString(), onClick = { onDigit(digit) })
                }
            }
        }

        // Bottom row: empty | 0 | backspace
        Row(
            horizontalArrangement = Arrangement.spacedBy(24.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // Empty spacer key (same size, invisible)
            Spacer(Modifier.size(72.dp))

            PinKey(label = "0", onClick = { onDigit('0') })

            // Backspace key
            Surface(
                onClick      = onBackspace,
                shape        = CircleShape,
                color        = Color.Transparent,
                modifier     = Modifier.size(72.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Filled.Backspace,
                        contentDescription = "حذف",
                        tint     = LightGray,
                        modifier = Modifier.size(26.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun PinKey(label: String, onClick: () -> Unit) {
    val interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val scale by animateFloatAsState(
        targetValue   = if (isPressed) 0.88f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessHigh),
        label         = "keyScale",
    )

    Surface(
        onClick           = onClick,
        shape             = CircleShape,
        color             = if (isPressed) MatteGoldAlpha else ElevatedSurface,
        modifier          = Modifier
            .size(72.dp)
            .scale(scale)
            .border(
                width = 1.dp,
                color = if (isPressed) MatteGold.copy(alpha = 0.6f) else DimGray.copy(alpha = 0.4f),
                shape = CircleShape,
            ),
        interactionSource = interactionSource,
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text       = label,
                color      = PureWhite,
                fontSize   = 24.sp,
                fontWeight = FontWeight.Medium,
                textAlign  = TextAlign.Center,
            )
        }
    }
}
