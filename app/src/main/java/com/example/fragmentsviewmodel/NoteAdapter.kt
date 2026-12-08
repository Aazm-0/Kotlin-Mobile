package com.example.fragmentsviewmodel

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.fragmentsviewmodel.data.Note
import com.example.fragmentsviewmodel.util.formatDate


// We are going to create an empty functin which our Notelist fragment is goign to decide what to do  with
class NoteAdapter(private val onNoteClick: (Note) -> Unit) : ListAdapter<Note, NoteAdapter.NoteViewHolder>(DiffCallback) {


    // Passed it to our noteviewholder class that makes the individual layout
    // Now we can define th elogic for each note item click outside int he note list fragment adapter definitiion
    class NoteViewHolder(itemView: View,
        private val onNoteClick: (Note) -> Unit) : RecyclerView.ViewHolder(itemView) {
        private val date: TextView = itemView.findViewById(R.id.tv_note_date)
        private val text: TextView = itemView.findViewById(R.id.tv_note_preview)

        fun bind(note: Note) {
            date.text = formatDate( note.date)
            text.text = note.text

            itemView.setOnClickListener { onNoteClick(note) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): NoteViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.noteitem_layout, parent, false)
        return NoteViewHolder(view,onNoteClick)
    }

    override fun onBindViewHolder(holder: NoteViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    private object DiffCallback : DiffUtil.ItemCallback<Note>() {
        // Notes have no ID, so identity falls back to equality
        override fun areItemsTheSame(old: Note, new: Note) = old.id == new.id
        override fun areContentsTheSame(old: Note, new: Note) = old == new
    }
}