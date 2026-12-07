package com.example.fragmentsviewmodel

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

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

        val recycleViewer = view.findViewById<RecyclerView>(R.id.recyclID)
        val adapter = NoteAdapter()
        recycleViewer.layoutManager = LinearLayoutManager(requireContext())
        recycleViewer.adapter = adapter

        viewModel.notes.observe(viewLifecycleOwner) { notes ->
            adapter.updateNotes(notes ?: emptyList())
        }
//
//        viewModel.value.observe(viewLifecycleOwner) { newValue ->
//            textView.text = newValue
//        }

        return view
    }
}