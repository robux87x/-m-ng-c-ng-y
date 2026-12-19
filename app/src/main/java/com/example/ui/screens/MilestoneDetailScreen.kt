package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Autorenew
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Notes
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.DateUtils
import com.example.data.model.Milestone
import com.example.ui.components.WidgetPreviewSmall
import com.example.ui.components.WidgetPreviewWide
import com.example.ui.components.rememberWidgetPhotoBitmap
import com.example.widget.WidgetSizeStyle

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MilestoneDetailScreen(
    milestone: Milestone,
    todayEpochDay: Long,
    pinnedCount: Int,
    snackbarHostState: SnackbarHostState,
    onBack: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onPinWidget: (WidgetSizeStyle) -> Unit
) {
    BackHandler(onBack = onBack)

    var selectedWidgetStyle by remember { mutableStateOf(WidgetSizeStyle.SMALL_2X2) }
    var showDeleteConfirm by remember { mutableStateOf(false) }

    val daysLeft = milestone.daysRemaining(todayEpochDay)
    val effectiveTarget = milestone.effectiveTargetEpochDay(todayEpochDay)
    val progress = milestone.progress(todayEpochDay)
    val dark = isSystemInDarkTheme()
    val accent = milestone.accentColor(dark)
    val softBg = milestone.softContainerColor(dark)
    val heroPhoto = rememberWidgetPhotoBitmap(milestone.backgroundImagePath, maxSidePx = 720)
    val useDarkHeroText = heroPhoto == null && milestone.usesDarkWidgetText
    val heroPrimaryInk = if (useDarkHeroText) Color(0xFF1F1A17) else Color.White
    val heroSecondaryInk = if (useDarkHeroText) Color(0xCC1F1A17) else Color.White.copy(alpha = 0.90f)
    val heroPillBg = if (useDarkHeroText) Color(0x1F1F1A17) else Color.White.copy(alpha = 0.22f)
    val heroTrackBg = if (useDarkHeroText) Color(0x2E1F1A17) else Color.White.copy(alpha = 0.28f)

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text(stringResource(R.string.detail_delete_title)) },
            text = { Text(stringResource(R.string.detail_delete_body)) },
            confirmButton = {
                Button(
                    onClick = {
                        showDeleteConfirm = false
                        onDelete()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error
                    ),
                    modifier = Modifier.testTag("confirm_delete_button")
                ) {
                    Text(stringResource(R.string.action_delete))
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) {
                    Text(stringResource(R.string.action_cancel))
                }
            }
        )
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets.safeDrawing,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                ),
                title = {
                    Text(
                        text = stringResource(R.string.detail_title),
                        style = MaterialTheme.typography.titleMedium
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("detail_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = stringResource(R.string.action_back)
                        )
                    }
                },
                actions = {
                    IconButton(
                        onClick = onEdit,
                        modifier = Modifier.testTag("detail_edit_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Edit,
                            contentDescription = stringResource(R.string.action_edit)
                        )
                    }
                    IconButton(
                        onClick = { showDeleteConfirm = true },
                        modifier = Modifier.testTag("detail_delete_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = stringResource(R.string.action_delete),
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 640.dp)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 32.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Hero Gradient or Photo Countdown Banner
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(28.dp))
                        .background(Brush.linearGradient(milestone.widgetGradientColors()))
                        .then(
                            if (useDarkHeroText) {
                                Modifier.border(
                                    1.dp,
                                    Color(0x26000000),
                                    RoundedCornerShape(28.dp)
                                )
                            } else {
                                Modifier
                            }
                        )
                ) {
                    if (heroPhoto != null) {
                        Image(
                            bitmap = heroPhoto.asImageBitmap(),
                            contentDescription = milestone.title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.matchParentSize()
                        )
                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .background(
                                    Brush.verticalGradient(
                                        listOf(
                                            Color(0x880F0C0A),
                                            Color(0x680F0C0A),
                                            Color(0xB30F0C0A)
                                        )
                                    )
                                )
                        )
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Surface(
                            shape = RoundedCornerShape(100.dp),
                            color = heroPillBg
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = milestone.category.icon,
                                    contentDescription = null,
                                    tint = heroPrimaryInk,
                                    modifier = Modifier.size(15.dp)
                                )
                                Text(
                                    text = milestone.category.labelVi,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = heroPrimaryInk
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Text(
                            text = if (daysLeft == 0L) "HÔM NAY" else DateUtils.formatDaysNumberText(daysLeft),
                            style = MaterialTheme.typography.displayLarge.copy(
                                fontSize = if (daysLeft == 0L) 40.sp else 72.sp,
                                lineHeight = 76.sp,
                                fontWeight = FontWeight.ExtraBold
                            ),
                            color = heroPrimaryInk
                        )

                        if (daysLeft != 0L) {
                            Text(
                                text = DateUtils.formatDaysStatusLabel(daysLeft),
                                style = MaterialTheme.typography.labelLarge.copy(letterSpacing = 2.sp),
                                color = heroSecondaryInk
                            )
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        Text(
                            text = milestone.title,
                            style = MaterialTheme.typography.headlineMedium,
                            color = heroPrimaryInk
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        Text(
                            text = DateUtils.formatFullDateVi(effectiveTarget),
                            style = MaterialTheme.typography.bodyMedium,
                            color = heroSecondaryInk
                        )

                        Spacer(modifier = Modifier.height(18.dp))

                        LinearProgressIndicator(
                            progress = { progress.coerceIn(0.04f, 1f) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(7.dp)
                                .clip(RoundedCornerShape(100.dp)),
                            color = heroPrimaryInk,
                            trackColor = heroTrackBg,
                            strokeCap = StrokeCap.Round
                        )
                    }
                }

                // Home Screen Widget Studio Section
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(24.dp))
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Widgets,
                                    contentDescription = null,
                                    tint = accent
                                )
                                Text(
                                    text = stringResource(R.string.detail_widget_section),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }

                            if (pinnedCount > 0) {
                                Surface(
                                    shape = RoundedCornerShape(100.dp),
                                    color = softBg
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.CheckCircle,
                                            contentDescription = null,
                                            tint = accent,
                                            modifier = Modifier.size(13.dp)
                                        )
                                        Text(
                                            text = "$pinnedCount đang ghim",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = accent
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                            SegmentedButton(
                                shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                                selected = selectedWidgetStyle == WidgetSizeStyle.SMALL_2X2,
                                onClick = { selectedWidgetStyle = WidgetSizeStyle.SMALL_2X2 },
                                modifier = Modifier.testTag("detail_widget_small_tab")
                            ) {
                                Text(stringResource(R.string.detail_widget_size_small))
                            }
                            SegmentedButton(
                                shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                                selected = selectedWidgetStyle == WidgetSizeStyle.WIDE_4X2,
                                onClick = { selectedWidgetStyle = WidgetSizeStyle.WIDE_4X2 },
                                modifier = Modifier.testTag("detail_widget_wide_tab")
                            ) {
                                Text(stringResource(R.string.detail_widget_size_wide))
                            }
                        }

                        Spacer(modifier = Modifier.height(18.dp))

                        if (selectedWidgetStyle == WidgetSizeStyle.SMALL_2X2) {
                            WidgetPreviewSmall(milestone = milestone, todayEpochDay = todayEpochDay)
                        } else {
                            WidgetPreviewWide(milestone = milestone, todayEpochDay = todayEpochDay)
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        Text(
                            text = stringResource(R.string.detail_widget_hint),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        Button(
                            onClick = { onPinWidget(selectedWidgetStyle) },
                            shape = RoundedCornerShape(100.dp),
                            contentPadding = PaddingValues(vertical = 14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 50.dp)
                                .testTag("detail_pin_widget_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Widgets,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = stringResource(R.string.detail_widget_pin_button),
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }
                }

                // Details Info Card
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(24.dp))
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        DetailInfoRow(
                            icon = Icons.Rounded.CalendarMonth,
                            label = stringResource(R.string.detail_target_date),
                            value = DateUtils.formatFullDateVi(effectiveTarget),
                            tint = accent
                        )
                        DetailInfoRow(
                            icon = Icons.Rounded.Schedule,
                            label = stringResource(R.string.detail_breakdown),
                            value = DateUtils.formatBreakdownVi(daysLeft),
                            tint = accent
                        )
                        DetailInfoRow(
                            icon = Icons.Rounded.Autorenew,
                            label = stringResource(R.string.detail_repeat),
                            value = stringResource(
                                if (milestone.repeatYearly) R.string.detail_repeat_yes else R.string.detail_repeat_no
                            ),
                            tint = accent
                        )
                        if (milestone.note.isNotBlank()) {
                            DetailInfoRow(
                                icon = Icons.Rounded.Notes,
                                label = stringResource(R.string.detail_note),
                                value = milestone.note,
                                tint = accent
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DetailInfoRow(
    icon: ImageVector,
    label: String,
    value: String,
    tint: Color
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(tint.copy(alpha = 0.12f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(18.dp)
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}
