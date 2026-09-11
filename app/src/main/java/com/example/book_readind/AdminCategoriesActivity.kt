package com.example.book_readind

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.GravityCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.drawerlayout.widget.DrawerLayout
import com.google.android.material.card.MaterialCardView

class AdminCategoriesActivity : AppCompatActivity() {

    private lateinit var drawerLayout: DrawerLayout
    private lateinit var btnAdminMenu: ImageView
    private lateinit var btnAdminSearch: ImageView
    private lateinit var btnAdminNotifications: ImageView

    private lateinit var cardCatProgramming: MaterialCardView
    private lateinit var cardCatNovels: MaterialCardView
    private lateinit var cardCatScience: MaterialCardView
    private lateinit var cardCatHistory: MaterialCardView
    private lateinit var cardCatBusiness: MaterialCardView
    private lateinit var cardCatAi: MaterialCardView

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
        setContentView(R.layout.activity_admin_categories)

        findViewById<View>(R.id.adminCategoriesMain)?.let { mainView ->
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
        drawerLayout = findViewById(R.id.adminDrawerLayout)
        btnAdminMenu = findViewById(R.id.btnAdminMenu)
        btnAdminSearch = findViewById(R.id.btnAdminSearch)
        btnAdminNotifications = findViewById(R.id.btnAdminNotifications)

        cardCatProgramming = findViewById(R.id.cardCatProgramming)
        cardCatNovels = findViewById(R.id.cardCatNovels)
        cardCatScience = findViewById(R.id.cardCatScience)
        cardCatHistory = findViewById(R.id.cardCatHistory)
        cardCatBusiness = findViewById(R.id.cardCatBusiness)
        cardCatAi = findViewById(R.id.cardCatAi)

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

    private fun setupListeners() {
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
            Toast.makeText(this, "Categories: All 6 categories active & indexed", Toast.LENGTH_SHORT).show()
        }

        // 6 Category Clicks
        cardCatProgramming.setOnClickListener { openCategoryBooks("Programming") }
        cardCatNovels.setOnClickListener { openCategoryBooks("Novels") }
        cardCatScience.setOnClickListener { openCategoryBooks("Science") }
        cardCatHistory.setOnClickListener { openCategoryBooks("History") }
        cardCatBusiness.setOnClickListener { openCategoryBooks("Business") }
        cardCatAi.setOnClickListener { openCategoryBooks("AI") }

        // Bottom Navigation
        adminNavDashboard.setOnClickListener {
            val intent = Intent(this, AdminDashboardActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            startActivity(intent)
            @Suppress("DEPRECATION")
            overridePendingTransition(0, 0)
            finish()
        }

        adminNavBooks.setOnClickListener {
            val intent = Intent(this, AdminBooksActivity::class.java)
            startActivity(intent)
            @Suppress("DEPRECATION")
            overridePendingTransition(0, 0)
            finish()
        }

        adminNavCategories.setOnClickListener {
            // Already here
        }

        adminNavProfile.setOnClickListener {
            val intent = Intent(this, AdminProfileActivity::class.java)
            startActivity(intent)
            @Suppress("DEPRECATION")
            overridePendingTransition(0, 0)
            finish()
        }

        // Drawer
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

    private fun openCategoryBooks(categoryName: String) {
        val intent = Intent(this, CategoryBooksActivity::class.java)
        intent.putExtra("category_name", categoryName)
        startActivity(intent)
    }
}
