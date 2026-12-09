package com.example.fragmentsviewmodel.fragments

import android.Manifest
import android.annotation.SuppressLint
import android.content.pm.PackageManager
import android.content.res.ColorStateList
import android.media.MediaPlayer
import android.media.MediaRecorder
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.view.LayoutInflater
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.RequiresApi
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import com.example.fragmentsviewmodel.data.MyViewModel
import com.example.fragmentsviewmodel.R
import com.example.fragmentsviewmodel.util.PageNavigator
import com.example.fragmentsviewmodel.util.formatAudioTime
import com.example.fragmentsviewmodel.util.formatDate
import com.google.android.material.button.MaterialButton
import com.google.android.material.card.MaterialCardView
import com.google.android.material.chip.Chip
import java.io.File

class NoteEntryFragment : Fragment() {

    // Okay now we need to variables one for storing recording files in cache
    // The other to play and create the file
    // This is teh one which can work on audio
    private var mediaRecorder: MediaRecorder? = null
    private var mediaPlayer: MediaPlayer? = null

    // This is pointer to cache for temporary storage
    private var audioFile: File? = null

    // Since we are holding a buttondown for audio we need a boolean to respond to action listener
    private var isRecording = false



    private lateinit var viewModel: MyViewModel

    // we will store an image uri and the imageview that shows it
    private lateinit var defaultIcon: ImageView
    private lateinit var customIcon: ImageView
    private lateinit var iconText: TextView
    private lateinit var clearButton: Button
    private var selectedImageUri: Uri? = null

    private lateinit var audioCard : MaterialCardView
    private lateinit var playButton: MaterialButton

    // function that launches andrioids photo picker if not selected then image uri is just null
    // so now we attach this to a button and the uri to imahe view
    private val photoPickerLauncher =
        registerForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
            if (uri != null) {
                selectedImageUri = uri
                customIcon.setImageURI(uri)
                iconText.text = "Selected Icon For Notes"
                clearButton.visibility = View.VISIBLE
                defaultIcon.visibility = View.GONE
                customIcon.visibility = View.VISIBLE
            }
        }

    // We will ask this when the audio button is pressed
    private val audioPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
            // Toast for pop up for asking for audio permission
            if (!granted) {
                Toast.makeText(
                    requireContext(),
                    "Microphone permission is required to record audio",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }


    // The purpouse for this to add to our button listener itt will initialize a file
    // in audio file in our cache and a media recorder object which will start after initializing
    // its attrivutes

    private fun startRecording() {
        // Because we need it to referenc enew file and it only does so iff its empty
        mediaPlayer?.release()
        mediaPlayer = null

        // And this is clean up in cache
        audioFile?.delete()
        audioFile = null
        playButton.setIconResource(R.drawable.baseline_play_arrow_24)
        // cache dir is temporary storage for audio file
        val recordingsDirectory = File(
            requireContext().cacheDir, "recordings"
        )
        // Create the directory if it doesn't exist
        if (!recordingsDirectory.exists()) {
            recordingsDirectory.mkdirs()
        }
        // Create the audio file
        audioFile = File(
            recordingsDirectory, "recording_${System.currentTimeMillis()}.m4a"
        )
        val recorder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            MediaRecorder(requireContext())
        } else {
            @Suppress("DEPRECATION")
            MediaRecorder()
        }
        recorder.apply {
            // Where to take audio from
            setAudioSource(MediaRecorder.AudioSource.MIC)
            setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
            setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
            setOutputFile(audioFile!!.absolutePath)
            prepare()
            start()
        }
        isRecording = true
        mediaRecorder = recorder
    }

    // Now we will have a stop recording which will use refference to mediaRecorder created in startRecording
    private fun stopRecording() {
        val recorder = mediaRecorder ?: return

        try {
            recorder.stop()
        } catch (e: RuntimeException) {
            // Recording was too short or failed. Thiss will delete the file so if audio files too short to count ewe dont store them
            audioFile?.delete()
            audioFile = null

        } finally {
            recorder.release()
            mediaRecorder = null
            isRecording = false
            if (audioFile != null && audioFile!!.exists()) {
                audioCard.visibility = View.VISIBLE
            }
        }
    }

    private fun playPauseRecording(audioTime: TextView) {
        val file = audioFile ?: return

        // If audio is already playing, pause it
        if (mediaPlayer?.isPlaying == true) {
            mediaPlayer?.pause()
            playButton.setIconResource(R.drawable.baseline_play_arrow_24)
            return
        }
        // Create a player if one doesn't exist yet
        if (mediaPlayer == null) {
            mediaPlayer = MediaPlayer().apply {
                setDataSource(file.absolutePath)
                prepare()
                audioTime.text = "0:00 / ${formatAudioTime(duration)}"
                setOnCompletionListener {
                    it.seekTo(0)
                    playButton.setIconResource(R.drawable.baseline_play_arrow_24)
                }
            }
        }
        mediaPlayer?.start()
        playButton.setIconResource(R.drawable.baseline_pause_24)
    }

    private fun clearRecording() {
        // Release the player
        mediaPlayer?.release()
        mediaPlayer = null

        // Delete the audio file
        audioFile?.delete()
        audioFile = null

        // Hide the preview card
        audioCard.visibility = View.GONE
    }

    // we will need to create file directory copy the cache file into real file directory
    private fun saveAudioPermenantly(): String?{
        val temporaryFile = audioFile   ?: return null
        val audioDirectory = File(requireContext().filesDir,"audio")
        if(!audioDirectory.exists()) audioDirectory.mkdirs()
        val permenantFile = File(audioDirectory,temporaryFile.name)
        temporaryFile.copyTo(permenantFile,overwrite = true)
        temporaryFile.delete()
        audioFile = null
        return permenantFile.absolutePath
    }

    // All the ui associated data  reset after a note is sent and media players stopped
    private fun resetNoteEntry(value: EditText, audioTime: TextView) {
        // 1. Release MediaPlayer
        mediaPlayer?.release()
        mediaPlayer = null
        // 2. Release MediaRecorder if still active
        if (isRecording) {
            try {
                mediaRecorder?.stop()
            } catch (e: RuntimeException) {
                // Ignore recording errors during cleanup
            }
        }
        mediaRecorder?.release()
        mediaRecorder = null
        isRecording = false
        // 3. Clear temporary audio file
        audioFile?.delete()
        audioFile = null
        // 4. Hide audio preview
        audioCard.visibility = View.GONE
        audioTime.text = "0:00 / 0:00"
        playButton.setIconResource(R.drawable.baseline_play_arrow_24)
        // 5. Clear note text
        value.text.clear()
        // 6. Reset image preview
        selectedImageUri = null
        customIcon.setImageDrawable(null)
        customIcon.visibility = View.GONE
        defaultIcon.visibility = View.VISIBLE
        iconText.text = "Choose Icon"
        clearButton.visibility = View.GONE
    }

    @SuppressLint("ClickableViewAccessibility")
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View? {

        viewModel = ViewModelProvider(requireActivity()).get(MyViewModel::class.java)

        val view = inflater.inflate(
            R.layout.updatednoteentry1_fragment, container, false
        )

        val myNotesNavBtn = view.findViewById<Button>(R.id.btn_header_my_notes3)
        val value = view.findViewById<EditText>(R.id.et_note_body)
        val dateText = view.findViewById<Chip>(R.id.chip_selected_date)
        val button = view.findViewById<Button>(R.id.btn_save_note)
        val clrButton = view.findViewById<Button>(R.id.btn_clear)
        // The image presenter
        defaultIcon = view.findViewById(R.id.iv_entry_default_icon)
        customIcon = view.findViewById(R.id.iv_entry_custom_icon)
        iconText = view.findViewById<TextView>(R.id.tv_entry_icon_label)
        clearButton = view.findViewById<Button>(R.id.btn_clear_icon)
        val audioTime = view.findViewById<TextView>(
            R.id.tv_preview_audio_time
        )
        // The image button
        val imageButton = view.findViewById<Button>(R.id.btn_choose_icon)

        audioCard = view.findViewById<MaterialCardView>(R.id.card_audio_preview)
        val audioButtonRecord = view.findViewById<Button>(R.id.btn_record_audio)
        playButton = view.findViewById<MaterialButton>(R.id.btn_preview_audio_play)
        val deleteAudioButton = view.findViewById<Button>(R.id.btn_delete_audio)

        imageButton.setOnClickListener {
            photoPickerLauncher.launch(
                PickVisualMediaRequest(
                    ActivityResultContracts.PickVisualMedia.ImageOnly
                )
            )
        }

        viewModel.date.observe(viewLifecycleOwner) { newValue ->
            dateText.text = formatDate(newValue)
        }
        button.setOnClickListener {
            val savedAudioPath = saveAudioPermenantly()
            viewModel.addNote(value.text.toString(), imageUri = selectedImageUri?.toString(), audioPath = savedAudioPath)
            resetNoteEntry(value,audioTime)
        }
        clrButton.setOnClickListener {
            value.setText("")
        }
        myNotesNavBtn.setOnClickListener {
            (requireActivity() as PageNavigator).navigateToPage(2)
        }
        dateText.setOnClickListener {
            (requireActivity() as PageNavigator).navigateToPage(0)
        }
        clearButton.setOnClickListener {
            selectedImageUri = null
            iconText.text = "Choose Icon"
            clearButton.visibility = View.GONE
            defaultIcon.visibility = View.VISIBLE
            customIcon.visibility = View.GONE
        }

        audioButtonRecord.setOnTouchListener { _, event ->
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    // Pops a permisision window initially once allowed doesnt pop up again
                    val permissionGranted = ContextCompat.checkSelfPermission(
                        requireContext(), Manifest.permission.RECORD_AUDIO
                    ) == PackageManager.PERMISSION_GRANTED

                    if (permissionGranted) {
                        audioButtonRecord.backgroundTintList =
                            ColorStateList.valueOf(
                                ContextCompat.getColor(requireContext(), R.color.daybook_primary_pressed)
                            )
                        startRecording()
                    } else {
                        audioPermissionLauncher.launch(
                            Manifest.permission.RECORD_AUDIO
                        )
                    }
                    true
                }
                MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                    if (isRecording) {
                        audioButtonRecord.backgroundTintList =
                            ColorStateList.valueOf(
                                ContextCompat.getColor(requireContext(), R.color.daybook_on_primary)
                            )
                        stopRecording()
                    }
                    true
                }
                else -> false
            }
        }

        playButton.setOnClickListener { playPauseRecording(audioTime) }
        deleteAudioButton.setOnClickListener { clearRecording() }

        return view
    }
    override fun onDestroyView() {
        mediaPlayer?.release()
        mediaPlayer = null

        super.onDestroyView()
    }
}
