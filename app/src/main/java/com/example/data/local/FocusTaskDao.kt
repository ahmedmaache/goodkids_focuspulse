package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface FocusTaskDao {
  @Query("SELECT * FROM focus_tasks ORDER BY isCompleted ASC, createdAtMillis DESC")
  fun observeAllTasks(): Flow<List<FocusTaskEntity>>

  @Query("SELECT * FROM focus_tasks WHERE id = :taskId LIMIT 1")
  suspend fun getTaskById(taskId: Long): FocusTaskEntity?

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertTask(task: FocusTaskEntity): Long

  @Update
  suspend fun updateTask(task: FocusTaskEntity)

  @Query("UPDATE focus_tasks SET completedPomodoros = completedPomodoros + 1 WHERE id = :taskId")
  suspend fun incrementCompletedPomodoro(taskId: Long)

  @Query("UPDATE focus_tasks SET isCompleted = :completed WHERE id = :taskId")
  suspend fun setTaskCompleted(taskId: Long, completed: Boolean)

  @Query("DELETE FROM focus_tasks WHERE id = :taskId")
  suspend fun deleteTaskById(taskId: Long)

  @Query("DELETE FROM focus_tasks WHERE isCompleted = 1")
  suspend fun clearCompletedTasks()
}
