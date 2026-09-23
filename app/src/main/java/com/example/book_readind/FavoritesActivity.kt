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
import androidx.core.view.GravityCompat
import androidx.drawerlayout.widget.DrawerLayout
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class FavoritesActivity : AppCompatActivity() {

    private lateinit var drawerLayout: DrawerLayout
    private lateinit var btnBack: ImageView
    private lateinit var btnSearch: ImageView
    private lateinit var tvSavedCount: TextView
    private lateinit var tvSortOrder: TextView
    private lateinit var rvFavorites: RecyclerView
    private lateinit var favoritesAdapter: FavoritesAdapter

    // Drawer items
    private lateinit var itemDrawerLibrary: LinearLayout
    private lateinit var itemDrawerDownloads: LinearLayout
    private lateinit var itemDrawerHistory: LinearLayout
    private lateinit var itemDrawerSettings: LinearLayout
    private lateinit var itemDrawerHelp: LinearLayout
    private lateinit var itemDrawerLogout: LinearLayout

    // Bottom Navigation
    private lateinit var navHome: LinearLayout
    private lateinit var navCategories: LinearLayout
    private lateinit var navFavorites: LinearLayout
    private lateinit var navProfile: LinearLayout

    private val favoriteBooks = mutableListOf<FavoriteBookItem>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_favorites)

        // Handle edge-to-edge system insets
        findViewById<View>(R.id.favoritesMain)?.let { mainView ->
            ViewCompat.setOnApplyWindowInsetsListener(mainView) { v, insets ->
                val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
                v.setPadding(systemBars.left, systemBars.top, systemBars.right, 0)
                insets
            }
        }

        initViews()
        loadFavorites()
        setupRecyclerView()
        setupListeners()
    }

    override fun onResume() {
        super.onResume()
        loadFavorites()
    }

    private fun initViews() {
        drawerLayout = findViewById(R.id.drawerLayout)
        btnBack = findViewById(R.id.btnBack)
        btnSearch = findViewById(R.id.btnSearch)
        tvSavedCount = findViewById(R.id.tvSavedCount)
        tvSortOrder = findViewById(R.id.tvSortOrder)
        rvFavorites = findViewById(R.id.rvFavorites)

        // Drawer items
        itemDrawerLibrary = findViewById(R.id.itemDrawerLibrary)
        itemDrawerDownloads = findViewById(R.id.itemDrawerDownloads)
        itemDrawerHistory = findViewById(R.id.itemDrawerHistory)
        itemDrawerSettings = findViewById(R.id.itemDrawerSettings)
        itemDrawerHelp = findViewById(R.id.itemDrawerHelp)
        itemDrawerLogout = findViewById(R.id.itemDrawerLogout)

        navHome = findViewById(R.id.navHome)
        navCategories = findViewById(R.id.navCategories)
        navFavorites = findViewById(R.id.navFavorites)
        navProfile = findViewById(R.id.navProfile)
    }

    private fun loadFavorites() {
        val sp = getSharedPreferences("UserFavorites", Context.MODE_PRIVATE)
        val savedIds = sp.getStringSet("favorite_ids", emptySet()) ?: emptySet()
        
        favoriteBooks.clear()
        BookRepository.loadCustomBooks(this)
        
        val allBooks = BookRepository.activeBooks
        for (book in allBooks) {
            if (savedIds.contains(book.id)) {
                val category = book.genres.firstOrNull() ?: "General"
                favoriteBooks.add(
                    FavoriteBookItem(
                        bookId = book.id,
                        title = book.title,
                        author = book.author,
                        rating = book.rating,
                        category = category,
                        coverResId = book.coverResId,
                        isFavorite = true
                    )
                )
            }
        }
        
        tvSavedCount.text = "${favoriteBooks.size} Saved Books"
        if (::favoritesAdapter.isInitialized) {
            favoritesAdapter.notifyDataSetChanged()
        }
    }

    private fun saveFavorites() {
        val sp = getSharedPreferences("UserFavorites", Context.MODE_PRIVATE)
        val activeIds = favoriteBooks.filter { it.isFavorite }.map { it.bookId }.toSet()
        sp.edit().putStringSet("favorite_ids", activeIds).apply()
    }

    private fun setupRecyclerView() {
        favoritesAdapter = FavoritesAdapter(
            favoriteList = favoriteBooks,
            onBookClick = { book ->
                val intent = Intent(this, BookDetailActivity::class.java)
                intent.putExtra("book_id", book.bookId)
                intent.putExtra("book_title", book.title)
                startActivity(intent)
            },
            onReadNowClick = { book ->
                val intent = Intent(this, BookReadingActivity::class.java)
                intent.putExtra("book_id", book.bookId)
                intent.putExtra("book_title", book.title)
                startActivity(intent)
            },
            onHeartClick = { book, position ->
                book.isFavorite = !book.isFavorite
                favoritesAdapter.notifyItemChanged(position)
                saveFavorites()
                val msg = if (book.isFavorite) "Added to favorites" else "Removed from favorites"
                Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
                val activeCount = favoriteBooks.count { it.isFavorite }
                tvSavedCount.text = "$activeCount Saved Books"
            }
        )
        rvFavorites.layoutManager = LinearLayoutManager(this)
        rvFavorites.adapter = favoritesAdapter
    }

    private fun setupListeners() {
        btnBack.setOnClickListener {
            finish()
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
            val sharedPreferences = getSharedPreferences("UserData", Context.MODE_PRIVATE)
            sharedPreferences.edit().putBoolean("isLoggedIn", false).apply()
            val intent = Intent(this, LoginActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            finish()
        }

        btnSearch.setOnClickListener {
            val intent = Intent(this, SearchActivity::class.java)
            startActivity(intent)
            @Suppress("DEPRECATION")
            overridePendingTransition(0, 0)
        }

        tvSortOrder.setOnClickListener {
            favoriteBooks.reverse()
            favoritesAdapter.notifyDataSetChanged()
            Toast.makeText(this, "List sorted", Toast.LENGTH_SHORT).show()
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
            // Already on Favorites
        }

        navProfile.setOnClickListener {
            val intent = Intent(this, ProfileActivity::class.java)
            startActivity(intent)
            @Suppress("DEPRECATION")
            overridePendingTransition(0, 0)
            finish()
        }
    }
}
