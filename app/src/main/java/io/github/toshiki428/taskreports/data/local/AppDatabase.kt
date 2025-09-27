package io.github.toshiki428.taskreports.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import io.github.toshiki428.taskreports.DATABASE_NAME
import io.github.toshiki428.taskreports.DATABASE_VERSION

@Database(entities = [Report::class], version = DATABASE_VERSION)
@TypeConverters(DateConverter::class, TimeConverter::class,DateTimeConverter::class)
abstract class AppDatabase: RoomDatabase() {
    abstract fun reportDAO(): ReportDAO

    companion object {
        private var _instance:AppDatabase? = null
        fun getDatabase(context: Context): AppDatabase {
            if (_instance == null) {
                _instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    DATABASE_NAME
                ).build()
            }
            return _instance!!
        }
    }
}