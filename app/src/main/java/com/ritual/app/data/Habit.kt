package com.ritual.app.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "habits")
data class Habit(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val name: String,
    val emoji: String,
    val createdAt: Long,
    val currentStage: Int = 1,
    val lastCompletedDate: String? = null,
    val streakCount: Int = 0
)
