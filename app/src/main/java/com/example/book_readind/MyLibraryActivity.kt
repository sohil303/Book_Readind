package com.example.book_readind

import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class MyLibraryActivity : AppCompatActivity() {

    private lateinit var btnBack: ImageView
    private lateinit var btnSearch: ImageView
    private lateinit var tabReading: TextView
    private lateinit var tabCompleted: TextView
    private lateinit var tabWantToRead: TextView

    private lateinit var cardLibraryBook1: View
    private lateinit var cardLibraryBook2: View
    private lateinit var cardLibraryBook3: View

    // Bottom Navigation
    private lateinit var navHome: LinearLayout
    private lateinit var navCategories: LinearLayout
    private lateinit var navFavorites: LinearLayout
    private lateinit var navProfile: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_my_library)

        findViewById<View>(R.id.myLibraryMain)?.let { mainView ->
            ViewCompat.setOnApplyWindowInsetsListener(mainView) { v, insets ->
                val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
                v.setPadding(systemBars.left, systemBars.top, systemBars.right, 0)
                insets
            }
        }

        initViews()
        setupListeners()
    }

    private fun initViews() {
        btnBack = findViewById(R.id.btnBack)
        btnSearch = findViewById(R.id.btnSearch)
        tabReading = findViewById(R.id.tabReading)
        tabCompleted = findViewById(R.id.tabCompleted)
        tabWantToRead = findViewById(R.id.tabWantToRead)

        cardLibraryBook1 = findViewById(R.id.cardLibraryBook1)
        cardLibraryBook2 = findViewById(R.id.cardLibraryBook2)
        cardLibraryBook3 = findViewById(R.id.cardLibraryBook3)

        navHome = findViewById(R.id.navHome)
        navCategories = findViewById(R.id.navCategories)
        navFavorites = findViewById(R.id.navFavorites)
        navProfile = findViewById(R.id.navProfile)
    }

    private fun setupListeners() {
        btnBack.setOnClickListener {
            finish()
        }

        btnSearch.setOnClickListener {
            val intent = Intent(this, SearchActivity::class.java)
            startActivity(intent)
            @Suppress("DEPRECATION")
            overridePendingTransition(0, 0)
        }

        // Tab Switching
        tabReading.setOnClickListener { selectTab(0) }
        tabCompleted.setOnClickListener { selectTab(1) }
        tabWantToRead.setOnClickListener { selectTab(2) }

        // Book Clicks
        cardLibraryBook1.setOnClickListener {
            val intent = Intent(this, BookDetailActivity::class.java)
            intent.putExtra("book_id", "whispering_forest")
            intent.putExtra("book_title", "The Whispering Forest")
            startActivity(intent)
        }

        cardLibraryBook2.setOnClickListener {
            val intent = Intent(this, BookDetailActivity::class.java)
            intent.putExtra("book_id", "dune")
            intent.putExtra("book_title", "Dune")
            startActivity(intent)
        }

        cardLibraryBook3.setOnClickListener {
            val intent = Intent(this, BookDetailActivity::class.java)
            intent.putExtra("book_id", "midnight_library")
            intent.putExtra("book_title", "The Midnight Library")
            startActivity(intent)
        }

        // Bottom Navigation
        navHome.setOnClickListener {
            val intent = Intent(this, DashboardActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            startActivity(intent)
            @Suppress("DEPRECATION")
            overridePendingTransition(0, 0)
            finish()
        }

        navCategories.setOnClickListener {
            val intent = Intent(this, CategoriesActivity::class.java)
            startActivity(intent)
            @Suppress("DEPRECATION")
            overridePendingTransition(0, 0)
            finish()
        }

        navFavorites.setOnClickListener {
            val intent = Intent(this, FavoritesActivity::class.java)
            startActivity(intent)
            @Suppress("DEPRECATION")
            overridePendingTransition(0, 0)
            finish()
        }

        navProfile.setOnClickListener {
            val intent = Intent(this, ProfileActivity::class.java)
            startActivity(intent)
            @Suppress("DEPRECATION")
            overridePendingTransition(0, 0)
            finish()
        }
    }

    private fun selectTab(index: Int) {
        val tabs = listOf(tabReading, tabCompleted, tabWantToRead)
        tabs.forEachIndexed { i, tab ->
            if (i == index) {
                tab.setBackgroundResource(R.drawable.bg_page_pill)
                tab.setTextColor(Color.parseColor("#2563EB"))
                tab.setTypeface(null, Typeface.BOLD)
            } else {
                tab.background = null
                tab.setTextColor(Color.parseColor("#64748B"))
                tab.setTypeface(null, Typeface.NORMAL)
            }
        }
        val names = listOf("Currently Reading", "Completed", "Want to Read")
        Toast.makeText(this, "Showing: ${names[index]}", Toast.LENGTH_SHORT).show()
    }
}
