package com.example.fragmentsviewmodel.util

// I am going to attach this to main activity so i can define a method which can use the method to navigate
interface PageNavigator {
    fun navigateToPage(pageNum:Int)
}