package com.example.fragmentsviewmodel

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider

class Page2Fragment : Fragment() {

    private lateinit var viewModel: MyViewModel

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {

        viewModel = ViewModelProvider(requireActivity())
            .get(MyViewModel::class.java)

        val view = inflater.inflate(
            R.layout.page2_fragment,
            container,
            false
        )

        val textView = view.findViewById<TextView>(R.id.textView)

        viewModel.value.observe(viewLifecycleOwner) { newValue ->
            textView.text = newValue
        }

        return view
    }
}