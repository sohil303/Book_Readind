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
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.book_readind.firebase.AuthRepository
import com.example.book_readind.firebase.FavoriteFirebaseRepository
import com.example.book_readind.firebase.FirebaseManager
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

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

        findViewById<View>(R.id.favoritesMain)?.let { mainView ->
            ViewCompat.setOnApplyWindowInsetsListener(mainView) { v, insets ->
                val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
                v.setPadding(systemBars.left, systemBars.top, systemBars.right, 0)
                insets
            }
        }

        initViews()
        NavigationDrawerHelper.setupDrawerHeader(this, false)
        setupRecyclerView()
        setupRealtimeFavorites()
        setupListeners()

        onBackPressedDispatcher.addCallback(this, object : androidx.activity.OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                if (drawerLayout.isDrawerOpen(GravityCompat.START)) {
                    drawerLayout.closeDrawer(GravityCompat.START)
                } else {
                    val intent = Intent(this@FavoritesActivity, DashboardActivity::class.java)
                    intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
                    startActivity(intent)
                    finish()
                }
            }
        })
    }

    override fun onResume() {
        super.onResume()
        NavigationDrawerHelper.setupDrawerHeader(this, false)
    }

    private fun initViews() {
        drawerLayout = findViewById(R.id.drawerLayout)
        btnBack = findViewById(R.id.btnBack)
        btnSearch = findViewById(R.id.btnSearch)
        tvSavedCount = findViewById(R.id.tvSavedCount)
        tvSortOrder = findViewById(R.id.tvSortOrder)
        rvFavorites = findViewById(R.id.rvFavorites)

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
                val pos = if (position in favoriteBooks.indices && favoriteBooks[position].bookId == book.bookId) {
                    position
                } else {
                    favoriteBooks.indexOfFirst { it.bookId == book.bookId }
                }
                if (pos != -1) {
                    favoriteBooks.removeAt(pos)
                    favoritesAdapter.notifyItemRemoved(pos)
                    tvSavedCount.text = "${favoriteBooks.size} Saved Books"
                }
                val uid = FirebaseManager.currentUserId
                if (uid != null) {
                    lifecycleScope.launch {
                        val fbBook = com.example.book_readind.models.Book(
                            bookId = book.bookId,
                            title = book.title,
                            author = book.author,
                            coverImage = book.coverUrl,
                            rating = book.rating
                        )
                        FavoriteFirebaseRepository.toggleFavorite(uid, fbBook)
                    }
                }
            }
        )
        rvFavorites.layoutManager = LinearLayoutManager(this)
        rvFavorites.adapter = favoritesAdapter
    }

    private fun setupRealtimeFavorites() {
        val uid = FirebaseManager.currentUserId
        if (uid != null) {
            lifecycleScope.launch {
                FavoriteFirebaseRepository.getUserFavoritesLive(uid).collectLatest { favList ->
                    favoriteBooks.clear()
                    for (fav in favList) {
                        favoriteBooks.add(
                            FavoriteBookItem(
                                bookId = fav.bookId,
                                title = fav.bookTitle,
                                author = fav.bookAuthor,
                                rating = fav.bookRating,
                                category = "Favorite",
                                coverUrl = fav.bookCoverImage,
                                isFavorite = true
                            )
                        )
                    }
                    tvSavedCount.text = "${favoriteBooks.size} Saved Books"
                    favoritesAdapter.notifyDataSetChanged()
                }
            }
        } else {
            tvSavedCount.text = "0 Saved Books"
        }
    }

    private fun setupListeners() {
        btnBack.setOnClickListener {
            if (isTaskRoot) {
                val intent = Intent(this, DashboardActivity::class.java)
                startActivity(intent)
                finish()
            } else {
                finish()
            }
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
            AuthRepository.logout()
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
            Toast.makeText(this, "Sorted", Toast.LENGTH_SHORT).show()
        }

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
        }

        navFavorites.setOnClickListener {
            // Already here
        }

        navProfile.setOnClickListener {
            val intent = Intent(this, ProfileActivity::class.java)
            startActivity(intent)
            @Suppress("DEPRECATION")
            overridePendingTransition(0, 0)
        }
    }
}
