package com.shaur.aiscreenshotcompanion.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.TextButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.LocalClipboardManager
import com.shaur.aiscreenshotcompanion.ui.theme.GlassAccent
import com.shaur.aiscreenshotcompanion.ui.theme.GlassBorder
import com.shaur.aiscreenshotcompanion.ui.theme.GlassOnSurface
import com.shaur.aiscreenshotcompanion.ui.theme.GlassOnSurfaceSecondary
import com.shaur.aiscreenshotcompanion.ui.theme.GlassOnSurfaceTertiary
import com.shaur.aiscreenshotcompanion.ui.theme.GlassPane
import kotlinx.coroutines.launch

@Composable
fun OcrTextScreen(
    text: String,
    status: String,
    error: String?,
    onRetry: () -> Unit,
    onShareSelected: (String) -> Unit,
    showMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var value by remember(text) { mutableStateOf(TextFieldValue(text)) }
    val clipboard = LocalClipboardManager.current
    val scope = rememberCoroutineScope()
    val selectedText = remember(value.selection, text) {
        val start = minOf(value.selection.start, value.selection.end)
        val end = maxOf(value.selection.start, value.selection.end)
        if (start == end) "" else text.substring(start.coerceIn(0, text.length), end.coerceIn(0, text.length))
    }

    Column(modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 12.dp)) {
        when {
            status == "PENDING" || status == "PROCESSING" -> OcrStatusCard(
                title = "Text is being prepared",
                detail = "Sift is reading this screenshot on your device."
            )
            status == "FAILED" -> OcrStatusCard(
                title = "Text could not be read",
                detail = error?.takeIf(String::isNotBlank) ?: "The screenshot may be unavailable or too difficult to read.",
                action = { OutlinedButton(onClick = onRetry) { Text("Retry OCR") } }
            )
            text.isBlank() -> OcrStatusCard(
                title = "No text found",
                detail = "Sift did not recognize text in this screenshot. You can try OCR again.",
                action = { OutlinedButton(onClick = onRetry) { Text("Retry OCR") } }
            )
            else -> {
                Text(
                    "Select the words you need. Copy stays disabled until text is selected.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = GlassOnSurfaceSecondary
                )
                Spacer(Modifier.height(12.dp))

                /* ── Recognized text ── */
                Box(
                    Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .background(GlassPane, RoundedCornerShape(16.dp))
                        .border(BorderStroke(1.dp, GlassBorder), RoundedCornerShape(16.dp))
                        .padding(16.dp)
                ) {
                    BasicTextField(
                        value = value,
                        onValueChange = { newValue -> if (newValue.text == text) value = newValue },
                        readOnly = true,
                        textStyle = TextStyle(
                            color = GlassOnSurface,
                            fontSize = MaterialTheme.typography.bodyLarge.fontSize,
                            lineHeight = MaterialTheme.typography.bodyLarge.lineHeight,
                            fontFamily = FontFamily.Default
                        ),
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState()),
                        decorationBox = { innerTextField ->
                            if (text.isEmpty()) Text("No recognized text", color = GlassOnSurfaceTertiary)
                            innerTextField()
                        }
                    )
                }

                Spacer(Modifier.height(12.dp))

                /* ── Action row ── */
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = {
                        value = value.copy(selection = TextRange(0, text.length))
                    }) {
                        Text("Select all", color = GlassAccent)
                    }
                    OutlinedButton(
                        onClick = { onShareSelected(selectedText) },
                        enabled = selectedText.isNotEmpty()
                    ) {
                        Text("Share")
                    }
                    Button(
                        onClick = {
                            clipboard.setText(AnnotatedString(selectedText))
                            scope.launch { showMessage("Selected text copied") }
                        },
                        enabled = selectedText.isNotEmpty()
                    ) {
                        Text("Copy selected")
                    }
                }
            }
        }
    }
}

@Composable
private fun OcrStatusCard(
    title: String,
    detail: String,
    action: (@Composable () -> Unit)? = null
) {
    Column(
        Modifier
            .fillMaxWidth()
            .padding(vertical = 24.dp)
            .background(GlassPane, RoundedCornerShape(16.dp))
            .border(BorderStroke(1.dp, GlassBorder), RoundedCornerShape(16.dp))
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(title, style = MaterialTheme.typography.titleLarge, color = GlassOnSurface)
        Spacer(Modifier.height(8.dp))
        Text(
            detail,
            style = MaterialTheme.typography.bodyMedium,
            color = GlassOnSurfaceSecondary,
            maxLines = 5,
            overflow = TextOverflow.Ellipsis
        )
        if (action != null) {
            Spacer(Modifier.height(16.dp))
            action()
        }
    }
}
