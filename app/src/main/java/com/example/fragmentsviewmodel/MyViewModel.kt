package com.example.fragmentsviewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel

data class Note(val date: String, val text: String)

class MyViewModel : ViewModel() {

    private val _date = MutableLiveData("00/00/00")
    val date: LiveData<String> = _date

    private val _notes = MutableLiveData<List<Note>>(emptyList())
    val notes: LiveData<List<Note>> = _notes

    fun setDate(newDate: String) {
        _date.value = newDate
    }

    // Here the notes appends the date value from the model here not the actual file thus
    fun addNote(text: String) {
        _notes.value = _notes.value.orEmpty() + Note(_date.value.orEmpty(), text)
    }
}