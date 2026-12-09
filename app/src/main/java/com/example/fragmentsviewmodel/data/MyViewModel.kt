package com.example.fragmentsviewmodel.data

import android.app.Application
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MediatorLiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter

// This defines a single table in our database
@Entity(tableName = "notes")
data class Note(
//    Auto generates the primary keys for table
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val date: String,
    val text: String,
    val imageUri:String? = null,
    val audioPath:String? = null
)

// Store it as time starts in the begining
data class DateRange(
    val startDate: String,
    val endDate: String
) {}

@RequiresApi(Build.VERSION_CODES.O)
class MyViewModel(application: Application) : AndroidViewModel(application) {
    // Now we will link our database to our viewmodel since it is the one supplying the data
    // Now we can use the methods
    private val dao = AppDatabase.getInstance(application).noteDao()
    private val _date = MutableLiveData("00/00/00")
    private val _dateFilter = MutableLiveData<DateRange?>()
    private val _searchQuery = MutableLiveData<String>("")
    private val _filteredNotes = MediatorLiveData<List<Note>>()


    val date: LiveData<String> = _date

    //    private val _notes = MutableLiveData<List<Note>>(emptyList())
//    val notes: LiveData<List<Note>> = _notes
    // Now we will get the notes from the database
    val notes: LiveData<List<Note>> = dao.getAll()
    val dateFilter: LiveData<DateRange?> = _dateFilter
    val searchQuery: LiveData<String> = _searchQuery
    val filteredNotes: LiveData<List<Note>>  = _filteredNotes

//    runs when object is created we are basically gonna make an observer dependant on three other observers
    // This will run the update notes again and again and filter will happen each time
    // when we submit this to the adaptor it will recreate the list effiiciently
    init{
        _filteredNotes.addSource(notes){updateFilteredNotes()}
        _filteredNotes.addSource(_searchQuery){updateFilteredNotes()}
        _filteredNotes.addSource(_dateFilter){updateFilteredNotes()}
    }
    fun setDate(newDate: String) {
        _date.value = newDate
    }

    // Here the notes appends the date value from the model here not the actual file thus
    fun addNote(text: String,imageUri: String?,audioPath: String?) {
        val note = Note(date = _date.value.orEmpty(), text = text, imageUri = imageUri, audioPath = audioPath)
        viewModelScope.launch { dao.insert(note) }
    }

    fun setDateFilter(startDate: String, endDate: String) {
        _dateFilter.value = DateRange(startDate, endDate)
    }

    fun clearDateFilter() {
        _dateFilter.value = null

    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    // The filtering method for the notes
    @RequiresApi(Build.VERSION_CODES.O)
    fun filterNotes(
        notes: List<Note>,
        query: String, dateFilter: DateRange?

    ): List<Note> {
        return notes.filter { note ->
            // First the contains of the string in the notes simply
            val matchesData = query.isBlank() || note.text.contains(query, ignoreCase = true)

            //Now we will first change dates to same format then convert into Date then check if they exist between it
            val matchesDate = if (dateFilter != null) {
                val noteDateNow = LocalDate.parse(
                    note.date.replace("/", "-"), DateTimeFormatter.ofPattern("yyyy-M-d")
                )
                val startDate = LocalDate.parse(dateFilter.startDate)
                val endDate = LocalDate.parse(dateFilter.endDate)

                // Gives us boolean true if both true because and requires both to be true
                !noteDateNow.isBefore(startDate) && !noteDateNow.isAfter(endDate)
            } else {
                true
            }
            matchesDate && matchesData
        }
    }

    @RequiresApi(Build.VERSION_CODES.O)
    private fun updateFilteredNotes(){
        _filteredNotes.value = filterNotes(
            notes.value.orEmpty(),
            _searchQuery.value.orEmpty(),
            _dateFilter.value
        )
    }

    // We arent going to pass whole object in detail fragment just its id so this going to fetch it back
    fun getFilteredNote(noteId: Long): Note?{
        return notes.value?.find { note -> note.id == noteId }
    }

    // Deletion of the node
    fun deleteNode(note:Note){
        viewModelScope.launch{
            dao.deleteNote(note)
        }
    }

    // Updation of note
    fun updateNote(note:Note){
        viewModelScope.launch {
            dao.updateNote(note)
        }
    }
}