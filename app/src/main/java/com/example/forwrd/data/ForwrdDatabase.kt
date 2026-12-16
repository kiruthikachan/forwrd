package com.example.forwrd.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase


@Database(
    entities = [RunEntity::class, RouteEntity::class, GoalEntity::class],
    version = 2,
    exportSchema = false
)
abstract class ForwrdDatabase : RoomDatabase() {
    abstract fun runDao() : RunDao

    companion object {
        @Volatile
        private var Instance: ForwrdDatabase?=null

        private val MIGRATION_1_2 = object : Migration(1,2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "CREATE TABLE goals (" +
                    "userId TEXT NOT NULL PRIMARY KEY, " +
                    "distanceMiles REAL NOT NULL, " +
                    "period TEXT NOT NULL)"
                )
            }
        }
        fun getDatabase(context: Context): ForwrdDatabase {
            return Instance?: synchronized(this) {
                //avoids making duplicate instances
                Instance ?: Room.databaseBuilder(
                    //using app context instead of activity context to avoid mem leaks
                    context.applicationContext,
                    ForwrdDatabase::class.java,
                    "forwrd_database"
                )
                    .addMigrations(MIGRATION_1_2)
                    .build()
                    .also { Instance=it }
            }
        }
    }
}