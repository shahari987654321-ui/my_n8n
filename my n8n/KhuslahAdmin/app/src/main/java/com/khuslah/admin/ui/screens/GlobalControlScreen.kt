package com.khuslah.admin.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.DeleteSweep
import androidx.compose.material.icons.outlined.WifiOff
import androidx.compose.material.icons.outlined.WifiTethering
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.khuslah.admin.ui.components.*
import com.khuslah.admin.ui.theme.*
import com.khuslah.admin.viewmodel.GlobalControlViewModel
import kotlinx.coroutines.delay

@Composable
fun GlobalControlScreen(
    viewModel: GlobalControlViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val scrollState = rememberScrollState()

    // Auto-clear feedback after 4 seconds
    LaunchedEffect(uiState.feedbackMessage) {
        if (uiState.feedbackMessage != null) {
            delay(4_000)
            viewModel.clearFeedback()
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(MatteBlack)) {

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(horizontal = 16.dp)
                .padding(bottom = 100.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Spacer(Modifier.height(8.dp))

            // ── Top Header ────────────────────────────────────────────────
            ScreenHeader(
                title    = "التحكم العام",
                subtitle = "لوحة إدارة Nova Admin",
            )

            // ── Feedback Banner ───────────────────────────────────────────
            AnimatedVisibility(
                visible = uiState.feedbackMessage != null,
                enter   = slideInVertically(initialOffsetY = { -it }) + fadeIn(),
                exit    = slideOutVertically(targetOffsetY = { -it }) + fadeOut(),
            ) {
                uiState.feedbackMessage?.let {
                    FeedbackBanner(message = it, isError = uiState.isError)
                }
            }

            // ── Master Switch Card ────────────────────────────────────────
            MasterSwitchCard(
                isPaused  = uiState.isPaused,
                isLoading = uiState.isLoading,
                onToggle  = { viewModel.toggleGlobalPause(uiState.isPaused) },
            )

            // ── Danger Zone Card ──────────────────────────────────────────
            DangerZoneCard(
                isLoading = uiState.isLoading,
                onWipeAll = { viewModel.showResetConfirmDialog() },
            )

            // ── Global Directives Card ────────────────────────────────────
            GlobalDirectivesCard(
                directives = uiState.globalDirectives,
                isLoading  = uiState.isLoading,
                onAddClick = { viewModel.showAddDirectiveDialog() },
                onClearAll = { viewModel.clearAllDirectives() },
            )
        }

        // ── FAB ───────────────────────────────────────────────────────────
        FloatingActionButton(
            onClick           = { viewModel.showAddDirectiveDialog() },
            containerColor    = MatteGold,
            contentColor      = MatteBlack,
            shape             = CircleShape,
            modifier          = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 20.dp, bottom = 20.dp),
        ) {
            Icon(Icons.Filled.Add, contentDescription = "إضافة توجيه عالمي", modifier = Modifier.size(28.dp))
        }

        // ── Loading overlay ───────────────────────────────────────────────
        if (uiState.isLoading) {
            Box(
                modifier = Modifier.fillMaxSize().background(MatteBlack.copy(alpha = 0.55f)),
                contentAlignment = Alignment.Center,
            ) { GoldLoadingIndicator() }
        }
    }

    // ── Dialogs ───────────────────────────────────────────────────────────
    if (uiState.showAddDirectiveDialog) {
        SingleInputDialog(
            title       = "إضافة توجيه عالمي",
            label       = "نص التوجيه",
            confirmText = "إضافة",
            placeholder = "اكتب التوجيه هنا...",
            multiline   = true,
            onConfirm   = viewModel::addGlobalDirective,
            onDismiss   = viewModel::dismissAddDirectiveDialog,
        )
    }

    if (uiState.showResetConfirmDialog) {
        ConfirmDialog(
            title      = "⚠️ تحذير خطير",
            message    = "سيتم مسح ذاكرة جميع العملاء بشكل نهائي. هل أنت متأكد؟",
            confirmText= "نعم، امسح الكل",
            onConfirm  = viewModel::wipeAllMemory,
            onDismiss  = viewModel::dismissResetConfirmDialog,
        )
    }
}

// ── Sub-composables ───────────────────────────────────────────────────────

@Composable
private fun ScreenHeader(title: String, subtitle: String) {
    Column(modifier = Modifier.fillMaxWidth().padding(top = 16.dp)) {
        // Gold gradient line
        Box(
            modifier = Modifier
                .fillMaxWidth(0.35f)
                .height(3.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(
                    Brush.horizontalGradient(listOf(MatteGold, MatteGoldDim, Color.Transparent))
                )
        )
        Spacer(Modifier.height(10.dp))
        Text(
            text  = title,
            style = MaterialTheme.typography.displaySmall,
            color = PureWhite,
            fontWeight = FontWeight.Bold,
        )
        Text(
            text  = subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = LightGray,
        )
    }
}

@Composable
private fun MasterSwitchCard(
    isPaused:  Boolean,
    isLoading: Boolean,
    onToggle:  () -> Unit,
) {
    // Pulse animation when paused
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue  = 0.6f,
        targetValue   = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "pulseAlpha",
    )

    KhuslahCard(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text       = "حالة النظام",
                    color      = LightGray,
                    style      = MaterialTheme.typography.labelLarge,
                )
                Spacer(Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    // Status dot
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .alpha(if (isPaused) pulseAlpha else 1f)
                            .clip(CircleShape)
                            .background(if (isPaused) DangerRed else SuccessGreen)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text  = if (isPaused) "موقوف" else "يعمل",
                        color = if (isPaused) DangerRed else SuccessGreen,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                    )
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    text  = if (isPaused)
                        "البوت متوقف لجميع العملاء"
                    else
                        "البوت يعمل لجميع العملاء",
                    color = LightGray,
                    style = MaterialTheme.typography.bodySmall,
                )
            }

            Switch(
                checked  = !isPaused,
                onCheckedChange = { onToggle() },
                enabled  = !isLoading,
                thumbContent = {
                    Icon(
                        imageVector = if (isPaused) Icons.Outlined.WifiOff else Icons.Outlined.WifiTethering,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                    )
                },
                colors = SwitchDefaults.colors(
                    checkedThumbColor       = MatteBlack,
                    checkedTrackColor       = MatteGold,
                    checkedIconColor        = MatteGold,
                    uncheckedThumbColor     = PureWhite,
                    uncheckedTrackColor     = DimGray,
                    uncheckedIconColor      = DimGray,
                ),
            )
        }

        Spacer(Modifier.height(16.dp))
        HorizontalDivider(color = DimGray.copy(alpha = 0.4f))
        Spacer(Modifier.height(16.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            if (isPaused) {
                GoldButton(
                    text     = "تشغيل الكل ▶",
                    onClick  = onToggle,
                    modifier = Modifier.weight(1f),
                    enabled  = !isLoading,
                )
            } else {
                SecondaryOutlinedButton(
                    text     = "إيقاف الكل ⏸",
                    onClick  = onToggle,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun DangerZoneCard(isLoading: Boolean, onWipeAll: () -> Unit) {
    KhuslahCard(modifier = Modifier.fillMaxWidth()) {
        SectionHeader(title = "المنطقة الخطرة")
        Spacer(Modifier.height(14.dp))
        DangerOutlinedButton(
            text     = "مسح كل الذاكرة  🗑",
            onClick  = onWipeAll,
            icon     = Icons.Outlined.DeleteSweep,
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text  = "سيتم حذف سجل المحادثات لجميع العملاء بشكل نهائي.",
            color = DimGray,
            style = MaterialTheme.typography.bodySmall,
        )
    }
}

@Composable
private fun GlobalDirectivesCard(
    directives: List<String>,
    isLoading:  Boolean,
    onAddClick: () -> Unit,
    onClearAll: () -> Unit,
) {
    KhuslahCard(modifier = Modifier.fillMaxWidth()) {
        SectionHeader(
            title = "التوجيهات العالمية",
            trailingContent = {
                if (directives.isNotEmpty()) {
                    TextButton(onClick = onClearAll) {
                        Text("مسح الكل", color = DangerRed, style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
        )
        Spacer(Modifier.height(14.dp))

        if (directives.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(ElevatedSurface)
                    .padding(vertical = 24.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text      = "لا توجد توجيهات حالية",
                    color     = DimGray,
                    textAlign = TextAlign.Center,
                    style     = MaterialTheme.typography.bodyMedium,
                )
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                directives.forEach { directive ->
                    DirectiveChip(text = directive, modifier = Modifier.fillMaxWidth())
                }
            }
        }

        Spacer(Modifier.height(14.dp))
        GoldButton(
            text     = "إضافة توجيه +",
            onClick  = onAddClick,
            icon     = Icons.Filled.Add,
            modifier = Modifier.fillMaxWidth(),
            enabled  = !isLoading,
        )
    }
}
