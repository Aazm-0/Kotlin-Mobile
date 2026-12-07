package com.example.fragmentsviewmodel

import android.app.DatePickerDialog
import android.icu.util.Calendar
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.View
import android.widget.EditText
import androidx.lifecycle.ViewModelProvider

class DatePickerFragment : Fragment(R.layout.datepicker_fragment) {

    private lateinit var viewModel: MyViewModel

    // Okay we will store the logic here when the ui logic has been populated
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        // Require Activitiy will make it point to the same class as we are all using same activity
//      // Creates the provider
        viewModel = ViewModelProvider(requireActivity()).get(MyViewModel::class.java)

        // Okay now creating a simple calendar we have an input field that cant be touched
        val etDate = view.findViewById<EditText>(R.id.etDate)
        etDate.setOnClickListener {

            // Native APi that gives us current values we need this as a starting point
            val calendar = Calendar.getInstance()
            val year = calendar.get(Calendar.YEAR)
            val month = calendar.get(Calendar.MONTH)
            val day = calendar.get(Calendar.DAY_OF_MONTH)

            // Again a native class that displays the calendar
            // The first lambda function basically is an event listener on its own which takes int the current
            // selected values and add it on to the input so it is only changble from clicks
            // The final vales are where it starts
            val datePicker =
                DatePickerDialog(requireContext(), { _, selectedYear, selectedMonth, selectedDay ->
                    val selectedDate = "$selectedYear/${selectedMonth + 1}/$selectedDay"
                    // It starts at 0
                    etDate.setText(selectedDate)
                    viewModel.setDate(selectedDate)
                }, year, month, day)
            // Dialogues need to be shown
            datePicker.show()
        }

    }

}