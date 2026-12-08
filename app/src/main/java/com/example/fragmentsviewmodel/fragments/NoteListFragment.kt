package com.example.fragmentsviewmodel.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.viewpager2.widget.ViewPager2
import com.example.fragmentsviewmodel.MyViewModel
import com.example.fragmentsviewmodel.NoteAdapter
import com.example.fragmentsviewmodel.R
import com.example.fragmentsviewmodel.util.PageNavigator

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

        // The elements selection from id
        val newNoteBtnNav = view.findViewById<Button>(R.id.btn_new_note)
        val recycleViewer = view.findViewById<RecyclerView>(R.id.rv_saved_notes)
        val adapter = NoteAdapter()
        recycleViewer.layoutManager = LinearLayoutManager(requireContext())
        recycleViewer.adapter = adapter

        viewModel.notes.observe(viewLifecycleOwner, adapter::submitList)

        newNoteBtnNav.setOnClickListener {
            (requireActivity() as PageNavigator).navigateToPage(1)
        }

        return view
    }
}