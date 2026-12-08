package com.example.fragmentsviewmodel.fragments

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.CalendarView
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import com.example.fragmentsviewmodel.data.MyViewModel
import com.example.fragmentsviewmodel.R
import com.example.fragmentsviewmodel.util.PageNavigator
import com.google.android.material.button.MaterialButton
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class DatePickerFragment : Fragment(R.layout.datepicker_fragment) {

    private lateinit var viewModel: MyViewModel

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        viewModel = ViewModelProvider(requireActivity()).get(MyViewModel::class.java)

        val myNotesNavBtn = view.findViewById<Button>(R.id.btn_header_my_notes)
        val calendarView = view.findViewById<CalendarView>(R.id.calendar_view)
        val selectedDateText = view.findViewById<TextView>(R.id.tv_selected_date_value)
        val jumpTodayButton = view.findViewById<MaterialButton>(R.id.btn_jump_today)
        val continueButton = view.findViewById<MaterialButton>(R.id.btn_continue)

        // Updates the banner and the ViewModel together
        fun applyDate(year: Int, month: Int, day: Int) {
            val cal = Calendar.getInstance().apply { set(year, month, day) }
            selectedDateText.text =
                SimpleDateFormat("EEEE, MMMM d, yyyy", Locale.getDefault()).format(cal.time)
            // Same format as before so anything reading the ViewModel keeps working
            viewModel.setDate("$year/${month + 1}/$day")
        }

        // CalendarView does NOT fire its listener for the initial date,
        // so set today manually or Continue would have no date
        val today = Calendar.getInstance()
        applyDate(
            today.get(Calendar.YEAR),
            today.get(Calendar.MONTH),
            today.get(Calendar.DAY_OF_MONTH)
        )

        calendarView.setOnDateChangeListener { _, year, month, dayOfMonth ->
            applyDate(year, month, dayOfMonth)
        }

        jumpTodayButton.setOnClickListener {
            calendarView.setDate(System.currentTimeMillis(), true, true)
            val now = Calendar.getInstance()
            applyDate(
                now.get(Calendar.YEAR),
                now.get(Calendar.MONTH),
                now.get(Calendar.DAY_OF_MONTH)
            )
        }

        continueButton.setOnClickListener {
            (requireActivity() as PageNavigator).navigateToPage(1)
        }

        myNotesNavBtn.setOnClickListener {
            (requireActivity() as PageNavigator).navigateToPage(2)
        }
    }
}