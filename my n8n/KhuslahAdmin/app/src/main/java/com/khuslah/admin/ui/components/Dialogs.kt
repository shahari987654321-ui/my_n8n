package com.khuslah.admin.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.khuslah.admin.ui.theme.*

// ── Shared styled TextField ───────────────────────────────────────────────
@Composable
fun KhuslahTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    minLines: Int = 1,
    maxLines: Int = 5,
    keyboardType: KeyboardType = KeyboardType.Text,
    placeholder: String = "",
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label, color = LightGray) },
        placeholder = if (placeholder.isNotBlank()) ({ Text(placeholder, color = DimGray) }) else null,
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        minLines = minLines,
        maxLines = maxLines,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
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
}

// ── Generic input dialog ──────────────────────────────────────────────────
@Composable
fun SingleInputDialog(
    title: String,
    label: String,
    confirmText: String = "إرسال",
    placeholder: String = "",
    multiline: Boolean = false,
    keyboardType: KeyboardType = KeyboardType.Text,
    onConfirm: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    var text by remember { mutableStateOf("") }

    Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .clip(RoundedCornerShape(20.dp))
                .background(DarkSurface)
                .border(1.dp, DimGray, RoundedCornerShape(20.dp))
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text(title, style = MaterialTheme.typography.titleLarge, color = MatteGold, fontWeight = FontWeight.Bold)
            KhuslahTextField(
                value = text,
                onValueChange = { text = it },
                label = label,
                placeholder = placeholder,
                minLines = if (multiline) 3 else 1,
                maxLines = if (multiline) 6 else 1,
                keyboardType = keyboardType,
            )
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                SecondaryOutlinedButton("إلغاء", onClick = onDismiss, modifier = Modifier.weight(1f))
                GoldButton(confirmText, onClick = { onConfirm(text) }, modifier = Modifier.weight(1f))
            }
        }
    }
}

// ── Directive dialog (duration + text) ───────────────────────────────────
@Composable
fun DirectiveDialog(
    title: String = "توجيه سيادي",
    onConfirm: (text: String, duration: String) -> Unit,
    onDismiss: () -> Unit,
) {
    var directiveText by remember { mutableStateOf("") }
    var duration      by remember { mutableStateOf("") }

    Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .clip(RoundedCornerShape(20.dp))
                .background(DarkSurface)
                .border(1.dp, DimGray, RoundedCornerShape(20.dp))
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text(title, style = MaterialTheme.typography.titleLarge, color = MatteGold, fontWeight = FontWeight.Bold)
            KhuslahTextField(
                value = duration,
                onValueChange = { duration = it },
                label = "المدة (مثال: 2h أو 1d)",
                placeholder = "2h / 1d",
                keyboardType = KeyboardType.Text,
            )
            KhuslahTextField(
                value = directiveText,
                onValueChange = { directiveText = it },
                label = "نص التوجيه",
                minLines = 3,
                maxLines = 6,
            )
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                SecondaryOutlinedButton("إلغاء", onClick = onDismiss, modifier = Modifier.weight(1f))
                GoldButton("إرسال", onClick = { onConfirm(directiveText, duration) }, modifier = Modifier.weight(1f))
            }
        }
    }
}

// ── Confirm Dialog ────────────────────────────────────────────────────────
@Composable
fun ConfirmDialog(
    title: String,
    message: String,
    confirmText: String = "تأكيد",
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor   = DarkSurface,
        shape            = RoundedCornerShape(20.dp),
        title = {
            Text(title, color = DangerRed, fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.titleLarge)
        },
        text = {
            Text(message, color = LightGray, style = MaterialTheme.typography.bodyMedium)
        },
        confirmButton = {
            DangerOutlinedButton(confirmText, onClick = onConfirm)
        },
        dismissButton = {
            SecondaryOutlinedButton("إلغاء", onClick = onDismiss)
        },
    )
}
