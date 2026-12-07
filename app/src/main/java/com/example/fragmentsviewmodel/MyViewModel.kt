package com.example.fragmentsviewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.coroutines.launch

// This defines a single table in our database
@Entity(tableName = "notes")
data class Note(
//    Auto generates the primary keys for table
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val date: String,
    val text: String
)

class MyViewModel(application: Application) : AndroidViewModel(application) {
    // Now we will link our database to our viewmodel since it is the one supplying the data
    // Now we can use the methods
    private val dao = AppDatabase.getInstance(application).noteDao()
    private val _date = MutableLiveData("00/00/00")
    val date: LiveData<String> = _date
//    private val _notes = MutableLiveData<List<Note>>(emptyList())
//    val notes: LiveData<List<Note>> = _notes
    // Now we will get the notes from the database
    val notes: LiveData<List<Note>> = dao.getAll()

    fun setDate(newDate: String) {
        _date.value = newDate
    }

    // Here the notes appends the date value from the model here not the actual file thus
    fun addNote(text: String) {
        val note = Note(date = _date.value.orEmpty(), text = text)
        viewModelScope.launch { dao.insert(note) }
    }
}