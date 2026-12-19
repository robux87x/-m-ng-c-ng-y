package com.example.ui.components

import android.graphics.Color as AndroidColor
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.WidgetColorUtils

/**
 * Interactive 24-bit RGB (16.7 million colors) HSV color picker with 2D Saturation/Value square,
 * full-spectrum Hue slider, two-way synced HEX input, and live widget readability preview.
 */
@Composable
fun ColorPickerDialog(
    initialColorArgb: Int,
    onDismiss: () -> Unit,
    onColorSelected: (Int) -> Unit
) {
    val initialHsv = remember(initialColorArgb) {
        FloatArray(3).also { AndroidColor.colorToHSV(initialColorArgb, it) }
    }
    var hue by remember { mutableFloatStateOf(initialHsv[0]) }
    var saturation by remember { mutableFloatStateOf(initialHsv[1]) }
    var value by remember { mutableFloatStateOf(initialHsv[2]) }
    var hexInput by remember { mutableStateOf(WidgetColorUtils.formatHexRgb(initialColorArgb)) }
    var hexError by remember { mutableStateOf(false) }

    val selectedArgb = remember(hue, saturation, value) {
        AndroidColor.HSVToColor(floatArrayOf(hue, saturation, value))
    }
    val gradientEndArgb = remember(selectedArgb) {
        WidgetColorUtils.deriveGradientEnd(selectedArgb)
    }
    val isLight = remember(selectedArgb) {
        WidgetColorUtils.isLightColor(selectedArgb)
    }

    fun updateFromHsv(newH: Float, newS: Float, newV: Float) {
        hue = newH.coerceIn(0f, 360f)
        saturation = newS.coerceIn(0f, 1f)
        value = newV.coerceIn(0f, 1f)
        val argb = AndroidColor.HSVToColor(floatArrayOf(hue, saturation, value))
        hexInput = WidgetColorUtils.formatHexRgb(argb)
        hexError = false
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Chọn trong 16 triệu màu",
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Live gradient preview banner showing automatic text contrast
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(58.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(
                            Brush.horizontalGradient(
                                listOf(Color(selectedArgb), Color(gradientEndArgb))
                            )
                        )
                        .border(
                            1.dp,
                            if (isLight) Color(0x28000000) else Color(0x33FFFFFF),
                            RoundedCornerShape(16.dp)
                        )
                        .padding(horizontal = 16.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = WidgetColorUtils.formatHexRgb(selectedArgb),
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold
                                ),
                                color = if (isLight) Color(0xFF1F1A17) else Color.White
                            )
                            Text(
                                text = if (isLight) "Tự dùng chữ tối dễ đọc" else "Tự dùng chữ trắng nổi bật",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isLight) Color(0xCC1F1A17) else Color(0xE0FFFFFF)
                            )
                        }
                        Text(
                            text = "14",
                            style = MaterialTheme.typography.headlineMedium.copy(
                                fontWeight = FontWeight.ExtraBold
                            ),
                            color = if (isLight) Color(0xFF1F1A17) else Color.White
                        )
                    }
                }

                // 2D Saturation / Value gradient square
                SaturationValuePanel(
                    hue = hue,
                    saturation = saturation,
                    value = value,
                    onChange = { s, v -> updateFromHsv(hue, s, v) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(190.dp)
                )

                // Full-spectrum Hue slider bar (0..360 deg)
                HueSpectrumBar(
                    hue = hue,
                    onHueChange = { h -> updateFromHsv(h, saturation, value) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(34.dp)
                )

                // Two-way HEX code input
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(Color(selectedArgb))
                            .border(
                                1.5.dp,
                                MaterialTheme.colorScheme.outline,
                                CircleShape
                            )
                    )
                    OutlinedTextField(
                        value = hexInput,
                        onValueChange = { raw ->
                            val filtered = raw.uppercase().take(7)
                            hexInput = filtered
                            val parsed = WidgetColorUtils.parseHexRgb(filtered)
                            if (parsed != null) {
                                val hsv = FloatArray(3)
                                AndroidColor.colorToHSV(parsed, hsv)
                                hue = hsv[0]
                                saturation = hsv[1]
                                value = hsv[2]
                                hexError = false
                            } else {
                                hexError = filtered.isNotEmpty()
                            }
                        },
                        label = { Text("Mã màu HEX") },
                        placeholder = { Text("#D95338") },
                        singleLine = true,
                        isError = hexError,
                        keyboardOptions = KeyboardOptions(
                            capitalization = KeyboardCapitalization.Characters
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("color_picker_hex_input")
                    )
                }

                // RGB channel summary
                Text(
                    text = "RGB: ${AndroidColor.red(selectedArgb)} • ${AndroidColor.green(selectedArgb)} • ${AndroidColor.blue(selectedArgb)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onColorSelected(selectedArgb) },
                modifier = Modifier.testTag("color_picker_confirm_button")
            ) {
                Text("Áp dụng màu")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.action_cancel))
            }
        }
    )
}

@Composable
private fun SaturationValuePanel(
    hue: Float,
    saturation: Float,
    value: Float,
    onChange: (Float, Float) -> Unit,
    modifier: Modifier = Modifier
) {
    val hueColor = remember(hue) {
        Color(AndroidColor.HSVToColor(floatArrayOf(hue, 1f, 1f)))
    }

    Canvas(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .pointerInput(hue) {
                detectTapGestures { offset ->
                    val s = (offset.x / size.width.toFloat()).coerceIn(0f, 1f)
                    val v = (1f - offset.y / size.height.toFloat()).coerceIn(0f, 1f)
                    onChange(s, v)
                }
            }
            .pointerInput(hue) {
                detectDragGestures { change, _ ->
                    change.consume()
                    val s = (change.position.x / size.width.toFloat()).coerceIn(0f, 1f)
                    val v = (1f - change.position.y / size.height.toFloat()).coerceIn(0f, 1f)
                    onChange(s, v)
                }
            }
            .testTag("color_picker_sv_panel")
    ) {
        val radius = CornerRadius(16.dp.toPx(), 16.dp.toPx())
        // Base horizontal white -> pure hue gradient (Saturation)
        drawRoundRect(
            brush = Brush.horizontalGradient(listOf(Color.White, hueColor)),
            cornerRadius = radius
        )
        // Overlay vertical transparent -> black gradient (Value)
        drawRoundRect(
            brush = Brush.verticalGradient(listOf(Color.Transparent, Color.Black)),
            cornerRadius = radius
        )

        val thumbX = (saturation * size.width).coerceIn(0f, size.width)
        val thumbY = ((1f - value) * size.height).coerceIn(0f, size.height)
        val thumbCenter = Offset(thumbX, thumbY)

        drawCircle(
            color = Color(0xAA000000),
            radius = 12.dp.toPx(),
            center = thumbCenter,
            style = Stroke(width = 2.dp.toPx())
        )
        drawCircle(
            color = Color.White,
            radius = 10.dp.toPx(),
            center = thumbCenter,
            style = Stroke(width = 2.5.dp.toPx())
        )
    }
}

@Composable
private fun HueSpectrumBar(
    hue: Float,
    onHueChange: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    val spectrumColors = remember {
        listOf(
            Color(0xFFFF0000),
            Color(0xFFFFFF00),
            Color(0xFF00FF00),
            Color(0xFF00FFFF),
            Color(0xFF0000FF),
            Color(0xFFFF00FF),
            Color(0xFFFF0000)
        )
    }

    Canvas(
        modifier = modifier
            .clip(RoundedCornerShape(100.dp))
            .pointerInput(Unit) {
                detectTapGestures { offset ->
                    val h = ((offset.x / size.width.toFloat()) * 360f).coerceIn(0f, 360f)
                    onHueChange(h)
                }
            }
            .pointerInput(Unit) {
                detectDragGestures { change, _ ->
                    change.consume()
                    val h = ((change.position.x / size.width.toFloat()) * 360f).coerceIn(0f, 360f)
                    onHueChange(h)
                }
            }
            .testTag("color_picker_hue_bar")
    ) {
        drawRoundRect(
            brush = Brush.horizontalGradient(spectrumColors),
            cornerRadius = CornerRadius(size.height / 2f, size.height / 2f)
        )

        val x = ((hue / 360f) * size.width).coerceIn(10.dp.toPx(), size.width - 10.dp.toPx())
        val center = Offset(x, size.height / 2f)
        drawCircle(
            color = Color(AndroidColor.HSVToColor(floatArrayOf(hue, 1f, 1f))),
            radius = 11.dp.toPx(),
            center = center
        )
        drawCircle(
            color = Color.White,
            radius = 11.dp.toPx(),
            center = center,
            style = Stroke(width = 3.dp.toPx())
        )
    }
}
