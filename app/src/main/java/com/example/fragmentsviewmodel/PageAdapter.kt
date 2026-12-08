package com.example.fragmentsviewmodel

import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import androidx.viewpager2.adapter.FragmentStateAdapter
import com.example.fragmentsviewmodel.fragments.DatePickerFragment
import com.example.fragmentsviewmodel.fragments.NoteEntryFragment
import com.example.fragmentsviewmodel.fragments.NoteListFragment

class PageAdapter(activity: FragmentActivity) :
    FragmentStateAdapter(activity) {

    override fun getItemCount(): Int {
        return 3
    }

    override fun createFragment(position: Int): Fragment {
        return when (position) {
            0 -> DatePickerFragment()
            1 -> NoteEntryFragment()
            2 -> NoteListFragment()
            else -> throw IllegalArgumentException(
                "Invalid position: $position"
            )
        }
    }
}