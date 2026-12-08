package com.example.fragmentsviewmodel.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import com.example.fragmentsviewmodel.data.MyViewModel
import com.example.fragmentsviewmodel.R
import com.example.fragmentsviewmodel.util.PageNavigator
import com.example.fragmentsviewmodel.util.formatDate
import com.google.android.material.chip.Chip

class NoteEntryFragment : Fragment() {

    private lateinit var viewModel: MyViewModel

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {

        viewModel = ViewModelProvider(requireActivity())
            .get(MyViewModel::class.java)

        val view = inflater.inflate(
            R.layout.noteentry_fragment,
            container,
            false
        )

        val myNotesNavBtn = view.findViewById<Button>(R.id.btn_header_my_notes3)
        val value = view.findViewById<EditText>(R.id.et_note_body)
        val dateText = view.findViewById<Chip>(R.id.chip_selected_date)
        val button = view.findViewById<Button>(R.id.btn_save_note)
        val clrButton = view.findViewById<Button>(R.id.btn_clear)

        viewModel.date.observe(viewLifecycleOwner) { newValue ->
            dateText.text = formatDate(newValue)
        }
        button.setOnClickListener {
            viewModel.addNote(value.text.toString())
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


        return view
    }
}
