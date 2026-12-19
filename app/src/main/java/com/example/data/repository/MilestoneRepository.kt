package com.example.data.repository

import android.content.Context
import com.example.data.local.MilestoneDao
import com.example.data.model.Milestone
import com.example.widget.MilestoneWidgetUpdater
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class MilestoneRepository(
    private val context: Context,
    private val dao: MilestoneDao
) {
    val allMilestones: Flow<List<Milestone>> = dao.observeAll().map { entities ->
        entities.map(Milestone::fromEntity)
    }

    fun observeMilestone(id: Long): Flow<Milestone?> = dao.observeById(id).map { entity ->
        entity?.let(Milestone::fromEntity)
    }

    suspend fun getAllOnce(): List<Milestone> = dao.getAllOnce().map(Milestone::fromEntity)

    suspend fun getById(id: Long): Milestone? = dao.getById(id)?.let(Milestone::fromEntity)

    suspend fun saveMilestone(milestone: Milestone): Long {
        val savedId = if (milestone.id == 0L) {
            dao.insert(milestone.toEntity())
        } else {
            dao.update(milestone.toEntity())
            milestone.id
        }
        MilestoneWidgetUpdater.updateWidgetsForMilestone(context, savedId)
        return savedId
    }

    suspend fun deleteMilestone(id: Long) {
        dao.deleteById(id)
        // Refresh widgets so any widget showing this deleted milestone prompts re-selection
        MilestoneWidgetUpdater.updateWidgetsForMilestone(context, id)
    }
}
