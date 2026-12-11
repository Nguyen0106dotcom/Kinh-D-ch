package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [DivinationReadingEntity::class, HexagramBookmarkEntity::class],
    version = 1,
    exportSchema = false
)
abstract class KinhDichDatabase : RoomDatabase() {
    abstract fun kinhDichDao(): KinhDichDao

    companion object {
        @Volatile
        private var INSTANCE: KinhDichDatabase? = null

        fun getInstance(context: Context): KinhDichDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    KinhDichDatabase::class.java,
                    "kinh_dich_local.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
