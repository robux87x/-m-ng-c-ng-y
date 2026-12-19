package com.example.ui.components

import android.graphics.Bitmap
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Autorenew
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.DateUtils
import com.example.data.model.DefaultQuickSuggestions
import com.example.data.model.ImageStorageUtils
import com.example.data.model.Milestone
import com.example.data.model.MilestonePalette
import com.example.data.model.QuickSuggestion
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** Asynchronously decodes a stored widget background image file for crisp Compose previewing. */
@Composable
fun rememberWidgetPhotoBitmap(path: String?, maxSidePx: Int = 640): Bitmap? {
    val bitmap by produceState<Bitmap?>(initialValue = null, key1 = path, key2 = maxSidePx) {
        value = if (path.isNullOrBlank()) {
            null
        } else {
            withContext(Dispatchers.IO) {
                ImageStorageUtils.decodePreviewBitmap(path, maxSidePx)
            }
        }
    }
    return bitmap
}

fun MilestonePalette.gradientColors(): List<Color> = when (this) {
    MilestonePalette.TERRACOTTA -> listOf(Color(0xFFE46447), Color(0xFFBC3F24))
    MilestonePalette.SAGE -> listOf(Color(0xFF3A8773), Color(0xFF215547))
    MilestonePalette.COBALT -> listOf(Color(0xFF3A71A1), Color(0xFF1F4568))
    MilestonePalette.AMBER -> listOf(Color(0xFFD89124), Color(0xFFA6650A))
    MilestonePalette.PLUM -> listOf(Color(0xFF954F78), Color(0xFF5F2B4A))
    MilestonePalette.SLATE -> listOf(Color(0xFF4E5B69), Color(0xFF29313A))
}

@Composable
fun FeaturedHeroCard(
    milestone: Milestone,
    todayEpochDay: Long,
    pinnedCount: Int,
    onOpenDetail: () -> Unit,
    onPinWidget: () -> Unit,
    modifier: Modifier = Modifier
) {
    val daysLeft = milestone.daysRemaining(todayEpochDay)
    val effectiveTarget = milestone.effectiveTargetEpochDay(todayEpochDay)
    val progress = milestone.progress(todayEpochDay)
    val dark = isSystemInDarkTheme()
    val customPhoto = rememberWidgetPhotoBitmap(milestone.backgroundImagePath, maxSidePx = 720)
    val hasPhoto = customPhoto != null
    val accent = if (hasPhoto) Color.White else milestone.accentColor(dark)
    val mutedOnHero = if (hasPhoto) Color.White.copy(alpha = 0.88f) else MaterialTheme.colorScheme.onSurfaceVariant
    val primaryOnHero = if (hasPhoto) Color.White else MaterialTheme.colorScheme.onSurface
    val cardBase = MaterialTheme.colorScheme.surface
    val scrimStart = if (dark) Color(0xF5211C19) else Color(0xF2FFFFFF)
    val scrimMid = if (dark) Color(0xD6211C19) else Color(0xCCFFFDF9)
    val scrimEnd = if (dark) Color(0x55211C19) else Color(0x28FAF6F0)

    Surface(
        shape = RoundedCornerShape(28.dp),
        color = cardBase,
        shadowElevation = 2.dp,
        modifier = modifier
            .fillMaxWidth()
            .border(
                width = 1.dp,
                color = MaterialTheme.colorScheme.outlineVariant,
                shape = RoundedCornerShape(28.dp)
            )
            .clip(RoundedCornerShape(28.dp))
            .clickable(onClick = onOpenDetail)
            .testTag("featured_hero_card")
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            if (customPhoto != null) {
                Image(
                    bitmap = customPhoto.asImageBitmap(),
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
                                    Color(0x990F0C0A),
                                    Color(0x780F0C0A),
                                    Color(0xC20F0C0A)
                                )
                            )
                        )
                )
            } else {
                Image(
                    painter = painterResource(id = R.drawable.img_hero_countdown),
                    contentDescription = stringResource(R.string.cd_hero_background),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .matchParentSize()
                        .alpha(if (dark) 0.30f else 0.78f)
                )
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(
                            Brush.horizontalGradient(
                                0.0f to scrimStart,
                                0.55f to scrimMid,
                                1.0f to scrimEnd
                            )
                        )
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(100.dp),
                        color = if (hasPhoto) Color.White.copy(alpha = 0.22f) else accent.copy(alpha = 0.14f)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = milestone.category.icon,
                                contentDescription = null,
                                tint = accent,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = stringResource(R.string.home_featured_label).uppercase(),
                                style = MaterialTheme.typography.labelSmall,
                                color = accent
                            )
                        }
                    }

                    if (milestone.repeatYearly) {
                        Surface(
                            shape = RoundedCornerShape(100.dp),
                            color = if (hasPhoto) {
                                Color.White.copy(alpha = 0.20f)
                            } else {
                                MaterialTheme.colorScheme.surface.copy(alpha = 0.85f)
                            }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Autorenew,
                                    contentDescription = null,
                                    tint = mutedOnHero,
                                    modifier = Modifier.size(13.dp)
                                )
                                Text(
                                    text = "Hàng năm",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = mutedOnHero
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = if (daysLeft == 0L) "Hôm nay" else DateUtils.formatDaysNumberText(daysLeft),
                                style = if (daysLeft == 0L) {
                                    MaterialTheme.typography.displaySmall
                                } else {
                                    MaterialTheme.typography.displayLarge
                                },
                                color = accent,
                                maxLines = 1,
                                modifier = Modifier.alignByBaseline()
                            )
                            if (daysLeft != 0L) {
                                Text(
                                    text = "ngày nữa",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = mutedOnHero,
                                    modifier = Modifier.alignByBaseline()
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        Text(
                            text = milestone.title,
                            style = MaterialTheme.typography.headlineSmall,
                            color = primaryOnHero,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Schedule,
                                contentDescription = null,
                                tint = mutedOnHero,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = DateUtils.formatFullDateVi(effectiveTarget),
                                style = MaterialTheme.typography.bodySmall,
                                color = mutedOnHero
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                LinearProgressIndicator(
                    progress = { progress.coerceIn(0.04f, 1f) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(100.dp)),
                    color = accent,
                    trackColor = if (hasPhoto) Color.White.copy(alpha = 0.28f) else accent.copy(alpha = 0.16f),
                    strokeCap = StrokeCap.Round
                )

                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (pinnedCount > 0) {
                            "Đang hiện trên $pinnedCount tiện ích"
                        } else {
                            DateUtils.formatBreakdownVi(daysLeft)
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = mutedOnHero,
                        modifier = Modifier.weight(1f)
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    val pinButtonBg = if (hasPhoto) {
                        Color.White.copy(alpha = 0.92f)
                    } else {
                        milestone.accentColor(dark)
                    }
                    val pinButtonContent = if (hasPhoto) Color(0xFF1F1A17) else Color.White

                    Surface(
                        shape = RoundedCornerShape(100.dp),
                        color = pinButtonBg,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(100.dp))
                            .clickable(onClick = onPinWidget)
                            .testTag("hero_pin_widget_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Widgets,
                                contentDescription = null,
                                tint = pinButtonContent,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = if (pinnedCount > 0) {
                                    stringResource(R.string.action_add_another_widget)
                                } else {
                                    stringResource(R.string.action_pin_widget)
                                },
                                style = MaterialTheme.typography.labelMedium,
                                color = pinButtonContent
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun MilestoneRowCard(
    milestone: Milestone,
    todayEpochDay: Long,
    pinnedCount: Int,
    onOpenDetail: () -> Unit,
    onPinWidget: () -> Unit,
    modifier: Modifier = Modifier
) {
    val daysLeft = milestone.daysRemaining(todayEpochDay)
    val effectiveTarget = milestone.effectiveTargetEpochDay(todayEpochDay)
    val dark = isSystemInDarkTheme()
    val accent = milestone.accentColor(dark)
    val softBg = milestone.softContainerColor(dark)
    val badgePhoto = rememberWidgetPhotoBitmap(milestone.backgroundImagePath, maxSidePx = 220)

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        modifier = modifier
            .fillMaxWidth()
            .border(
                width = 1.dp,
                color = MaterialTheme.colorScheme.outlineVariant,
                shape = RoundedCornerShape(22.dp)
            )
            .clip(RoundedCornerShape(22.dp))
            .clickable(onClick = onOpenDetail)
            .testTag("milestone_card_${milestone.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Left day count badge (photo thumbnail with scrim OR soft custom/palette tint)
            Box(
                modifier = Modifier
                    .width(74.dp)
                    .height(74.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(softBg),
                contentAlignment = Alignment.Center
            ) {
                if (badgePhoto != null) {
                    Image(
                        bitmap = badgePhoto.asImageBitmap(),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color(0x780F0C0A))
                    )
                }

                val badgeInk = if (badgePhoto != null) Color.White else accent
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = if (daysLeft == 0L) "0" else DateUtils.formatDaysNumberText(daysLeft),
                        style = MaterialTheme.typography.headlineLarge.copy(
                            fontSize = if (kotlin.math.abs(daysLeft) >= 1000) 20.sp else 27.sp,
                            fontWeight = FontWeight.ExtraBold
                        ),
                        color = badgeInk,
                        maxLines = 1
                    )
                    Text(
                        text = when {
                            daysLeft == 0L -> "HÔM NAY"
                            daysLeft > 0L -> "NGÀY NỮA"
                            else -> "ĐÃ QUA"
                        },
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp),
                        color = badgeInk
                    )
                }
            }

            Spacer(modifier = Modifier.width(14.dp))

            // Middle content
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(
                        imageVector = milestone.category.icon,
                        contentDescription = stringResource(R.string.cd_category_icon),
                        tint = accent,
                        modifier = Modifier.size(13.dp)
                    )
                    Text(
                        text = milestone.category.labelVi,
                        style = MaterialTheme.typography.labelSmall,
                        color = accent,
                        maxLines = 1
                    )
                    if (milestone.repeatYearly) {
                        Icon(
                            imageVector = Icons.Rounded.Autorenew,
                            contentDescription = "Lặp lại hàng năm",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(12.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(3.dp))

                Text(
                    text = milestone.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(2.dp))

                Text(
                    text = DateUtils.formatFullDateVi(effectiveTarget),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                if (milestone.note.isNotBlank()) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = milestone.note,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Spacer(modifier = Modifier.width(6.dp))

            // Right widget pin action (always >= 48dp touch target)
            Surface(
                shape = CircleShape,
                color = if (pinnedCount > 0) softBg else MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .size(48.dp)
                    .clip(CircleShape)
                    .clickable(onClick = onPinWidget)
                    .testTag("pin_widget_button_${milestone.id}")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = if (pinnedCount > 0) Icons.Rounded.CheckCircle else Icons.Rounded.PushPin,
                        contentDescription = if (pinnedCount > 0) {
                            "Đã ghim $pinnedCount tiện ích — chạm để ghim thêm"
                        } else {
                            stringResource(R.string.action_pin_widget)
                        },
                        tint = if (pinnedCount > 0) accent else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(21.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun WidgetPreviewSmall(
    milestone: Milestone,
    todayEpochDay: Long = DateUtils.todayEpochDay(),
    modifier: Modifier = Modifier
) {
    val daysLeft = milestone.daysRemaining(todayEpochDay)
    val effectiveTarget = milestone.effectiveTargetEpochDay(todayEpochDay)
    val photoBitmap = rememberWidgetPhotoBitmap(milestone.backgroundImagePath, maxSidePx = 420)
    val useDarkText = photoBitmap == null && milestone.usesDarkWidgetText
    val primaryInk = if (useDarkText) Color(0xFF1F1A17) else Color.White
    val secondaryInk = if (useDarkText) Color(0xCC1F1A17) else Color.White.copy(alpha = 0.90f)
    val pillBg = if (useDarkText) Color(0x1F1F1A17) else Color.White.copy(alpha = 0.22f)
    val borderColor = if (useDarkText) Color(0x26000000) else Color.White.copy(alpha = 0.22f)
    val gradient = Brush.linearGradient(milestone.widgetGradientColors())

    Box(
        modifier = modifier
            .size(144.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(gradient)
            .border(1.dp, borderColor, RoundedCornerShape(24.dp))
    ) {
        if (photoBitmap != null) {
            Image(
                bitmap = photoBitmap.asImageBitmap(),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                Color(0x780F0C0A),
                                Color(0x5F0F0C0A),
                                Color(0x9B0F0C0A)
                            )
                        )
                    )
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = milestone.title.ifBlank { "Tên điểm mốc" },
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = primaryInk,
                maxLines = 2,
                textAlign = TextAlign.Center,
                overflow = TextOverflow.Ellipsis
            )

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = DateUtils.formatDaysNumberText(daysLeft),
                    style = MaterialTheme.typography.displaySmall.copy(
                        fontSize = 38.sp,
                        fontWeight = FontWeight.ExtraBold
                    ),
                    color = primaryInk,
                    maxLines = 1
                )
                Text(
                    text = DateUtils.formatDaysStatusLabel(daysLeft),
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 10.sp,
                        letterSpacing = 1.sp
                    ),
                    color = secondaryInk
                )
            }

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(100.dp))
                    .background(pillBg)
                    .padding(horizontal = 8.dp, vertical = 3.dp)
            ) {
                Text(
                    text = DateUtils.formatCompactDateVi(effectiveTarget),
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp),
                    color = secondaryInk
                )
            }
        }
    }
}

@Composable
fun WidgetPreviewWide(
    milestone: Milestone,
    todayEpochDay: Long = DateUtils.todayEpochDay(),
    modifier: Modifier = Modifier
) {
    val daysLeft = milestone.daysRemaining(todayEpochDay)
    val effectiveTarget = milestone.effectiveTargetEpochDay(todayEpochDay)
    val progress = milestone.progress(todayEpochDay).coerceIn(0.04f, 1f)
    val photoBitmap = rememberWidgetPhotoBitmap(milestone.backgroundImagePath, maxSidePx = 640)
    val useDarkText = photoBitmap == null && milestone.usesDarkWidgetText
    val primaryInk = if (useDarkText) Color(0xFF1F1A17) else Color.White
    val secondaryInk = if (useDarkText) Color(0xCC1F1A17) else Color.White.copy(alpha = 0.88f)
    val pillBg = if (useDarkText) Color(0x1F1F1A17) else Color.White.copy(alpha = 0.22f)
    val trackColor = if (useDarkText) Color(0x2E1F1A17) else Color.White.copy(alpha = 0.28f)
    val borderColor = if (useDarkText) Color(0x26000000) else Color.White.copy(alpha = 0.22f)
    val gradient = Brush.horizontalGradient(milestone.widgetGradientColors())

    Box(
        modifier = modifier
            .fillMaxWidth()
            .widthIn(max = 360.dp)
            .height(126.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(gradient)
            .border(1.dp, borderColor, RoundedCornerShape(24.dp))
    ) {
        if (photoBitmap != null) {
            Image(
                bitmap = photoBitmap.asImageBitmap(),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                Color(0x780F0C0A),
                                Color(0x5F0F0C0A),
                                Color(0x9B0F0C0A)
                            )
                        )
                    )
            )
        }

        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 18.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 14.dp),
                verticalArrangement = Arrangement.Center
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(100.dp))
                        .background(pillBg)
                        .padding(horizontal = 8.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = if (milestone.repeatYearly) {
                            "${milestone.category.labelVi} • Hàng năm"
                        } else {
                            milestone.category.labelVi
                        },
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                        color = secondaryInk,
                        maxLines = 1
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = milestone.title.ifBlank { "Tên điểm mốc" },
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = primaryInk,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Text(
                    text = DateUtils.formatFullDateVi(effectiveTarget),
                    style = MaterialTheme.typography.bodySmall,
                    color = secondaryInk,
                    maxLines = 1
                )

                Spacer(modifier = Modifier.height(10.dp))

                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(5.dp)
                        .clip(RoundedCornerShape(100.dp)),
                    color = primaryInk,
                    trackColor = trackColor,
                    strokeCap = StrokeCap.Round
                )
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.widthIn(min = 76.dp)
            ) {
                Text(
                    text = DateUtils.formatDaysNumberText(daysLeft),
                    style = MaterialTheme.typography.displayMedium.copy(fontWeight = FontWeight.ExtraBold),
                    color = primaryInk,
                    maxLines = 1
                )
                Text(
                    text = DateUtils.formatDaysStatusLabel(daysLeft),
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 10.sp,
                        letterSpacing = 1.sp
                    ),
                    color = secondaryInk
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun EmptyMilestonesView(
    onCreateClick: () -> Unit,
    onSuggestionClick: (QuickSuggestion) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Image(
            painter = painterResource(id = R.drawable.img_empty_milestones),
            contentDescription = stringResource(R.string.cd_empty_illustration),
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 280.dp)
                .height(190.dp)
                .clip(RoundedCornerShape(28.dp))
                .border(
                    1.dp,
                    MaterialTheme.colorScheme.outlineVariant,
                    RoundedCornerShape(28.dp)
                )
        )

        Spacer(modifier = Modifier.height(22.dp))

        Text(
            text = stringResource(R.string.home_empty_title),
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = stringResource(R.string.home_empty_body),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(20.dp))

        Button(
            onClick = onCreateClick,
            shape = RoundedCornerShape(100.dp),
            contentPadding = PaddingValues(horizontal = 24.dp, vertical = 14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary
            ),
            modifier = Modifier
                .heightIn(min = 48.dp)
                .testTag("empty_create_button")
        ) {
            Icon(Icons.Rounded.Add, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = stringResource(R.string.home_empty_cta),
                style = MaterialTheme.typography.labelLarge
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = stringResource(R.string.home_quick_suggestions).uppercase(),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(10.dp))

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            DefaultQuickSuggestions.forEach { suggestion ->
                Surface(
                    shape = RoundedCornerShape(100.dp),
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .border(
                            1.dp,
                            MaterialTheme.colorScheme.outlineVariant,
                            RoundedCornerShape(100.dp)
                        )
                        .clip(RoundedCornerShape(100.dp))
                        .clickable { onSuggestionClick(suggestion) }
                        .testTag("suggestion_chip_${suggestion.category.name.lowercase()}")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = suggestion.category.icon,
                            contentDescription = null,
                            tint = suggestion.palette.accentColor,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = suggestion.title,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }
    }
}
