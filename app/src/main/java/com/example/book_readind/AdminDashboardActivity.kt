package com.example.book_readind

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.GravityCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.drawerlayout.widget.DrawerLayout
import com.google.android.material.card.MaterialCardView

class AdminDashboardActivity : AppCompatActivity() {

    private lateinit var drawerLayout: DrawerLayout
    private lateinit var btnAdminMenu: ImageView
    private lateinit var btnAdminSearch: ImageView
    private lateinit var btnAdminNotifications: ImageView

    private lateinit var cardTotalBooks: MaterialCardView
    private lateinit var cardTotalUsers: MaterialCardView
    private lateinit var cardReviews: MaterialCardView

    // Bottom Navigation
    private lateinit var adminNavDashboard: LinearLayout
    private lateinit var adminNavBooks: LinearLayout
    private lateinit var adminNavCategories: LinearLayout
    private lateinit var adminNavProfile: LinearLayout

    // Drawer items
    private lateinit var itemDrawerLibrary: LinearLayout
    private lateinit var itemDrawerDownloads: LinearLayout
    private lateinit var itemDrawerHistory: LinearLayout
    private lateinit var itemDrawerSettings: LinearLayout
    private lateinit var itemDrawerHelp: LinearLayout
    private lateinit var itemDrawerLogout: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_admin_dashboard)

        findViewById<View>(R.id.adminMain)?.let { mainView ->
            ViewCompat.setOnApplyWindowInsetsListener(mainView) { v, insets ->
                val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
                v.setPadding(systemBars.left, systemBars.top, systemBars.right, 0)
                insets
            }
        }

        initViews()
        setupDrawerHeader()
        setupListeners()
    }

    private fun initViews() {
        drawerLayout = findViewById(R.id.adminDrawerLayout)
        btnAdminMenu = findViewById(R.id.btnAdminMenu)
        btnAdminSearch = findViewById(R.id.btnAdminSearch)
        btnAdminNotifications = findViewById(R.id.btnAdminNotifications)

        cardTotalBooks = findViewById(R.id.cardTotalBooks)
        cardTotalUsers = findViewById(R.id.cardTotalUsers)
        cardReviews = findViewById(R.id.cardReviews)

        adminNavDashboard = findViewById(R.id.adminNavDashboard)
        adminNavBooks = findViewById(R.id.adminNavBooks)
        adminNavCategories = findViewById(R.id.adminNavCategories)
        adminNavProfile = findViewById(R.id.adminNavProfile)

        // Drawer
        itemDrawerLibrary = findViewById(R.id.itemDrawerLibrary)
        itemDrawerDownloads = findViewById(R.id.itemDrawerDownloads)
        itemDrawerHistory = findViewById(R.id.itemDrawerHistory)
        itemDrawerSettings = findViewById(R.id.itemDrawerSettings)
        itemDrawerHelp = findViewById(R.id.itemDrawerHelp)
        itemDrawerLogout = findViewById(R.id.itemDrawerLogout)
    }

    private fun setupDrawerHeader() {
        findViewById<TextView>(R.id.tvDrawerUserName)?.text = "Administrator"
        findViewById<TextView>(R.id.tvDrawerSub)?.text = "System Admin"
    }

    override fun onResume() {
        super.onResume()
        BookRepository.loadCustomBooks(this)
        val totalBooks = 4231 + BookRepository.getCustomBooksCount()
        val formatted = java.text.NumberFormat.getNumberInstance(java.util.Locale.US).format(totalBooks)
        findViewById<TextView>(R.id.tvValueTotalBooks)?.text = formatted
    }

    private fun setupListeners() {
        // Hamburger Menu -> Drawer
        btnAdminMenu.setOnClickListener {
            if (drawerLayout.isDrawerOpen(GravityCompat.START)) {
                drawerLayout.closeDrawer(GravityCompat.START)
            } else {
                drawerLayout.openDrawer(GravityCompat.START)
            }
        }

        btnAdminSearch.setOnClickListener {
            val intent = Intent(this, SearchActivity::class.java)
            startActivity(intent)
        }

        btnAdminNotifications.setOnClickListener {
            Toast.makeText(this, "Admin notifications: System healthy & running.", Toast.LENGTH_SHORT).show()
        }

        // Cards Clicks
        cardTotalBooks.setOnClickListener {
            val intent = Intent(this, AdminBooksActivity::class.java)
            startActivity(intent)
        }

        cardTotalUsers.setOnClickListener {
            Toast.makeText(this, "Total Registered Users: 12,850", Toast.LENGTH_SHORT).show()
        }

        cardReviews.setOnClickListener {
            Toast.makeText(this, "Total User Reviews: 856 across 4,231 books", Toast.LENGTH_SHORT).show()
        }

        // Bottom Navigation
        adminNavDashboard.setOnClickListener {
            // Already here
        }

        adminNavBooks.setOnClickListener {
            val intent = Intent(this, AdminBooksActivity::class.java)
            startActivity(intent)
            @Suppress("DEPRECATION")
            overridePendingTransition(0, 0)
        }

        adminNavCategories.setOnClickListener {
            val intent = Intent(this, AdminCategoriesActivity::class.java)
            startActivity(intent)
            @Suppress("DEPRECATION")
            overridePendingTransition(0, 0)
        }

        adminNavProfile.setOnClickListener {
            val intent = Intent(this, AdminProfileActivity::class.java)
            startActivity(intent)
            @Suppress("DEPRECATION")
            overridePendingTransition(0, 0)
        }

        // Drawer items
        itemDrawerLibrary.setOnClickListener {
            drawerLayout.closeDrawer(GravityCompat.START)
            startActivity(Intent(this, MyLibraryActivity::class.java))
        }

        itemDrawerDownloads.setOnClickListener {
            drawerLayout.closeDrawer(GravityCompat.START)
            startActivity(Intent(this, MyLibraryActivity::class.java))
        }

        itemDrawerHistory.setOnClickListener {
            drawerLayout.closeDrawer(GravityCompat.START)
            startActivity(Intent(this, MyLibraryActivity::class.java))
        }

        itemDrawerSettings.setOnClickListener {
            drawerLayout.closeDrawer(GravityCompat.START)
            startActivity(Intent(this, SettingsActivity::class.java))
        }

        itemDrawerHelp.setOnClickListener {
            drawerLayout.closeDrawer(GravityCompat.START)
            startActivity(Intent(this, HelpActivity::class.java))
        }

        itemDrawerLogout.setOnClickListener {
            drawerLayout.closeDrawer(GravityCompat.START)
            val sharedPreferences = getSharedPreferences("UserData", Context.MODE_PRIVATE)
            sharedPreferences.edit().putBoolean("isLoggedIn", false).apply()
            val intent = Intent(this, LoginActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            finish()
        }
    }
}
