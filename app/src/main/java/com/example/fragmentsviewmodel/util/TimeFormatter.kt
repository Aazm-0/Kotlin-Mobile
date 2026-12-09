package com.example.fragmentsviewmodel.util

fun formatAudioTime(milliseconds: Int): String {

    val seconds = milliseconds / 1000

    val minutes = seconds / 60

    val remainingSeconds = seconds % 60

    return String.format(
        "%d:%02d",
        minutes,
        remainingSeconds
    )
}