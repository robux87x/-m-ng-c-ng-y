package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "milestones")
data class MilestoneEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val title: String,
    val targetEpochDay: Long,
    val startEpochDay: Long,
    val categoryName: String,
    val paletteName: String,
    val note: String = "",
    val repeatYearly: Boolean = false,
    val createdAtMillis: Long = System.currentTimeMillis(),
    val customColorArgb: Int? = null,
    val backgroundImagePath: String? = null
)
