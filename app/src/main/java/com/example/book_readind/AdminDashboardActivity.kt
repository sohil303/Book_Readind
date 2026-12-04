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
import androidx.lifecycle.lifecycleScope
import com.example.book_readind.firebase.AuthRepository
import com.example.book_readind.firebase.BookFirebaseRepository
import com.example.book_readind.firebase.FirebaseManager
import com.example.book_readind.firebase.ReviewFirebaseRepository
import com.example.book_readind.firebase.UserFirebaseRepository
import com.google.android.material.card.MaterialCardView
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.util.Locale

class AdminDashboardActivity : AppCompatActivity() {

    private lateinit var drawerLayout: DrawerLayout
    private lateinit var btnAdminMenu: ImageView
    private lateinit var btnAdminSearch: ImageView
    private lateinit var btnAdminNotifications: ImageView

    private lateinit var cardTotalBooks: MaterialCardView
    private lateinit var cardTotalUsers: MaterialCardView
    private lateinit var cardReviews: MaterialCardView

    private lateinit var tvValueTotalBooks: TextView
    private lateinit var tvValueTotalUsers: TextView
    private lateinit var tvValueReviews: TextView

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
        setupRealtimeStatistics()
        setupListeners()

        onBackPressedDispatcher.addCallback(this, object : androidx.activity.OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                if (drawerLayout.isDrawerOpen(GravityCompat.START)) {
                    drawerLayout.closeDrawer(GravityCompat.START)
                } else {
                    finish()
                }
            }
        })
    }

    private fun initViews() {
        drawerLayout = findViewById(R.id.adminDrawerLayout)
        btnAdminMenu = findViewById(R.id.btnAdminMenu)
        btnAdminSearch = findViewById(R.id.btnAdminSearch)
        btnAdminNotifications = findViewById(R.id.btnAdminNotifications)

        cardTotalBooks = findViewById(R.id.cardTotalBooks)
        cardTotalUsers = findViewById(R.id.cardTotalUsers)
        cardReviews = findViewById(R.id.cardReviews)

        tvValueTotalBooks = findViewById(R.id.tvValueTotalBooks)
        tvValueTotalUsers = findViewById(R.id.tvValueTotalUsers)
        tvValueReviews = findViewById(R.id.tvValueReviews)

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

    override fun onResume() {
        super.onResume()
        NavigationDrawerHelper.setupDrawerHeader(this, true)
    }

    private fun setupDrawerHeader() {
        NavigationDrawerHelper.setupDrawerHeader(this, true)
    }

    private fun setupRealtimeStatistics() {
        // 1. Total Books Real-time
        lifecycleScope.launch {
            BookFirebaseRepository.getAllBooksLive().collectLatest { books ->
                val formatter = NumberFormat.getNumberInstance(Locale.US)
                tvValueTotalBooks.text = formatter.format(books.size)
            }
        }

        // 2. Total Users Real-time (Only normal users, excluding admin)
        lifecycleScope.launch {
            UserFirebaseRepository.getAllUsersLive().collectLatest { users ->
                val normalUsers = users.filter { !it.role.equals("admin", ignoreCase = true) && !it.email.contains("admin", ignoreCase = true) }
                val formatter = NumberFormat.getNumberInstance(Locale.US)
                tvValueTotalUsers.text = formatter.format(normalUsers.size)
            }
        }

        // 3. Total Reviews Real-time
        lifecycleScope.launch {
            ReviewFirebaseRepository.getAllReviewsLive().collectLatest { reviews ->
                val formatter = NumberFormat.getNumberInstance(Locale.US)
                tvValueReviews.text = formatter.format(reviews.size)
            }
        }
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
            Toast.makeText(this, "Admin notifications: System healthy & running.", Toast.LENGTH_SHORT).show()
        }

        cardTotalBooks.setOnClickListener {
            val intent = Intent(this, AdminBooksActivity::class.java)
            startActivity(intent)
        }

        cardTotalUsers.setOnClickListener {
            val intent = Intent(this, AdminUsersActivity::class.java)
            startActivity(intent)
        }

        cardReviews.setOnClickListener {
            val intent = Intent(this, AdminReviewsActivity::class.java)
            startActivity(intent)
        }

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
            AuthRepository.logout(this)
            val intent = Intent(this, LoginActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            finish()
        }
    }
}
