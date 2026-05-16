package com.khuslah.admin.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.khuslah.admin.ui.components.*
import com.khuslah.admin.ui.theme.*
import com.khuslah.admin.viewmodel.CustomerDialog
import com.khuslah.admin.viewmodel.CustomerManagementViewModel
import kotlinx.coroutines.delay

@Composable
fun CustomerManagementScreen(
    viewModel: CustomerManagementViewModel = hiltViewModel(),
) {
    val uiState   by viewModel.uiState.collectAsStateWithLifecycle()
    val scrollState = rememberScrollState()

    // Auto-clear feedback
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
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Spacer(Modifier.height(8.dp))

            // ── Header ─────────────────────────────────────────────────────
            CustomerScreenHeader()

            // ── Feedback Banner ─────────────────────────────────────────────
            AnimatedVisibility(
                visible = uiState.feedbackMessage != null,
                enter   = slideInVertically(initialOffsetY = { -it }) + fadeIn(),
                exit    = slideOutVertically(targetOffsetY = { -it }) + fadeOut(),
            ) {
                uiState.feedbackMessage?.let {
                    FeedbackBanner(message = it, isError = uiState.isError)
                }
            }

            // ── Phone Search Card ───────────────────────────────────────────
            PhoneSearchCard(
                phone    = uiState.phoneInput,
                onChange = viewModel::onPhoneInputChanged,
            )

            // ── Quick Actions Grid ──────────────────────────────────────────
            val hasPhone = uiState.phoneInput.isNotBlank()
            QuickActionsCard(
                enabled    = hasPhone && !uiState.isLoading,
                onPause    = viewModel::pauseBot,
                onResume   = viewModel::resumeBot,
                onReset    = viewModel::resetMemory,
            )

            // ── Advanced Actions Card ───────────────────────────────────────
            AdvancedActionsCard(
                enabled          = hasPhone && !uiState.isLoading,
                onDirectReply    = viewModel::showDirectReplyDialog,
                onDirective      = viewModel::showDirectiveDialog,
                onAddAgreement   = viewModel::showAddAgreementDialog,
            )

            if (uiState.isLoading) {
                Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    GoldLoadingIndicator(modifier = Modifier.padding(8.dp))
                }
            }
        }
    }

    // ── Dialogs ───────────────────────────────────────────────────────────
    when (uiState.activeDialog) {
        CustomerDialog.DirectReply -> SingleInputDialog(
            title       = "رد مباشر",
            label       = "نص الرسالة",
            confirmText = "إرسال",
            multiline   = true,
            placeholder = "اكتب رسالتك للعميل هنا...",
            onConfirm   = viewModel::sendDirectReply,
            onDismiss   = viewModel::dismissDialog,
        )
        is CustomerDialog.Directive -> DirectiveDialog(
            onConfirm = viewModel::sendDirective,
            onDismiss = viewModel::dismissDialog,
        )
        CustomerDialog.AddAgreement -> SingleInputDialog(
            title       = "إضافة اتفاق",
            label       = "نص الاتفاق",
            confirmText = "حفظ",
            multiline   = true,
            placeholder = "سجّل الاتفاق الدائم مع العميل...",
            onConfirm   = viewModel::addAgreement,
            onDismiss   = viewModel::dismissDialog,
        )
        CustomerDialog.None -> Unit
    }
}

// ── Sub-composables ───────────────────────────────────────────────────────

@Composable
private fun CustomerScreenHeader() {
    Column(modifier = Modifier.fillMaxWidth().padding(top = 16.dp)) {
        Text(
            text  = "إدارة العملاء",
            style = MaterialTheme.typography.displaySmall,
            color = PureWhite,
            fontWeight = FontWeight.Bold,
        )
        Text(
            text  = "تحكم في عميل محدد عبر رقم الواتساب",
            style = MaterialTheme.typography.bodyMedium,
            color = LightGray,
        )
    }
}

@Composable
private fun PhoneSearchCard(phone: String, onChange: (String) -> Unit) {
    KhuslahCard(modifier = Modifier.fillMaxWidth()) {
        SectionHeader(title = "رقم الواتساب")
        Spacer(Modifier.height(14.dp))
        OutlinedTextField(
            value         = phone,
            onValueChange = onChange,
            label         = { Text("رقم الهاتف", color = LightGray) },
            placeholder   = { Text("مثال: 9677XXXXXXXX", color = DimGray) },
            leadingIcon   = {
                Icon(Icons.Filled.Phone, contentDescription = null, tint = MatteGold)
            },
            modifier      = Modifier.fillMaxWidth(),
            shape         = RoundedCornerShape(12.dp),
            singleLine    = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor        = PureWhite,
                unfocusedTextColor      = PureWhite,
                focusedContainerColor   = ElevatedSurface,
                unfocusedContainerColor = ElevatedSurface,
                cursorColor             = MatteGold,
                focusedBorderColor      = MatteGold,
                unfocusedBorderColor    = DimGray,
                focusedLabelColor       = MatteGold,
            ),
        )

        if (phone.isNotBlank()) {
            Spacer(Modifier.height(10.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.CheckCircle, contentDescription = null,
                    tint = MatteGold, modifier = Modifier.size(14.dp))
                Spacer(Modifier.width(6.dp))
                Text(
                    text  = "العميل: +$phone",
                    color = MatteGold,
                    style = MaterialTheme.typography.labelMedium,
                )
            }
        }
    }
}

@Composable
private fun QuickActionsCard(
    enabled:  Boolean,
    onPause:  () -> Unit,
    onResume: () -> Unit,
    onReset:  () -> Unit,
) {
    KhuslahCard(modifier = Modifier.fillMaxWidth()) {
        SectionHeader(title = "إجراءات سريعة")
        Spacer(Modifier.height(14.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            // Pause
            QuickActionButton(
                label    = "إيقاف",
                subLabel = "Pause",
                icon     = Icons.Filled.PauseCircle,
                iconTint = WarningAmber,
                onClick  = onPause,
                enabled  = enabled,
                modifier = Modifier.weight(1f),
            )
            // Resume
            QuickActionButton(
                label    = "تشغيل",
                subLabel = "Resume",
                icon     = Icons.Filled.PlayCircle,
                iconTint = SuccessGreen,
                onClick  = onResume,
                enabled  = enabled,
                modifier = Modifier.weight(1f),
            )
            // Reset
            QuickActionButton(
                label    = "تصفير",
                subLabel = "Reset",
                icon     = Icons.Filled.RestartAlt,
                iconTint = DangerRed,
                onClick  = onReset,
                enabled  = enabled,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun QuickActionButton(
    label:    String,
    subLabel: String,
    icon:     ImageVector,
    iconTint: androidx.compose.ui.graphics.Color,
    onClick:  () -> Unit,
    enabled:  Boolean,
    modifier: Modifier = Modifier,
) {
    OutlinedButton(
        onClick  = onClick,
        enabled  = enabled,
        modifier = modifier.height(80.dp),
        shape    = RoundedCornerShape(14.dp),
        border   = androidx.compose.foundation.BorderStroke(
            width = 1.dp,
            color = if (enabled) iconTint.copy(alpha = 0.5f) else DimGray.copy(alpha = 0.3f),
        ),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor         = iconTint.copy(alpha = 0.08f),
            contentColor           = iconTint,
            disabledContainerColor = ElevatedSurface.copy(alpha = 0.3f),
            disabledContentColor   = DimGray,
        ),
        contentPadding = PaddingValues(6.dp),
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Icon(icon, contentDescription = label, modifier = Modifier.size(28.dp))
            Spacer(Modifier.height(4.dp))
            Text(label,    fontWeight = FontWeight.Bold,   fontSize = 12.sp)
            Text(subLabel, fontWeight = FontWeight.Normal, fontSize = 10.sp,
                color = if (enabled) iconTint.copy(alpha = 0.7f) else DimGray)
        }
    }
}

@Composable
private fun AdvancedActionsCard(
    enabled:        Boolean,
    onDirectReply:  () -> Unit,
    onDirective:    () -> Unit,
    onAddAgreement: () -> Unit,
) {
    KhuslahCard(modifier = Modifier.fillMaxWidth()) {
        SectionHeader(title = "إجراءات متقدمة")
        Spacer(Modifier.height(14.dp))
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {

            AdvancedActionRow(
                icon        = Icons.Outlined.QuestionAnswer,
                title       = "رد مباشر",
                subtitle    = "Direct Reply",
                accentColor = MatteGold,
                onClick     = onDirectReply,
                enabled     = enabled,
            )

            HorizontalDivider(color = DimGray.copy(alpha = 0.25f))

            AdvancedActionRow(
                icon        = Icons.Outlined.Flag,
                title       = "توجيه سيادي",
                subtitle    = "Sovereign Directive",
                accentColor = WarningAmber,
                onClick     = onDirective,
                enabled     = enabled,
            )

            HorizontalDivider(color = DimGray.copy(alpha = 0.25f))

            AdvancedActionRow(
                icon        = Icons.Outlined.Handshake,
                title       = "إضافة اتفاق",
                subtitle    = "Add Agreement",
                accentColor = SuccessGreen,
                onClick     = onAddAgreement,
                enabled     = enabled,
            )
        }
    }
}

@Composable
private fun AdvancedActionRow(
    icon:        ImageVector,
    title:       String,
    subtitle:    String,
    accentColor: androidx.compose.ui.graphics.Color,
    onClick:     () -> Unit,
    enabled:     Boolean,
) {
    Surface(
        onClick  = onClick,
        enabled  = enabled,
        shape    = RoundedCornerShape(12.dp),
        color    = androidx.compose.ui.graphics.Color.Transparent,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp, horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // Accent icon box
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(accentColor.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint     = if (enabled) accentColor else DimGray,
                    modifier = Modifier.size(22.dp),
                )
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text  = title,
                    color = if (enabled) PureWhite else DimGray,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.SemiBold,
                )
                Text(
                    text  = subtitle,
                    color = LightGray.copy(alpha = if (enabled) 0.7f else 0.4f),
                    style = MaterialTheme.typography.labelSmall,
                )
            }

            Icon(
                imageVector = Icons.Filled.ChevronRight,
                contentDescription = null,
                tint     = if (enabled) DimGray else DimGray.copy(alpha = 0.4f),
                modifier = Modifier.size(20.dp),
            )
        }
    }
}
