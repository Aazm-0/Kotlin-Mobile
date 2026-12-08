package com.example.fragmentsviewmodel.fragments

import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import com.example.fragmentsviewmodel.data.MyViewModel
import com.example.fragmentsviewmodel.R
import com.example.fragmentsviewmodel.util.PageNavigator
import com.example.fragmentsviewmodel.util.formatDate
import com.google.android.material.chip.Chip

class NoteEntryFragment : Fragment() {

    private lateinit var viewModel: MyViewModel
    // we will store an image uri and the imageview that shows it
    private lateinit var defaultIcon: ImageView
    private lateinit var customIcon: ImageView
    private lateinit var iconText: TextView
    private lateinit var clearButton: Button
    private var selectedImageUri: Uri? = null

    // function that launches andrioids photo picker if not selected then image uri is just null
    // so now we attach this to a button and the uri to imahe view
    private val photoPickerLauncher =
        registerForActivityResult(ActivityResultContracts.PickVisualMedia()){
            uri ->
            if(uri != null){
                selectedImageUri = uri
                customIcon.setImageURI(uri)
                iconText.text = "Selected Icon For Notes"
                clearButton.visibility = View.VISIBLE
                defaultIcon.visibility = View.GONE
                customIcon.visibility = View.VISIBLE
            }
        }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {

        viewModel = ViewModelProvider(requireActivity())
            .get(MyViewModel::class.java)

        val view = inflater.inflate(
            R.layout.updatednoteentry_fragment,
            container,
            false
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
        // The image button
        val imageButton = view.findViewById<Button>(R.id.btn_choose_icon)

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
            viewModel.addNote(value.text.toString(), imageUri = selectedImageUri?.toString())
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

        return view
    }
}
