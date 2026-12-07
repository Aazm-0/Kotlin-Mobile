
package com.example.fragmentsviewmodel

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider

class Page1Fragment : Fragment() {

    private lateinit var viewModel: MyViewModel

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {

        viewModel = ViewModelProvider(requireActivity())
            .get(MyViewModel::class.java)

        val view = inflater.inflate(
            R.layout.page1_fragment,
            container,
            false
        )

        val value = view.findViewById<EditText>(R.id.editValue)
        val dateText = view.findViewById<TextView>(R.id.textView_Date)
        val button = view.findViewById<Button>(R.id.vButton)
        val clrButton = view.findViewById<Button>(R.id.btnClear)

        viewModel.date.observe(viewLifecycleOwner) { newValue ->
            dateText.text = newValue
        }

        button.setOnClickListener {
            viewModel.value.value = value.text.toString()
            viewModel.addNote(value.text.toString())
        }

        clrButton.setOnClickListener {
            value.setText("")
        }

        return view
    }
}
