package com.example.fragmentsviewmodel.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

// The table inside the database version and version control = false
// The evrsion of database changed cause schema changed now date
// Version 3 audio files
@Database(entities = [Note::class], version = 3, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    // The methods
    abstract fun noteDao(): NotesDao

    // This is an important concept we are making a singleton no mutable from multiple
    // THreads access to the database
    companion object {
        @Volatile private var instance: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "notes.db"
                ).build().also { instance = it }
            }
    }
}