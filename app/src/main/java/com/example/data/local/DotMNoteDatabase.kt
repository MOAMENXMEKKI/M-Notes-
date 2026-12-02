package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
  entities = [ExerciseEntity::class, SupplyEntity::class],
  version = 2,
  exportSchema = false,
)
abstract class DotMNoteDatabase : RoomDatabase() {
  abstract fun dotMNoteDao(): DotMNoteDao

  companion object {
    @Volatile private var instance: DotMNoteDatabase? = null

    private val MIGRATION_1_2 =
      object : Migration(1, 2) {
        override fun migrate(db: SupportSQLiteDatabase) {
          db.execSQL("ALTER TABLE exercises ADD COLUMN sortOrder INTEGER NOT NULL DEFAULT 0")
          db.execSQL("ALTER TABLE supplies ADD COLUMN sortOrder INTEGER NOT NULL DEFAULT 0")
        }
      }

    fun getInstance(context: Context): DotMNoteDatabase {
      return instance
        ?: synchronized(this) {
          instance
            ?: Room.databaseBuilder(
                context.applicationContext,
                DotMNoteDatabase::class.java,
                "dotm_note.db",
              )
              .addMigrations(MIGRATION_1_2)
              .build()
              .also { instance = it }
        }
    }
  }
}
