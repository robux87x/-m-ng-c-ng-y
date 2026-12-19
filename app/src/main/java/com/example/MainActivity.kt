package com.example

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.Crossfade
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.components.CreateEditMilestoneSheet
import com.example.ui.components.ManualPinHelpDialog
import com.example.ui.components.WidgetPinDialog
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.MilestoneDetailScreen
import com.example.ui.theme.DemNguocTheme
import com.example.ui.viewmodel.CountdownEvent
import com.example.ui.viewmodel.CountdownViewModel
import com.example.widget.MilestoneWidgetUpdater

class MainActivity : ComponentActivity() {
    private val viewModel: CountdownViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        handleWidgetDeepLink(intent)

        setContent {
            DemNguocTheme {
                val state by viewModel.uiState.collectAsStateWithLifecycle()
                val snackbarHostState = remember { SnackbarHostState() }

                LaunchedEffect(Unit) {
                    viewModel.events.collect { event ->
                        when (event) {
                            is CountdownEvent.ShowMessage -> {
                                snackbarHostState.showSnackbar(event.text)
                            }
                        }
                    }
                }

                Crossfade(
                    targetState = state.selectedMilestone,
                    label = "screen_transition"
                ) { selectedMilestone ->
                    if (selectedMilestone != null) {
                        MilestoneDetailScreen(
                            milestone = selectedMilestone,
                            todayEpochDay = state.todayEpochDay,
                            pinnedCount = state.widgetCounts[selectedMilestone.id] ?: 0,
                            snackbarHostState = snackbarHostState,
                            onBack = viewModel::closeMilestoneDetail,
                            onEdit = { viewModel.openEditSheet(selectedMilestone) },
                            onDelete = { viewModel.deleteMilestone(selectedMilestone.id) },
                            onPinWidget = { style -> viewModel.pinWidget(selectedMilestone, style) }
                        )
                    } else {
                        HomeScreen(
                            state = state,
                            snackbarHostState = snackbarHostState,
                            onCreateClick = { viewModel.openCreateSheet() },
                            onSuggestionClick = { suggestion -> viewModel.openCreateSheet(suggestion) },
                            onFilterSelected = viewModel::selectFilter,
                            onOpenDetail = { milestone -> viewModel.openMilestoneDetail(milestone.id) },
                            onPinWidget = { milestone -> viewModel.openPinDialog(milestone) }
                        )
                    }
                }

                state.activeDraft?.let { draft ->
                    CreateEditMilestoneSheet(
                        initialDraft = draft,
                        onDismiss = viewModel::closeSheet,
                        onSave = { updated, openPin ->
                            viewModel.saveMilestone(updated, openPinAfterSave = openPin)
                        }
                    )
                }

                state.pinDialogMilestone?.let { milestone ->
                    WidgetPinDialog(
                        milestone = milestone,
                        onDismiss = viewModel::closePinDialog,
                        onConfirmPin = { style -> viewModel.pinWidget(milestone, style) }
                    )
                }

                if (state.showManualPinHelp) {
                    ManualPinHelpDialog(onDismiss = viewModel::dismissManualPinHelp)
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleWidgetDeepLink(intent)
    }

    override fun onResume() {
        super.onResume()
        viewModel.refreshTodayAndWidgets()
    }

    private fun handleWidgetDeepLink(intent: Intent?) {
        val milestoneId = intent?.getLongExtra(MilestoneWidgetUpdater.EXTRA_MILESTONE_ID, -1L) ?: -1L
        if (milestoneId > 0L) {
            viewModel.openMilestoneDetail(milestoneId)
        }
    }
}
