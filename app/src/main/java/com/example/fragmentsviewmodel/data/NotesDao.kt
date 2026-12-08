package com.example.fragmentsviewmodel.data

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query

@Dao
interface NotesDao {
//    This is used to define the function on the database so selection and insertionn fo rus

    // Like async and await because it takes time to talk to database so dont block up thread
    @Insert
    suspend fun insert(note:Note)

    // Fetching all the notes not in suspend because continuously sends out values
    @Query("SELECT * FROM notes ORDER BY id ASC")
    fun getAll(): LiveData<List<Note>>
}