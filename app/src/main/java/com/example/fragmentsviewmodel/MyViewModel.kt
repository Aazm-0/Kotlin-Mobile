package com.example.fragmentsviewmodel

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel

class MyViewModel : ViewModel() {

    private val _value = MutableLiveData<String>()
    private val _date = MutableLiveData<String>()
    private val _notes = MutableLiveData<MutableList<Note>>()

    val value: MutableLiveData<String>
        get() = _value
    val date: MutableLiveData<String>
        get() = _date
    val notes: MutableLiveData<MutableList<Note>>
        get() = _notes

    init {
        _value.value = "default"
        _date.value = "00/00/00"
    }

    fun addNote(text: String) {
        val currentDate = _date.value ?: "00/00/00"

        _notes.value = (_notes.value ?: mutableListOf()).apply {
            add(Note(currentDate, text))
        }
    }
}

data class Note(var date: String , var text:String){

}