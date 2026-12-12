package com.example.forwrd.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase


@Database(
    entities = [RunEntity::class, RouteEntity::class],
    version = 1,
    exportSchema = false
)
abstract class ForwrdDatabase : RoomDatabase() {
    abstract fun runDao() : RunDao

    companion object {
        @Volatile
        private var Instance: ForwrdDatabase?=null

        fun getDatabase(context: Context): ForwrdDatabase {
            return Instance?: synchronized(this) {
                //avoids making duplicate instances
                Instance ?: Room.databaseBuilder(
                    //using app context instead of activity context to avoid mem leaks
                    context.applicationContext,
                    ForwrdDatabase::class.java,
                    "forwrd_database"
                )
                    .build()
                    .also { Instance=it }
            }
        }
    }
}