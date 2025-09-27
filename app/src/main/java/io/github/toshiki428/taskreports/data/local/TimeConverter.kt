package io.github.toshiki428.taskreports.data.local

import android.annotation.SuppressLint
import androidx.room.TypeConverter
import java.time.LocalTime

@SuppressLint("NewApi")
class TimeConverter {
    @TypeConverter
    fun fromTime(time: LocalTime): Long {
        return time.toSecondOfDay().toLong()
    }

    @TypeConverter
    fun toTime(timeMillis: Long): LocalTime {
        return LocalTime.ofSecondOfDay(timeMillis)
    }
}