package com.example.ui.components

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Colorize
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.DateUtils
import com.example.data.model.ImageStorageUtils
import com.example.data.model.Milestone
import com.example.data.model.MilestoneCategory
import com.example.data.model.MilestonePalette
import com.example.data.model.WidgetColorUtils
import com.example.ui.viewmodel.MilestoneDraft
import kotlinx.coroutines.launch

private enum class BackgroundMode(val labelVi: String) {
    PRESET("Màu mẫu"),
    CUSTOM_COLOR("16M màu"),
    PHOTO("Ảnh nền")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateEditMilestoneSheet(
    initialDraft: MilestoneDraft,
    onDismiss: () -> Unit,
    onSave: (MilestoneDraft, Boolean) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val dark = isSystemInDarkTheme()

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var title by remember(initialDraft) { mutableStateOf(initialDraft.title) }
    var targetEpochDay by remember(initialDraft) { mutableLongStateOf(initialDraft.targetEpochDay) }
    var note by remember(initialDraft) { mutableStateOf(initialDraft.note) }
    var category by remember(initialDraft) { mutableStateOf(initialDraft.category) }
    var palette by remember(initialDraft) { mutableStateOf(initialDraft.palette) }
    var repeatYearly by remember(initialDraft) { mutableStateOf(initialDraft.repeatYearly) }
    var customColorArgb by remember(initialDraft) { mutableStateOf(initialDraft.customColorArgb) }
    var backgroundImagePath by remember(initialDraft) { mutableStateOf(initialDraft.backgroundImagePath) }

    var backgroundMode by remember(initialDraft) {
        mutableStateOf(
            when {
                !initialDraft.backgroundImagePath.isNullOrBlank() -> BackgroundMode.PHOTO
                initialDraft.customColorArgb != null -> BackgroundMode.CUSTOM_COLOR
                else -> BackgroundMode.PRESET
            }
        )
    }

    var showTitleError by remember { mutableStateOf(false) }
    var showDatePicker by remember { mutableStateOf(false) }
    var showColorPicker by remember { mutableStateOf(false) }
    var isCopyingPhoto by remember { mutableStateOf(false) }
    var photoCopyError by remember { mutableStateOf(false) }

    // Track newly copied unsaved photos so cancelling cleans them up without touching the saved file
    val unsavedTempPaths = remember(initialDraft) { mutableStateListOf<String>() }

    fun cleanupUnsavedExcept(keepPath: String?) {
        val toRemove = unsavedTempPaths.filter { it != keepPath }
        toRemove.forEach { ImageStorageUtils.deleteFileIfExists(it) }
        unsavedTempPaths.removeAll(toRemove)
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            isCopyingPhoto = true
            photoCopyError = false
            scope.launch {
                val savedPath = ImageStorageUtils.copyPickedImageToInternal(context, uri)
                isCopyingPhoto = false
                if (savedPath != null) {
                    unsavedTempPaths.add(savedPath)
                    backgroundImagePath = savedPath
                    backgroundMode = BackgroundMode.PHOTO
                } else {
                    photoCopyError = true
                }
            }
        }
    }

    val today = remember { DateUtils.todayEpochDay() }
    val activeCustomColor = if (backgroundMode == BackgroundMode.CUSTOM_COLOR || backgroundMode == BackgroundMode.PHOTO) {
        customColorArgb
    } else {
        null
    }
    val activePhotoPath = if (backgroundMode == BackgroundMode.PHOTO) backgroundImagePath else null

    val previewMilestone = remember(
        title, targetEpochDay, category, palette, repeatYearly, activeCustomColor, activePhotoPath, initialDraft
    ) {
        Milestone(
            id = initialDraft.id,
            title = title.ifBlank { "Tên điểm mốc" },
            targetEpochDay = targetEpochDay,
            startEpochDay = if (initialDraft.id == 0L) today else initialDraft.startEpochDay,
            category = category,
            palette = palette,
            note = note,
            repeatYearly = repeatYearly,
            customColorArgb = activeCustomColor,
            backgroundImagePath = activePhotoPath
        )
    }
    val previewDays = previewMilestone.daysRemaining(today)
    val previewAccent = previewMilestone.accentColor(dark)
    val previewSoftBg = previewMilestone.softContainerColor(dark)
    val pickedThumbnail = rememberWidgetPhotoBitmap(activePhotoPath, maxSidePx = 320)

    fun handleDismiss() {
        cleanupUnsavedExcept(keepPath = null)
        onDismiss()
    }

    fun handleSave(openPin: Boolean) {
        if (title.isBlank()) {
            showTitleError = true
            return
        }
        val finalPhoto = if (backgroundMode == BackgroundMode.PHOTO) backgroundImagePath else null
        val finalCustomColor = when (backgroundMode) {
            BackgroundMode.PRESET -> null
            BackgroundMode.CUSTOM_COLOR -> customColorArgb ?: palette.widgetAccentHex
            BackgroundMode.PHOTO -> customColorArgb
        }
        cleanupUnsavedExcept(keepPath = finalPhoto)
        onSave(
            initialDraft.copy(
                title = title,
                targetEpochDay = targetEpochDay,
                note = note,
                category = category,
                palette = palette,
                repeatYearly = repeatYearly,
                customColorArgb = finalCustomColor,
                backgroundImagePath = finalPhoto
            ),
            openPin
        )
    }

    if (showDatePicker) {
        val pickerState = rememberDatePickerState(
            initialSelectedDateMillis = DateUtils.epochDayToUtcMillis(targetEpochDay)
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        pickerState.selectedDateMillis?.let { millis ->
                            targetEpochDay = DateUtils.utcMillisToEpochDay(millis)
                        }
                        showDatePicker = false
                    },
                    modifier = Modifier.testTag("date_picker_confirm_button")
                ) {
                    Text(stringResource(R.string.action_confirm))
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text(stringResource(R.string.action_cancel))
                }
            }
        ) {
            DatePicker(state = pickerState)
        }
    }

    if (showColorPicker) {
        ColorPickerDialog(
            initialColorArgb = customColorArgb ?: palette.widgetAccentHex,
            onDismiss = { showColorPicker = false },
            onColorSelected = { pickedArgb ->
                customColorArgb = pickedArgb
                backgroundMode = BackgroundMode.CUSTOM_COLOR
                showColorPicker = false
            }
        )
    }

    ModalBottomSheet(
        onDismissRequest = ::handleDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.background,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .navigationBarsPadding()
                .imePadding()
                .padding(bottom = 24.dp)
        ) {
            Text(
                text = stringResource(
                    if (initialDraft.id == 0L) R.string.sheet_create_title else R.string.sheet_edit_title
                ),
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onBackground
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Title field
            OutlinedTextField(
                value = title,
                onValueChange = {
                    title = it
                    if (showTitleError && it.isNotBlank()) showTitleError = false
                },
                label = { Text(stringResource(R.string.field_title_label)) },
                placeholder = { Text(stringResource(R.string.field_title_placeholder)) },
                isError = showTitleError,
                supportingText = if (showTitleError) {
                    { Text(stringResource(R.string.field_title_error)) }
                } else {
                    null
                },
                singleLine = true,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("milestone_title_input")
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Date picker row
            Text(
                text = stringResource(R.string.field_date_label),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onBackground
            )
            Spacer(modifier = Modifier.height(8.dp))
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 56.dp)
                    .border(
                        1.dp,
                        MaterialTheme.colorScheme.outline,
                        RoundedCornerShape(16.dp)
                    )
                    .clip(RoundedCornerShape(16.dp))
                    .clickable { showDatePicker = true }
                    .testTag("milestone_date_picker_button")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CalendarMonth,
                            contentDescription = null,
                            tint = previewAccent
                        )
                        Text(
                            text = DateUtils.formatFullDateVi(targetEpochDay),
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(100.dp),
                        color = previewSoftBg
                    ) {
                        Text(
                            text = if (previewDays == 0L) {
                                "Hôm nay"
                            } else if (previewDays > 0L) {
                                "Còn $previewDays ngày"
                            } else {
                                "${-previewDays} ngày trước"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = previewAccent,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Repeat yearly switch
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        1.dp,
                        MaterialTheme.colorScheme.outlineVariant,
                        RoundedCornerShape(16.dp)
                    )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { repeatYearly = !repeatYearly }
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.field_repeat_yearly),
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = stringResource(R.string.field_repeat_yearly_desc),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Switch(
                        checked = repeatYearly,
                        onCheckedChange = { repeatYearly = it },
                        modifier = Modifier.testTag("milestone_repeat_switch")
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Category selector
            Text(
                text = stringResource(R.string.field_category_label),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onBackground
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MilestoneCategory.entries.forEach { cat ->
                    val selected = cat == category
                    Surface(
                        shape = RoundedCornerShape(100.dp),
                        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .border(
                                width = 1.dp,
                                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                                shape = RoundedCornerShape(100.dp)
                            )
                            .clip(RoundedCornerShape(100.dp))
                            .clickable { category = cat }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = cat.icon,
                                contentDescription = null,
                                tint = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = cat.labelVi,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Widget Background Studio: Preset Palettes | 16M Color Picker | Photo Picker
            Text(
                text = "Nền tiện ích & màu sắc",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onBackground
            )
            Spacer(modifier = Modifier.height(8.dp))

            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                BackgroundMode.entries.forEachIndexed { index, mode ->
                    SegmentedButton(
                        shape = SegmentedButtonDefaults.itemShape(
                            index = index,
                            count = BackgroundMode.entries.size
                        ),
                        selected = backgroundMode == mode,
                        onClick = {
                            backgroundMode = mode
                            if (mode == BackgroundMode.CUSTOM_COLOR && customColorArgb == null) {
                                customColorArgb = palette.widgetAccentHex
                            }
                        },
                        modifier = Modifier.testTag("bg_mode_${mode.name.lowercase()}")
                    ) {
                        Text(
                            text = mode.labelVi,
                            style = MaterialTheme.typography.labelMedium,
                            maxLines = 1
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            when (backgroundMode) {
                BackgroundMode.PRESET -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        MilestonePalette.entries.forEach { option ->
                            val selected = option == palette
                            val desc = stringResource(
                                if (selected) R.string.cd_color_selected else R.string.cd_color_swatch,
                                option.labelVi
                            )
                            Box(
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .size(48.dp)
                                    .semantics { contentDescription = desc }
                                    .clip(CircleShape)
                                    .clickable {
                                        palette = option
                                        customColorArgb = null
                                    }
                                    .padding(4.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(CircleShape)
                                        .background(option.accentColor)
                                        .then(
                                            if (selected) {
                                                Modifier.border(
                                                    2.5.dp,
                                                    MaterialTheme.colorScheme.onBackground,
                                                    CircleShape
                                                )
                                            } else {
                                                Modifier
                                            }
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (selected) {
                                        Icon(
                                            imageVector = Icons.Rounded.Check,
                                            contentDescription = null,
                                            tint = Color.White,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                BackgroundMode.CUSTOM_COLOR -> {
                    val chosenArgb = customColorArgb ?: palette.widgetAccentHex
                    val hexLabel = WidgetColorUtils.formatHexRgb(chosenArgb)
                    val endArgb = WidgetColorUtils.deriveGradientEnd(chosenArgb)
                    val isLight = WidgetColorUtils.isLightColor(chosenArgb)

                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(
                                1.dp,
                                MaterialTheme.colorScheme.outlineVariant,
                                RoundedCornerShape(18.dp)
                            )
                            .clip(RoundedCornerShape(18.dp))
                            .clickable { showColorPicker = true }
                            .testTag("open_16m_color_picker_button")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(46.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(
                                            Brush.linearGradient(
                                                listOf(Color(chosenArgb), Color(endArgb))
                                            )
                                        )
                                        .border(
                                            1.dp,
                                            if (isLight) Color(0x30000000) else Color(0x33FFFFFF),
                                            RoundedCornerShape(14.dp)
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Palette,
                                        contentDescription = null,
                                        tint = if (isLight) Color(0xFF1F1A17) else Color.White,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Column {
                                    Text(
                                        text = "Màu tùy chỉnh $hexLabel",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "Chạm để mở bảng chọn 16 triệu màu",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Icon(
                                imageVector = Icons.Rounded.Colorize,
                                contentDescription = "Mở bảng chọn màu",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }

                BackgroundMode.PHOTO -> {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(
                                1.dp,
                                MaterialTheme.colorScheme.outlineVariant,
                                RoundedCornerShape(18.dp)
                            )
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(64.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(MaterialTheme.colorScheme.surfaceVariant),
                                    contentAlignment = Alignment.Center
                                ) {
                                    when {
                                        isCopyingPhoto -> CircularProgressIndicator(
                                            modifier = Modifier.size(24.dp),
                                            strokeWidth = 2.5.dp
                                        )
                                        pickedThumbnail != null -> Image(
                                            bitmap = pickedThumbnail.asImageBitmap(),
                                            contentDescription = "Ảnh nền tiện ích đã chọn",
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                        else -> Icon(
                                            imageVector = Icons.Rounded.Image,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(28.dp)
                                        )
                                    }
                                }

                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = if (pickedThumbnail != null) {
                                            "Đã chọn ảnh nền riêng"
                                        } else {
                                            "Chọn ảnh từ thư viện"
                                        },
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = if (photoCopyError) {
                                            "Không thể đọc ảnh này, hãy thử ảnh khác."
                                        } else {
                                            "Tự động phủ lớp tối nhẹ để số ngày luôn rõ nét."
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = if (photoCopyError) {
                                            MaterialTheme.colorScheme.error
                                        } else {
                                            MaterialTheme.colorScheme.onSurfaceVariant
                                        }
                                    )
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Button(
                                    onClick = {
                                        photoPickerLauncher.launch(
                                            PickVisualMediaRequest(
                                                ActivityResultContracts.PickVisualMedia.ImageOnly
                                            )
                                        )
                                    },
                                    enabled = !isCopyingPhoto,
                                    shape = RoundedCornerShape(100.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                        .testTag("pick_widget_photo_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Image,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = if (pickedThumbnail != null) "Đổi ảnh khác" else "Chọn ảnh"
                                    )
                                }

                                if (pickedThumbnail != null) {
                                    OutlinedButton(
                                        onClick = {
                                            backgroundImagePath = null
                                            backgroundMode = if (customColorArgb != null) {
                                                BackgroundMode.CUSTOM_COLOR
                                            } else {
                                                BackgroundMode.PRESET
                                            }
                                        },
                                        shape = RoundedCornerShape(100.dp),
                                        modifier = Modifier
                                            .heightIn(min = 48.dp)
                                            .testTag("remove_widget_photo_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.DeleteOutline,
                                            contentDescription = "Gỡ ảnh nền",
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Gỡ ảnh")
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Optional note
            OutlinedTextField(
                value = note,
                onValueChange = { note = it },
                label = { Text(stringResource(R.string.field_note_label)) },
                placeholder = { Text(stringResource(R.string.field_note_placeholder)) },
                maxLines = 2,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("milestone_note_input")
            )

            Spacer(modifier = Modifier.height(18.dp))

            // Live mini widget preview
            Text(
                text = stringResource(R.string.field_preview_label),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onBackground
            )
            Spacer(modifier = Modifier.height(10.dp))
            WidgetPreviewWide(
                milestone = previewMilestone,
                todayEpochDay = today,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )

            Spacer(modifier = Modifier.height(22.dp))

            // Actions
            Button(
                onClick = { handleSave(openPin = false) },
                enabled = !isCopyingPhoto,
                shape = RoundedCornerShape(100.dp),
                contentPadding = PaddingValues(vertical = 14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 50.dp)
                    .testTag("save_milestone_button")
            ) {
                Text(
                    text = stringResource(R.string.action_save),
                    style = MaterialTheme.typography.labelLarge
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedButton(
                onClick = { handleSave(openPin = true) },
                enabled = !isCopyingPhoto,
                shape = RoundedCornerShape(100.dp),
                contentPadding = PaddingValues(vertical = 12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("save_and_pin_milestone_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Widgets,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Lưu & ghim tiện ích màn hình chính",
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
    }
}
