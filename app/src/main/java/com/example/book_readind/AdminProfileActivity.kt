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
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class AdminProfileActivity : AppCompatActivity() {

    private lateinit var btnBack: ImageView
    private lateinit var btnSearch: ImageView
    private lateinit var tvAdminName: TextView
    private lateinit var tvAdminEmail: TextView

    private lateinit var menuAdminEditProfile: LinearLayout
    private lateinit var menuAdminChangePassword: LinearLayout
    private lateinit var menuAdminLogout: LinearLayout

    // Bottom Navigation
    private lateinit var adminNavDashboard: LinearLayout
    private lateinit var adminNavBooks: LinearLayout
    private lateinit var adminNavCategories: LinearLayout
    private lateinit var adminNavProfile: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_admin_profile)

        findViewById<View>(R.id.adminProfileMain)?.let { mainView ->
            ViewCompat.setOnApplyWindowInsetsListener(mainView) { v, insets ->
                val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
                v.setPadding(systemBars.left, systemBars.top, systemBars.right, 0)
                insets
            }
        }

        initViews()
        loadAdminData()
        setupListeners()
    }

    private fun initViews() {
        btnBack = findViewById(R.id.btnBack)
        btnSearch = findViewById(R.id.btnSearch)
        tvAdminName = findViewById(R.id.tvAdminName)
        tvAdminEmail = findViewById(R.id.tvAdminEmail)

        menuAdminEditProfile = findViewById(R.id.menuAdminEditProfile)
        menuAdminChangePassword = findViewById(R.id.menuAdminChangePassword)
        menuAdminLogout = findViewById(R.id.menuAdminLogout)

        adminNavDashboard = findViewById(R.id.adminNavDashboard)
        adminNavBooks = findViewById(R.id.adminNavBooks)
        adminNavCategories = findViewById(R.id.adminNavCategories)
        adminNavProfile = findViewById(R.id.adminNavProfile)
    }

    private fun loadAdminData() {
        val sp = getSharedPreferences("UserData", Context.MODE_PRIVATE)
        val name = sp.getString("userName", "John Doe")
        val email = sp.getString("userEmail", "john.doe@example.com")
        tvAdminName.text = if (name.isNullOrEmpty()) "John Doe" else name
        tvAdminEmail.text = if (email.isNullOrEmpty()) "john.doe@example.com" else email
    }

    private fun setupListeners() {
        btnBack.setOnClickListener {
            finish()
        }

        btnSearch.setOnClickListener {
            val intent = Intent(this, SearchActivity::class.java)
            startActivity(intent)
        }

        menuAdminEditProfile.setOnClickListener {
            val intent = Intent(this, EditProfileActivity::class.java)
            startActivity(intent)
        }

        menuAdminChangePassword.setOnClickListener {
            Toast.makeText(this, "Admin password reset link sent to registered email", Toast.LENGTH_SHORT).show()
        }

        menuAdminLogout.setOnClickListener {
            val sharedPreferences = getSharedPreferences("UserData", Context.MODE_PRIVATE)
            sharedPreferences.edit().putBoolean("isLoggedIn", false).apply()
            val intent = Intent(this, LoginActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            finish()
        }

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
            val intent = Intent(this, AdminCategoriesActivity::class.java)
            startActivity(intent)
            @Suppress("DEPRECATION")
            overridePendingTransition(0, 0)
            finish()
        }

        adminNavProfile.setOnClickListener {
            // Already here
        }
    }
}
