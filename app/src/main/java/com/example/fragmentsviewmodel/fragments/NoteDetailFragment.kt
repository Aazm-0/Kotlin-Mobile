package com.example.fragmentsviewmodel.fragments

import android.media.MediaPlayer
import android.os.Build
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.annotation.RequiresApi
import androidx.core.net.toUri
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import com.example.fragmentsviewmodel.R
import com.example.fragmentsviewmodel.data.MyViewModel
import com.example.fragmentsviewmodel.util.formatAudioTime
import com.example.fragmentsviewmodel.util.formatDate
import com.google.android.material.button.MaterialButton
import com.google.android.material.card.MaterialCardView
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textview.MaterialTextView
import java.io.File

class NoteDetailFragment : Fragment() {
    // Use same view model from as name list so same data sharing
    private val viewModel: MyViewModel by activityViewModels()

    // THe media player
    private var mediaPlayer: MediaPlayer? = null

    companion object {
        // This is going to be the key whch can then be retrived in the actual fragment to retrieve the data
        private const val NOTE_ID = "note_id"

        // This crates a seperate detail for fragment one fragment multiple detail and atttaches the NoteId to it
        fun newInstance(noteId: Long): NoteDetailFragment {
            val fragment = NoteDetailFragment()
            fragment.arguments = Bundle().apply {
                putLong(NOTE_ID, noteId)
            }
            return fragment
        }

    }

    private fun playPauseRecording(file: File,playButton: MaterialButton,audioTime: TextView) {
        if (mediaPlayer?.isPlaying == true) {
            mediaPlayer?.pause()
            playButton.setIconResource(R.drawable.baseline_play_arrow_24)
            return
        }

        if (mediaPlayer == null) {
            mediaPlayer = MediaPlayer().apply {
                setDataSource(file.absolutePath)
                prepare()

                val totalDuration = duration
                audioTime.text = "0:00 / ${formatAudioTime(totalDuration)}"
                setOnCompletionListener {
                    it.seekTo(0)
                    playButton.setIconResource(R.drawable.baseline_play_arrow_24)
                }
            }
        }

        mediaPlayer?.start()
        playButton.setIconResource(R.drawable.baseline_pause_24)
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(
            R.layout.updatednotedetail1_fragment,
            container,
            false
        )
    }

    // Here we have the fragment details which we get and will be differrent for each note
    // like [:id]
    @RequiresApi(Build.VERSION_CODES.O)
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        var dateText = view.findViewById<TextView>(R.id.tv_note_date)
        var noteText = view.findViewById<TextView>(R.id.tv_note_content)
        val textViewDuration = view.findViewById<TextView>(R.id.tv_detail_audio_duration)

        // Get the note id from our arg
        val noteId = requireArguments().getLong(NOTE_ID)
        // Button which calls back the fragment
        val backButton = view.findViewById<Button>(R.id.btn_back)
        val deleteButton = view.findViewById<Button>(R.id.btn_delete_note)
        val editButton = view.findViewById<MaterialButton>(R.id.btn_edit_note)
        val editNoteText = view.findViewById<TextInputEditText>(R.id.et_note_content)
        val pausePlayBtn = view.findViewById<MaterialButton>(R.id.btn_detail_audio_play)

        val defaultIcon = view.findViewById<ImageView>(R.id.iv_detail_default_icon)
        val custom = view.findViewById<ImageView>(R.id.iv_detail_custom_icon)
        val audioView = view.findViewById<MaterialCardView>(R.id.card_detail_audio)

        // Toggle for isEditing or not
        var isEditing = false

        // Get data from the model not database for now
        val note = viewModel.getFilteredNote(noteId)
        backButton.setOnClickListener {
            parentFragmentManager.popBackStack()
        }
        // All logic only works if note is retrieved other than back button
        if(note != null){
            noteText.text = note.text
            dateText.text = formatDate(note.date)

            val audioPath = note.audioPath
            if(note.audioPath !=null){
                val audioFile = File(audioPath)
                if(audioFile.exists()){
                    audioView.visibility = View.VISIBLE

                    val player = MediaPlayer()
                    player.setDataSource(audioFile.absolutePath)
                    player.prepare()

                    textViewDuration.text =
                        "0:00 / ${formatAudioTime(player.duration)}"

                    player.release()

                    pausePlayBtn.setOnClickListener {
                        playPauseRecording(audioFile, pausePlayBtn, textViewDuration)
                    }
                }
            }


            if(note.imageUri !=null){
                defaultIcon.visibility = View.GONE
                custom.setImageURI(note.imageUri.toUri())
                custom.visibility = View.VISIBLE
            }


            deleteButton.setOnClickListener {
            viewModel.deleteNode(note)
                parentFragmentManager.popBackStack()
            }
        editButton.setOnClickListener {
            if(!isEditing){
                // Get the orignal text
                editNoteText.setText(noteText.text)
                // make the orignal text area innvisible and the editable visible
                noteText.visibility = View.GONE
                editNoteText.visibility = View.VISIBLE

                // Change the icon and text
                editButton.text = "Save Note"
                editButton.setIconResource(R.drawable.baseline_save_24)
                isEditing = true

            } else{
                // Change back to orignal
                val updatedText = editNoteText.text.toString()
                // Create an updated version of the existing note
                val updatedNote = note.copy(text = updatedText)
                // Update the Room database
                viewModel.updateNote(updatedNote)
                // Update the displayed text
                noteText.text = updatedText
                noteText.visibility = View.VISIBLE
                editNoteText.visibility = View.GONE
                editButton.text = "Edit Note"
                editButton.setIconResource(R.drawable.baseline_edit_24)
                isEditing = false
            }
            }


    }}

    override fun onDestroyView() {
        mediaPlayer?.release()
        mediaPlayer = null
        super.onDestroyView()
    }
}