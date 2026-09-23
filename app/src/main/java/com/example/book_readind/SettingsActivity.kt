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
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.materialswitch.MaterialSwitch

class SettingsActivity : AppCompatActivity() {

    private lateinit var btnBack: ImageView
    private lateinit var btnSearch: ImageView
    private lateinit var tvSettingsUserName: TextView
    private lateinit var switchDarkMode: MaterialSwitch
    private lateinit var rowFontSize: LinearLayout
    private lateinit var tvCurrentFontSize: TextView
    private lateinit var rowNotifications: LinearLayout
    private lateinit var rowAboutApp: LinearLayout
    private lateinit var btnSignOut: LinearLayout

    // Bottom Navigation
    private lateinit var navHome: LinearLayout
    private lateinit var navCategories: LinearLayout
    private lateinit var navFavorites: LinearLayout
    private lateinit var navProfile: LinearLayout

    private var fontSizeIndex = 1
    private val fontSizes = arrayOf("Small", "Medium", "Large")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_settings)

        findViewById<View>(R.id.settingsMain)?.let { mainView ->
            ViewCompat.setOnApplyWindowInsetsListener(mainView) { v, insets ->
                val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
                v.setPadding(systemBars.left, systemBars.top, systemBars.right, 0)
                insets
            }
        }

        initViews()
        loadUserData()
        setupListeners()
    }

    private fun initViews() {
        btnBack = findViewById(R.id.btnBack)
        btnSearch = findViewById(R.id.btnSearch)
        tvSettingsUserName = findViewById(R.id.tvSettingsUserName)
        switchDarkMode = findViewById(R.id.switchDarkMode)
        rowFontSize = findViewById(R.id.rowFontSize)
        tvCurrentFontSize = findViewById(R.id.tvCurrentFontSize)
        rowNotifications = findViewById(R.id.rowNotifications)
        rowAboutApp = findViewById(R.id.rowAboutApp)
        btnSignOut = findViewById(R.id.btnSignOut)

        navHome = findViewById(R.id.navHome)
        navCategories = findViewById(R.id.navCategories)
        navFavorites = findViewById(R.id.navFavorites)
        navProfile = findViewById(R.id.navProfile)
    }

    private fun loadUserData() {
        val sharedPreferences = getSharedPreferences("UserData", Context.MODE_PRIVATE)
        val name = sharedPreferences.getString("userName", "")?.trim().orEmpty()
        tvSettingsUserName.text = if (name.isNotEmpty()) name else "John Doe"

        val isDark = sharedPreferences.getBoolean("isDarkMode", false)
        switchDarkMode.isChecked = isDark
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

        // Dark Mode Toggle
        switchDarkMode.setOnCheckedChangeListener { buttonView, isChecked ->
            if (buttonView.isPressed) {
                val sp = getSharedPreferences("UserData", Context.MODE_PRIVATE)
                sp.edit().putBoolean("isDarkMode", isChecked).apply()

                if (isChecked) {
                    AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES)
                    Toast.makeText(this, "Dark Mode Enabled", Toast.LENGTH_SHORT).show()
                } else {
                    AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)
                    Toast.makeText(this, "Dark Mode Disabled", Toast.LENGTH_SHORT).show()
                }
            }
        }

        // Font Size Selector
        rowFontSize.setOnClickListener {
            fontSizeIndex = (fontSizeIndex + 1) % fontSizes.size
            val selected = fontSizes[fontSizeIndex]
            tvCurrentFontSize.text = "$selected ⌵"
            Toast.makeText(this, "Font size set to $selected", Toast.LENGTH_SHORT).show()
        }

        // Notifications
        rowNotifications.setOnClickListener {
            Toast.makeText(this, "Notifications are enabled for daily reading", Toast.LENGTH_SHORT).show()
        }

        // About App
        rowAboutApp.setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("About Book Reader")
                .setMessage("Book Reader v1.0.4\n\nExperience millions of stories, curated categories, custom typography, and seamless offline reading.\n\n© 2026 Book Reader Inc. All rights reserved.")
                .setPositiveButton("OK", null)
                .show()
        }

        // Sign Out
        btnSignOut.setOnClickListener {
            performLogout()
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

    private fun performLogout() {
        val sharedPreferences = getSharedPreferences("UserData", Context.MODE_PRIVATE)
        sharedPreferences.edit().putBoolean("isLoggedIn", false).apply()

        Toast.makeText(this, "Logged out successfully", Toast.LENGTH_SHORT).show()
        val intent = Intent(this, LoginActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }
}
