package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "focus_tasks")
data class FocusTaskEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0L,
  val title: String,
  val category: String,
  val estimatedPomodoros: Int = 1,
  val completedPomodoros: Int = 0,
  val isCompleted: Boolean = false,
  val createdAtMillis: Long = System.currentTimeMillis()
)
