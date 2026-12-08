package com.example.fragmentsviewmodel.util

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

fun formatDate(dateString: String):String{
    // We will describe both the input and output format
    val inputFormat = SimpleDateFormat("yyyy/M/d", Locale.getDefault())
    val outputFormat = SimpleDateFormat("EEEE, MMMM d, yyyy", Locale.getDefault())

    // now parse into a date object
    val date = inputFormat.parse(dateString)

    // This will format it into the output string converting date->string and make it compulsory
    return outputFormat.format(date!!)
}

fun initialFormatDate(timestamp: Long): String {
    val formatter = SimpleDateFormat(
        "yyyy-M-dd",
        Locale.getDefault()
    )

    return formatter.format(Date(timestamp))
}