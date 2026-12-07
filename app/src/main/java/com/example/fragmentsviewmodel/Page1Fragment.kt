
package com.example.fragmentsviewmodel

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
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

        val button = view.findViewById<Button>(R.id.vButton)
        val value = view.findViewById<EditText>(R.id.editValue)

        button.setOnClickListener {
            viewModel.value.value = value.text.toString()
        }

        return view
    }
}
