package com.example.fragmentsviewmodel

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.viewpager2.widget.ViewPager2
import com.example.fragmentsviewmodel.util.PageNavigator
import com.google.android.material.tabs.TabLayout
import com.google.android.material.tabs.TabLayoutMediator

class MainActivity : AppCompatActivity(), PageNavigator {

    private lateinit var viewPager: ViewPager2

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Set up the Toolbar
        val toolbar = findViewById<Toolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)

        // Find the tabs and ViewPager2
        val tabLayout = findViewById<TabLayout>(R.id.tab_layout)
        viewPager = findViewById<ViewPager2>(R.id.pager)

        // Connect the adapter
        viewPager.adapter = PageAdapter(this)

        // Connect the tabs to the ViewPager2
        TabLayoutMediator(tabLayout, viewPager) { tab, position ->
            when (position) {
                0 -> {
                    tab.text = "Select Date"
                    tab.setIcon(R.drawable.baseline_edit_calendar_24)
                }

                1 -> {
                    tab.text = "Write Note"
                    tab.setIcon(R.drawable.baseline_edit_note_24)
                }

                2 -> {
                    tab.text = "My Notes"
                    tab.setIcon(R.drawable.baseline_menu_book_24)
                }

                else -> ""
            }
        }.attach()
    }

    override fun navigateToPage(pageNum: Int) {
        viewPager.currentItem= pageNum
    }
}