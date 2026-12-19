package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.DateUtils
import com.example.data.model.Milestone
import com.example.data.model.QuickSuggestion
import com.example.ui.components.EmptyMilestonesView
import com.example.ui.components.FeaturedHeroCard
import com.example.ui.components.MilestoneRowCard
import com.example.ui.viewmodel.CountdownUiState
import com.example.ui.viewmodel.MilestoneFilter

@Composable
fun HomeScreen(
    state: CountdownUiState,
    snackbarHostState: SnackbarHostState,
    onCreateClick: () -> Unit,
    onSuggestionClick: (QuickSuggestion) -> Unit,
    onFilterSelected: (MilestoneFilter) -> Unit,
    onOpenDetail: (Milestone) -> Unit,
    onPinWidget: (Milestone) -> Unit
) {
    val upcomingCount = state.allMilestones.count { it.daysRemaining(state.todayEpochDay) >= 0 }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets.safeDrawing,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        floatingActionButton = {
            if (state.allMilestones.isNotEmpty()) {
                ExtendedFloatingActionButton(
                    onClick = onCreateClick,
                    icon = { Icon(Icons.Rounded.Add, contentDescription = null) },
                    text = { Text(stringResource(R.string.home_fab_create)) },
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier.testTag("create_milestone_fab")
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 640.dp),
                contentPadding = PaddingValues(
                    start = 20.dp,
                    end = 20.dp,
                    top = 14.dp,
                    bottom = 104.dp
                ),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Editorial Top Header
                item(key = "header") {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = DateUtils.formatTodayHeader(state.todayEpochDay).uppercase(),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = stringResource(R.string.app_name),
                                style = MaterialTheme.typography.headlineLarge,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            if (state.allMilestones.isNotEmpty()) {
                                Surface(
                                    shape = RoundedCornerShape(100.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Widgets,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Text(
                                            text = "${state.totalPinnedWidgets} tiện ích",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = if (state.allMilestones.isEmpty()) {
                                stringResource(R.string.home_subtitle_empty)
                            } else {
                                "$upcomingCount mốc sắp tới • Tổng ${state.allMilestones.size} điểm mốc"
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                // Empty State
                if (!state.isLoading && state.allMilestones.isEmpty()) {
                    item(key = "empty_state") {
                        Spacer(modifier = Modifier.height(6.dp))
                        EmptyMilestonesView(
                            onCreateClick = onCreateClick,
                            onSuggestionClick = onSuggestionClick
                        )
                    }
                } else if (state.allMilestones.isNotEmpty()) {
                    // Featured Hero Milestone
                    val featured = state.featuredMilestone
                    if (featured != null && state.selectedFilter == MilestoneFilter.ALL) {
                        item(key = "featured_hero") {
                            AnimatedVisibility(
                                visible = true,
                                enter = fadeIn() + slideInVertically { it / 6 }
                            ) {
                                FeaturedHeroCard(
                                    milestone = featured,
                                    todayEpochDay = state.todayEpochDay,
                                    pinnedCount = state.widgetCounts[featured.id] ?: 0,
                                    onOpenDetail = { onOpenDetail(featured) },
                                    onPinWidget = { onPinWidget(featured) }
                                )
                            }
                        }
                    }

                    // Filter Chips Row
                    item(key = "filters") {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            MilestoneFilter.entries.forEach { filter ->
                                val selected = state.selectedFilter == filter
                                FilterChip(
                                    selected = selected,
                                    onClick = { onFilterSelected(filter) },
                                    label = {
                                        Text(
                                            text = filter.labelVi,
                                            style = MaterialTheme.typography.labelMedium
                                        )
                                    },
                                    shape = RoundedCornerShape(100.dp),
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                        selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                                    ),
                                    modifier = Modifier.testTag("filter_chip_${filter.name.lowercase()}")
                                )
                            }
                        }
                    }

                    // Section header
                    item(key = "section_title") {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = stringResource(R.string.home_upcoming_section),
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Text(
                                text = "Chạm biểu tượng ghim để tạo tiện ích",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    // Filtered list
                    if (state.filteredMilestones.isEmpty()) {
                        item(key = "filter_empty") {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(
                                        MaterialTheme.colorScheme.surface,
                                        RoundedCornerShape(20.dp)
                                    )
                                    .padding(24.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = stringResource(R.string.home_filter_empty),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    } else {
                        itemsIndexed(
                            items = state.filteredMilestones,
                            key = { _, item -> item.id }
                        ) { _, milestone ->
                            MilestoneRowCard(
                                milestone = milestone,
                                todayEpochDay = state.todayEpochDay,
                                pinnedCount = state.widgetCounts[milestone.id] ?: 0,
                                onOpenDetail = { onOpenDetail(milestone) },
                                onPinWidget = { onPinWidget(milestone) }
                            )
                        }
                    }
                }
            }
        }
    }
}
