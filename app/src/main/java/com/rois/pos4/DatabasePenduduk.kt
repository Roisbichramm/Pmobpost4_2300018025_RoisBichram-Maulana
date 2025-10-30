package com.rois.pos4

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase


@Database(entities = [Penduduk::class], version = 1, exportSchema = false)
abstract class DatabasePenduduk : RoomDatabase() {
    abstract fun pendudukDao(): PendudukDao
    companion object {
        @Volatile
        private var INSTANCE: DatabasePenduduk? = null
        fun getDatabase(context: Context): DatabasePenduduk {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    DatabasePenduduk::class.java,
                    "db_penduduk"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
