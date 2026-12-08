package com.example.fragmentsviewmodel.fragments

import android.annotation.SuppressLint
import android.content.res.ColorStateList
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import androidx.annotation.RequiresApi
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.fragmentsviewmodel.data.MyViewModel
import com.example.fragmentsviewmodel.NoteAdapter
import com.example.fragmentsviewmodel.R
import com.example.fragmentsviewmodel.util.PageNavigator
import com.example.fragmentsviewmodel.util.initialFormatDate
import com.google.android.material.button.MaterialButton
import com.google.android.material.chip.Chip
import com.google.android.material.datepicker.MaterialDatePicker
import com.google.android.material.textfield.TextInputEditText

class NoteListFragment : Fragment() {

    private lateinit var viewModel: MyViewModel

    @RequiresApi(Build.VERSION_CODES.O)
    @SuppressLint("SetTextI18n")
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
//        println("Filter Visible")
//
        val searchInput = view.findViewById<TextInputEditText>(R.id.et_search)
        // The elements selection from id
        val dateFltBtn = view.findViewById<MaterialButton>(R.id.btn_calendar_filter)
        val newNoteBtnNav = view.findViewById<Button>(R.id.btn_new_note)
        val recycleViewer = view.findViewById<RecyclerView>(R.id.rv_saved_notes)
        val adapter = NoteAdapter{
            note -> val detailFragment = NoteDetailFragment.newInstance(note.id)
            // This will change out activities fragment manager state thus making detail container visible and have the detail fragment mounted on to it

            parentFragmentManager.beginTransaction().add(R.id.detail_container,detailFragment).addToBackStack(null).commit()
        }
        // Making the chip visible once we get the value
        val dateFltChip = view.findViewById<Chip>(R.id.chip_date_range)
        recycleViewer.layoutManager = LinearLayoutManager(requireContext())
        recycleViewer.adapter = adapter

        // Ill write the observers logic here
        viewModel.filteredNotes.observe(viewLifecycleOwner, adapter::submitList)
        viewModel.dateFilter.observe(viewLifecycleOwner) { filter ->
            if (filter != null) {
                println("Filter Visible")
                dateFltChip.visibility = View.VISIBLE
                dateFltChip.text = "Date Range: ${filter.startDate}" +
                        " ---- ${filter.endDate}"
                dateFltBtn.setIconTintResource(
                    R.color.daybook_primary
                )
                dateFltBtn.backgroundTintList = ContextCompat.getColorStateList(
                    requireContext(),
                    R.color.daybook_secondary_container
                )
            } else {
                dateFltChip.visibility = View.GONE
                dateFltBtn.setIconTintResource(
                    R.color.daybook_primary
                )
                dateFltBtn.backgroundTintList =
                    ColorStateList.valueOf(Color.WHITE)

            }
        }

        newNoteBtnNav.setOnClickListener {
            (requireActivity() as PageNavigator).navigateToPage(1)
        }

        dateFltBtn.setOnClickListener {
            val dateRangePicker =
                MaterialDatePicker.Builder.dateRangePicker().setTheme(R.style.Daybook_DatePicker)
                    .setTitleText("Filter By Range").build()
            dateRangePicker.addOnPositiveButtonClickListener { selection ->
                // Okay these give out the value or they dont
                val startDate = selection.first
                val endDate = selection.second
                viewModel.setDateFilter(initialFormatDate(startDate),initialFormatDate(endDate))
            }
            dateRangePicker.show(
                parentFragmentManager,
                "DATE_RANGE_PICKER"
            )
        }

        dateFltChip.setOnClickListener {
            viewModel.clearDateFilter()
        }


        // Search input funcitonality
        searchInput.addTextChangedListener(object: TextWatcher{
            override fun afterTextChanged(s: Editable?) {

            }

            override fun beforeTextChanged(
                s: CharSequence?,
                start: Int,
                count: Int,
                after: Int
            ) {

            }

            override fun onTextChanged(
                s: CharSequence?,
                start: Int,
                before: Int,
                count: Int
            ) {
                viewModel.setSearchQuery(s.toString())
            }

        })

        return view
    }
}