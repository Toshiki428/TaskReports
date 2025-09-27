package io.github.toshiki428.taskreports.data.local

import android.annotation.SuppressLint
import androidx.room.TypeConverter
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

@SuppressLint("NewApi")
class DateConverter {
    @TypeConverter
    fun fromDate(date: LocalDate): Long {
        return date.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
    }

    @TypeConverter
    fun toDate(millis: Long): LocalDate {
        return Instant.ofEpochMilli(millis).atZone(ZoneId.systemDefault()).toLocalDate()
    }
}