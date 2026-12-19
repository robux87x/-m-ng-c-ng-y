package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppDatabase
import com.example.data.model.DateUtils
import com.example.data.model.Milestone
import com.example.data.model.MilestoneCategory
import com.example.data.model.MilestonePalette
import com.example.data.model.QuickSuggestion
import com.example.data.model.WidgetPreferences
import com.example.data.repository.MilestoneRepository
import com.example.widget.MilestoneWidgetUpdater
import com.example.widget.WidgetSizeStyle
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class MilestoneFilter(val labelVi: String) {
    ALL("Tất cả"),
    UPCOMING("Sắp tới"),
    PAST("Đã qua"),
    PINNED("Đã ghim")
}

data class MilestoneDraft(
    val id: Long = 0L,
    val title: String = "",
    val targetEpochDay: Long = DateUtils.todayEpochDay() + 14,
    val startEpochDay: Long = DateUtils.todayEpochDay(),
    val category: MilestoneCategory = MilestoneCategory.EVENT,
    val palette: MilestonePalette = MilestonePalette.TERRACOTTA,
    val note: String = "",
    val repeatYearly: Boolean = false,
    val customColorArgb: Int? = null,
    val backgroundImagePath: String? = null
)

data class CountdownUiState(
    val todayEpochDay: Long = DateUtils.todayEpochDay(),
    val isLoading: Boolean = true,
    val allMilestones: List<Milestone> = emptyList(),
    val filteredMilestones: List<Milestone> = emptyList(),
    val featuredMilestone: Milestone? = null,
    val widgetCounts: Map<Long, Int> = emptyMap(),
    val totalPinnedWidgets: Int = 0,
    val selectedFilter: MilestoneFilter = MilestoneFilter.ALL,
    val selectedMilestoneId: Long? = null,
    val activeDraft: MilestoneDraft? = null,
    val pinDialogMilestone: Milestone? = null,
    val showManualPinHelp: Boolean = false
) {
    val selectedMilestone: Milestone?
        get() = selectedMilestoneId?.let { id -> allMilestones.firstOrNull { it.id == id } }
}

sealed class CountdownEvent {
    data class ShowMessage(val text: String) : CountdownEvent()
}

class CountdownViewModel @JvmOverloads constructor(
    application: Application
) : AndroidViewModel(application) {

    private val appContext = application.applicationContext
    private val repository = MilestoneRepository(
        context = appContext,
        dao = AppDatabase.getInstance(appContext).milestoneDao()
    )

    private val _selectedFilter = MutableStateFlow(MilestoneFilter.ALL)
    private val _selectedMilestoneId = MutableStateFlow<Long?>(null)
    private val _activeDraft = MutableStateFlow<MilestoneDraft?>(null)
    private val _pinDialogMilestone = MutableStateFlow<Milestone?>(null)
    private val _showManualPinHelp = MutableStateFlow(false)
    private val _todayEpochDay = MutableStateFlow(DateUtils.todayEpochDay())

    private val _events = MutableSharedFlow<CountdownEvent>(extraBufferCapacity = 4)
    val events = _events.asSharedFlow()

    val uiState: StateFlow<CountdownUiState> = combine(
        repository.allMilestones,
        WidgetPreferences.bindingVersion,
        _selectedFilter,
        _selectedMilestoneId,
        _todayEpochDay
    ) { milestones, _, filter, selectedId, today ->
        val widgetCounts = WidgetPreferences.getActiveWidgetCounts(appContext)

        // Sort upcoming soonest first (0, 1, 2...), then past most recent first (-1, -2...)
        val sorted = milestones.sortedWith(
            compareBy<Milestone> { if (it.daysRemaining(today) >= 0) 0 else 1 }
                .thenBy {
                    val d = it.daysRemaining(today)
                    if (d >= 0) d else -d
                }
                .thenBy { it.title.lowercase() }
        )

        val featured = sorted.firstOrNull { it.daysRemaining(today) >= 0 }
        val filtered = when (filter) {
            MilestoneFilter.ALL -> sorted
            MilestoneFilter.UPCOMING -> sorted.filter { it.daysRemaining(today) >= 0 }
            MilestoneFilter.PAST -> sorted.filter { it.daysRemaining(today) < 0 }
            MilestoneFilter.PINNED -> sorted.filter { (widgetCounts[it.id] ?: 0) > 0 }
        }

        CountdownUiState(
            todayEpochDay = today,
            isLoading = false,
            allMilestones = sorted,
            filteredMilestones = filtered,
            featuredMilestone = featured,
            widgetCounts = widgetCounts,
            totalPinnedWidgets = widgetCounts.values.sum(),
            selectedFilter = filter,
            selectedMilestoneId = selectedId
        )
    }.combine(
        combine(_activeDraft, _pinDialogMilestone, _showManualPinHelp) { draft, pinTarget, manualHelp ->
            Triple(draft, pinTarget, manualHelp)
        }
    ) { base, (draft, pinTarget, manualHelp) ->
        base.copy(
            activeDraft = draft,
            pinDialogMilestone = pinTarget,
            showManualPinHelp = manualHelp
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = CountdownUiState()
    )

    fun refreshTodayAndWidgets() {
        _todayEpochDay.value = DateUtils.todayEpochDay()
        WidgetPreferences.notifyBindingsChanged()
    }

    fun selectFilter(filter: MilestoneFilter) {
        _selectedFilter.value = filter
    }

    fun openMilestoneDetail(milestoneId: Long) {
        _selectedMilestoneId.value = milestoneId
    }

    fun closeMilestoneDetail() {
        _selectedMilestoneId.value = null
    }

    fun openCreateSheet(suggestion: QuickSuggestion? = null) {
        val today = DateUtils.todayEpochDay()
        _activeDraft.value = if (suggestion != null) {
            MilestoneDraft(
                title = suggestion.title,
                targetEpochDay = today + suggestion.defaultDaysAhead,
                startEpochDay = today,
                category = suggestion.category,
                palette = suggestion.palette,
                repeatYearly = suggestion.repeatYearly
            )
        } else {
            MilestoneDraft(
                targetEpochDay = today + 14,
                startEpochDay = today
            )
        }
    }

    fun openEditSheet(milestone: Milestone) {
        _activeDraft.value = MilestoneDraft(
            id = milestone.id,
            title = milestone.title,
            targetEpochDay = milestone.targetEpochDay,
            startEpochDay = milestone.startEpochDay,
            category = milestone.category,
            palette = milestone.palette,
            note = milestone.note,
            repeatYearly = milestone.repeatYearly,
            customColorArgb = milestone.customColorArgb,
            backgroundImagePath = milestone.backgroundImagePath
        )
    }

    fun closeSheet() {
        _activeDraft.value = null
    }

    fun saveMilestone(draft: MilestoneDraft, openPinAfterSave: Boolean = false) {
        val trimmedTitle = draft.title.trim()
        if (trimmedTitle.isEmpty()) return

        viewModelScope.launch {
            val today = DateUtils.todayEpochDay()
            val milestone = Milestone(
                id = draft.id,
                title = trimmedTitle,
                targetEpochDay = draft.targetEpochDay,
                startEpochDay = if (draft.id == 0L) today else draft.startEpochDay,
                category = draft.category,
                palette = draft.palette,
                note = draft.note.trim(),
                repeatYearly = draft.repeatYearly,
                customColorArgb = draft.customColorArgb,
                backgroundImagePath = draft.backgroundImagePath
            )
            val savedId = repository.saveMilestone(milestone)
            val savedMilestone = milestone.copy(id = savedId)
            _activeDraft.value = null
            if (openPinAfterSave) {
                _pinDialogMilestone.value = savedMilestone
            } else {
                _events.tryEmit(CountdownEvent.ShowMessage("Đã lưu điểm mốc \"$trimmedTitle\""))
            }
        }
    }

    fun deleteMilestone(milestoneId: Long) {
        viewModelScope.launch {
            repository.deleteMilestone(milestoneId)
            if (_selectedMilestoneId.value == milestoneId) {
                _selectedMilestoneId.value = null
            }
            _events.tryEmit(CountdownEvent.ShowMessage("Đã xóa điểm mốc"))
        }
    }

    fun openPinDialog(milestone: Milestone) {
        _pinDialogMilestone.value = milestone
    }

    fun closePinDialog() {
        _pinDialogMilestone.value = null
    }

    fun pinWidget(milestone: Milestone, style: WidgetSizeStyle) {
        _pinDialogMilestone.value = null
        val accepted = MilestoneWidgetUpdater.requestPinWidget(
            context = appContext,
            milestone = milestone,
            style = style
        )
        if (accepted) {
            _events.tryEmit(
                CountdownEvent.ShowMessage("Đã gửi yêu cầu ghim tiện ích — hãy xác nhận trên màn hình chính!")
            )
        } else {
            _showManualPinHelp.value = true
        }
    }

    fun dismissManualPinHelp() {
        _showManualPinHelp.value = false
    }
}
