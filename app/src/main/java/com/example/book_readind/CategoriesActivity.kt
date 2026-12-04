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
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.card.MaterialCardView

import androidx.core.view.GravityCompat
import androidx.drawerlayout.widget.DrawerLayout
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class CategoriesActivity : AppCompatActivity() {

    private lateinit var drawerLayout: DrawerLayout
    private lateinit var btnBack: ImageView
    private lateinit var btnTopSearch: ImageView
    private lateinit var navHome: LinearLayout
    private lateinit var navFavorites: LinearLayout
    private lateinit var navProfile: LinearLayout

    // Drawer items
    private lateinit var itemDrawerLibrary: LinearLayout
    private lateinit var itemDrawerDownloads: LinearLayout
    private lateinit var itemDrawerHistory: LinearLayout
    private lateinit var itemDrawerSettings: LinearLayout
    private lateinit var itemDrawerHelp: LinearLayout
    private lateinit var itemDrawerLogout: LinearLayout

    // Category Cards
    private lateinit var cardProgramming: MaterialCardView
    private lateinit var cardNovels: MaterialCardView
    private lateinit var cardScience: MaterialCardView
    private lateinit var cardHistory: MaterialCardView
    private lateinit var cardBusiness: MaterialCardView
    private lateinit var cardAi: MaterialCardView

    private lateinit var tvUserCountProgramming: android.widget.TextView
    private lateinit var tvUserCountNovels: android.widget.TextView
    private lateinit var tvUserCountScience: android.widget.TextView
    private lateinit var tvUserCountHistory: android.widget.TextView
    private lateinit var tvUserCountBusiness: android.widget.TextView
    private lateinit var tvUserCountAi: android.widget.TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_categories)

        // Handle edge-to-edge system bar padding
        findViewById<View>(R.id.categoriesMain)?.let { mainView ->
            ViewCompat.setOnApplyWindowInsetsListener(mainView) { v, insets ->
                val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
                v.setPadding(systemBars.left, systemBars.top, systemBars.right, 0)
                insets
            }
        }

        initViews()
        NavigationDrawerHelper.setupDrawerHeader(this, false)
        setupListeners()
        setupRealtimeCategoryCounts()

        onBackPressedDispatcher.addCallback(this, object : androidx.activity.OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                if (drawerLayout.isDrawerOpen(GravityCompat.START)) {
                    drawerLayout.closeDrawer(GravityCompat.START)
                } else {
                    val intent = Intent(this@CategoriesActivity, DashboardActivity::class.java)
                    intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
                    startActivity(intent)
                    finish()
                }
            }
        })
    }

    private fun initViews() {
        drawerLayout = findViewById(R.id.drawerLayout)
        btnBack = findViewById(R.id.btnBack)
        btnTopSearch = findViewById(R.id.btnTopSearch)
        navHome = findViewById(R.id.navHome)
        navFavorites = findViewById(R.id.navFavorites)
        navProfile = findViewById(R.id.navProfile)

        // Drawer items
        itemDrawerLibrary = findViewById(R.id.itemDrawerLibrary)
        itemDrawerDownloads = findViewById(R.id.itemDrawerDownloads)
        itemDrawerHistory = findViewById(R.id.itemDrawerHistory)
        itemDrawerSettings = findViewById(R.id.itemDrawerSettings)
        itemDrawerHelp = findViewById(R.id.itemDrawerHelp)
        itemDrawerLogout = findViewById(R.id.itemDrawerLogout)

        cardProgramming = findViewById(R.id.cardProgramming)
        cardNovels = findViewById(R.id.cardNovels)
        cardScience = findViewById(R.id.cardScience)
        cardHistory = findViewById(R.id.cardHistory)
        cardBusiness = findViewById(R.id.cardBusiness)
        cardAi = findViewById(R.id.cardAi)

        tvUserCountProgramming = findViewById(R.id.tvUserCountProgramming)
        tvUserCountNovels = findViewById(R.id.tvUserCountNovels)
        tvUserCountScience = findViewById(R.id.tvUserCountScience)
        tvUserCountHistory = findViewById(R.id.tvUserCountHistory)
        tvUserCountBusiness = findViewById(R.id.tvUserCountBusiness)
        tvUserCountAi = findViewById(R.id.tvUserCountAi)
    }

    override fun onResume() {
        super.onResume()
        NavigationDrawerHelper.setupDrawerHeader(this, false)
    }

    private fun setupRealtimeCategoryCounts() {
        lifecycleScope.launch {
            com.example.book_readind.firebase.BookFirebaseRepository.getAllBooksLive().collectLatest { allBooks ->
                val active = allBooks.filter { it.status.isEmpty() || it.status.equals("Active", ignoreCase = true) }

                fun countFor(cat: String): Int {
                    val catLow = cat.lowercase().trim()
                    return active.count { b ->
                        val bCat = b.categoryName.lowercase().trim()
                        val bId = b.categoryId.lowercase().trim()
                        bCat.equals(catLow) || bId.equals(catLow) || bCat.contains(catLow) ||
                        (catLow.contains("program") && bCat.contains("program")) ||
                        (catLow.contains("novel") && (bCat.contains("novel") || bCat.contains("fiction"))) ||
                        (catLow.contains("sci") && bCat.contains("sci")) ||
                        (catLow.contains("hist") && bCat.contains("hist")) ||
                        (catLow.contains("busi") && bCat.contains("busi")) ||
                        (catLow.contains("ai") && (bCat.contains("ai") || bCat.contains("intelligence")))
                    }
                }

                fun formatCount(count: Int): String = if (count == 1) "1 Book" else "$count Books"

                tvUserCountProgramming.text = formatCount(countFor("Programming"))
                tvUserCountNovels.text = formatCount(countFor("Novels"))
                tvUserCountScience.text = formatCount(countFor("Science"))
                tvUserCountHistory.text = formatCount(countFor("History"))
                tvUserCountBusiness.text = formatCount(countFor("Business"))
                tvUserCountAi.text = formatCount(countFor("AI"))
            }
        }
    }

    private fun setupListeners() {
        // Top bar back button -> return to previous or dashboard
        btnBack.setOnClickListener {
            if (isTaskRoot) {
                val intent = Intent(this, DashboardActivity::class.java)
                startActivity(intent)
                finish()
            } else {
                finish()
            }
        }

        // Drawer clicks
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
            performLogout()
        }

        btnTopSearch.setOnClickListener {
            val intent = Intent(this, SearchActivity::class.java)
            startActivity(intent)
            @Suppress("DEPRECATION")
            overridePendingTransition(0, 0)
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

        navFavorites.setOnClickListener {
            val intent = Intent(this, FavoritesActivity::class.java)
            startActivity(intent)
            @Suppress("DEPRECATION")
            overridePendingTransition(0, 0)
        }

        navProfile.setOnClickListener {
            val intent = Intent(this, ProfileActivity::class.java)
            startActivity(intent)
            @Suppress("DEPRECATION")
            overridePendingTransition(0, 0)
        }

        // Category Cards Clicks
        cardProgramming.setOnClickListener {
            openCategoryBooks("Programming")
        }

        cardNovels.setOnClickListener {
            openCategoryBooks("Novels")
        }

        cardScience.setOnClickListener {
            openCategoryBooks("Science")
        }

        cardHistory.setOnClickListener {
            openCategoryBooks("History")
        }

        cardBusiness.setOnClickListener {
            openCategoryBooks("Business")
        }

        cardAi.setOnClickListener {
            openCategoryBooks("AI")
        }
    }

    private fun openCategoryBooks(categoryName: String) {
        val intent = Intent(this, CategoryBooksActivity::class.java)
        intent.putExtra("category_name", categoryName)
        startActivity(intent)
    }

    private fun performLogout() {
        com.example.book_readind.firebase.AuthRepository.logout(this)
        Toast.makeText(this, "Logged out successfully", Toast.LENGTH_SHORT).show()
        val intent = Intent(this, LoginActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }
}
