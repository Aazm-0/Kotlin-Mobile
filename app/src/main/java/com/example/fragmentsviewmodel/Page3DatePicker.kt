package com.example.fragmentsviewmodel

import android.app.DatePickerDialog
import android.icu.util.Calendar
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.DatePicker
import android.widget.EditText
import android.widget.TextView
import androidx.lifecycle.ViewModelProvider

// TODO: Rename parameter arguments, choose names that match
// the fragment initialization parameters, e.g. ARG_ITEM_NUMBER
private const val ARG_PARAM1 = "param1"
private const val ARG_PARAM2 = "param2"

/**
 * A simple [Fragment] subclass.
 * Use the [Page3DatePicker.newInstance] factory method to
 * create an instance of this fragment.
 */
class Page3DatePicker : Fragment() {

    private lateinit var viewModel: MyViewModel


    // TODO: Rename and change types of parameters
    private var param1: String? = null
    private var param2: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
            param1 = it.getString(ARG_PARAM1)
            param2 = it.getString(ARG_PARAM2)
        }


    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.page3_fragment, container, false)
    }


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
                    viewModel.date.value = selectedDate
                }, year, month, day)
            // Dialogues need to be shown
            datePicker.show()
        }

    }

    companion object {
        /**
         * Use this factory method to create a new instance of
         * this fragment using the provided parameters.
         *
         * @param param1 Parameter 1.
         * @param param2 Parameter 2.
         * @return A new instance of fragment Page3DatePicker.
         */
        // TODO: Rename and change types and number of parameters
        @JvmStatic
        fun newInstance(param1: String, param2: String) = Page3DatePicker().apply {
            arguments = Bundle().apply {
                putString(ARG_PARAM1, param1)
                putString(ARG_PARAM2, param2)
            }
        }
    }
}