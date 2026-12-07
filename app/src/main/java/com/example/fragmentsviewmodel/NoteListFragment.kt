package com.example.fragmentsviewmodel

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class NoteListFragment : Fragment() {

    private lateinit var viewModel: MyViewModel

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {

        viewModel = ViewModelProvider(requireActivity()).get(MyViewModel::class.java)

        val view = inflater.inflate(
            R.layout.notelist_fragment,
            container,
            false
        )

        val recycleViewer = view.findViewById<RecyclerView>(R.id.recyclID)
        val adapter = NoteAdapter()
        recycleViewer.layoutManager = LinearLayoutManager(requireContext())
        recycleViewer.adapter = adapter

        viewModel.notes.observe(viewLifecycleOwner, adapter::submitList)


        return view
    }
}