package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverter
import androidx.room.TypeConverters

class VideoConverters {
    @TypeConverter
    fun fromSourceType(type: VideoSourceType): String = type.name

    @TypeConverter
    fun toSourceType(value: String): VideoSourceType =
        runCatching { VideoSourceType.valueOf(value) }.getOrDefault(VideoSourceType.LOCAL)
}

@Database(
    entities = [VideoItemEntity::class],
    version = 1,
    exportSchema = false
)
@TypeConverters(VideoConverters::class)
abstract class VitroDatabase : RoomDatabase() {
    abstract fun videoDao(): VideoDao

    companion object {
        @Volatile
        private var INSTANCE: VitroDatabase? = null

        fun getInstance(context: Context): VitroDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    VitroDatabase::class.java,
                    "vitrox_media.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
