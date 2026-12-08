package com.example.fragmentsviewmodel

import android.os.Bundle
import android.view.View
import android.widget.FrameLayout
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

        // We are going to add a listener here which will make tab layoutvisible or an initially inivisible detail fragment layout
        // based of where we are
        val detailContainer = findViewById<FrameLayout>(R.id.detail_container)
        supportFragmentManager.addOnBackStackChangedListener {
            val isDetailOpen = supportFragmentManager.findFragmentById(R.id.detail_container) != null
            detailContainer.visibility = if(isDetailOpen) View.VISIBLE else View.GONE
            // Make both the components behind it invisible
            tabLayout.visibility = if(isDetailOpen) View.GONE else View.VISIBLE
            viewPager.visibility = if (isDetailOpen) View.GONE else View.VISIBLE
        }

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