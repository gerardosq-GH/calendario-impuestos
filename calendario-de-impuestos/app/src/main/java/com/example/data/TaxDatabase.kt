package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [Tax::class], version = 2, exportSchema = false)
abstract class TaxDatabase : RoomDatabase() {
    abstract val taxDao: TaxDao

    companion object {
        @Volatile
        private var INSTANCE: TaxDatabase? = null

        fun getDatabase(context: Context): TaxDatabase {
            return INSTANCE ?: synchronized(this) {
                val isTest = try {
                    Class.forName("org.robolectric.Robolectric")
                    true
                } catch (e: Throwable) {
                    false
                }

                val builder = if (isTest) {
                    Room.inMemoryDatabaseBuilder(
                        context.applicationContext,
                        TaxDatabase::class.java
                    )
                } else {
                    Room.databaseBuilder(
                        context.applicationContext,
                        TaxDatabase::class.java,
                        "tax_database"
                    )
                }

                val instance = builder
                    .allowMainThreadQueries()
                    .fallbackToDestructiveMigration(true)
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
