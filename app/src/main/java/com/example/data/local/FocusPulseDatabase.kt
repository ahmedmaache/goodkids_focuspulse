package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
  entities = [FocusTaskEntity::class, FocusSessionEntity::class],
  version = 1,
  exportSchema = false
)
abstract class FocusPulseDatabase : RoomDatabase() {
  abstract fun focusTaskDao(): FocusTaskDao
  abstract fun focusSessionDao(): FocusSessionDao

  companion object {
    @Volatile
    private var instance: FocusPulseDatabase? = null

    fun getInstance(context: Context): FocusPulseDatabase {
      return instance ?: synchronized(this) {
        instance ?: Room.databaseBuilder(
          context.applicationContext,
          FocusPulseDatabase::class.java,
          "focus_pulse_db"
        ).build().also { instance = it }
      }
    }
  }
}
