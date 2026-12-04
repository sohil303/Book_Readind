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
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.book_readind.firebase.AuthRepository
import com.example.book_readind.firebase.BookFirebaseRepository
import com.example.book_readind.firebase.FavoriteFirebaseRepository
import com.example.book_readind.firebase.FirebaseManager
import com.example.book_readind.firebase.UserFirebaseRepository
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class DashboardActivity : AppCompatActivity() {

    private lateinit var drawerLayout: DrawerLayout
    private lateinit var tvWelcomeName: TextView
    private lateinit var btnMenu: ImageView
    private lateinit var btnTopSearch: ImageView
    private lateinit var cardSearch: View
    private lateinit var etSearch: View
    private lateinit var tvSeeAll: TextView
    private lateinit var rvRecentBooks: RecyclerView
    private lateinit var recentBooksAdapter: RecentBooksAdapter
    private lateinit var rvPopularBooks: RecyclerView
    private lateinit var popularBooksAdapter: AllBooksAdapter

    private lateinit var navCategories: LinearLayout
    private lateinit var navFavorites: LinearLayout
    private lateinit var navProfile: LinearLayout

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
        setContentView(R.layout.activity_dashboard)

        // Handle edge-to-edge system bar padding
        findViewById<View>(R.id.dashboardMain)?.let { mainView ->
            ViewCompat.setOnApplyWindowInsetsListener(mainView) { v, insets ->
                val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
                v.setPadding(systemBars.left, systemBars.top, systemBars.right, 0)
                insets
            }
        }

        initViews()
        setupRecyclerViews()
        setupRealtimeUserData()
        setupRealtimeBooksData()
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
        drawerLayout = findViewById(R.id.drawerLayout)
        tvWelcomeName = findViewById(R.id.tvWelcomeName)
        btnMenu = findViewById(R.id.btnMenu)
        btnTopSearch = findViewById(R.id.btnTopSearch)
        cardSearch = findViewById(R.id.cardSearch)
        etSearch = findViewById(R.id.etSearch)
        tvSeeAll = findViewById(R.id.tvSeeAll)
        rvRecentBooks = findViewById(R.id.rvRecentBooks)
        rvPopularBooks = findViewById(R.id.rvPopularBooks)

        navCategories = findViewById(R.id.navCategories)
        navFavorites = findViewById(R.id.navFavorites)
        navProfile = findViewById(R.id.navProfile)

        // Bind drawer items
        itemDrawerLibrary = findViewById(R.id.itemDrawerLibrary)
        itemDrawerDownloads = findViewById(R.id.itemDrawerDownloads)
        itemDrawerHistory = findViewById(R.id.itemDrawerHistory)
        itemDrawerSettings = findViewById(R.id.itemDrawerSettings)
        itemDrawerHelp = findViewById(R.id.itemDrawerHelp)
        itemDrawerLogout = findViewById(R.id.itemDrawerLogout)
    }

    private fun setupRecyclerViews() {
        rvRecentBooks.layoutManager = LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)
        recentBooksAdapter = RecentBooksAdapter(emptyList()) { book ->
            openBookDetail(book)
        }
        rvRecentBooks.adapter = recentBooksAdapter

        rvPopularBooks.layoutManager = GridLayoutManager(this, 2)
        popularBooksAdapter = AllBooksAdapter(
            bookList = emptyList(),
            favoriteIds = mutableSetOf(),
            showFavoriteButton = false,
            onFavoriteToggle = null,
            onItemClick = { book ->
                openBookDetail(book)
            }
        )
        rvPopularBooks.adapter = popularBooksAdapter
    }

    override fun onResume() {
        super.onResume()
        val sp = getSharedPreferences("UserData", Context.MODE_PRIVATE)
        val name = sp.getString("userName", "Reader")
        tvWelcomeName.text = "Hello, $name 👋"
        NavigationDrawerHelper.setupDrawerHeader(this, false)
    }

    private fun setupRealtimeUserData() {
        val sp = getSharedPreferences("UserData", Context.MODE_PRIVATE)
        val name = sp.getString("userName", "Reader")
        tvWelcomeName.text = "Hello, $name 👋"
        NavigationDrawerHelper.setupDrawerHeader(this, false)

        val uid = FirebaseManager.currentUserId
        if (uid != null) {
            lifecycleScope.launch {
                UserFirebaseRepository.getUserProfileLive(uid).collectLatest { user ->
                    if (user != null) {
                        tvWelcomeName.text = "Hello, ${user.fullName} 👋"
                        NavigationDrawerHelper.setupDrawerHeader(this@DashboardActivity, false)
                    }
                }
            }
        }
    }

    private fun setupRealtimeBooksData() {
        val uid = FirebaseManager.currentUserId.orEmpty()
        var currentFavIds: Set<String> = emptySet()

        if (uid.isNotEmpty()) {
            lifecycleScope.launch {
                FavoriteFirebaseRepository.getUserFavoritesLive(uid).collectLatest { favList ->
                    currentFavIds = favList.map { it.bookId }.toSet()
                    val books = BookRepository.activeBooks.distinctBy { it.id }.distinctBy { it.title.trim().lowercase() }
                    val popularList = if (books.size > 1) books.drop(1).take(8) else emptyList()
                    popularBooksAdapter.updateBooks(popularList, currentFavIds)
                }
            }
        }

        lifecycleScope.launch {
            BookFirebaseRepository.getAllBooksLive().collectLatest { firebaseBooks ->
                BookRepository.syncWithFirebaseBooks(firebaseBooks)
                val allBooks = BookRepository.activeBooks.distinctBy { it.id }.distinctBy { it.title.trim().lowercase() }
                recentBooksAdapter.updateBooks(allBooks.take(10))
                val popularList = if (allBooks.size > 1) allBooks.drop(1).take(8) else emptyList()
                popularBooksAdapter.updateBooks(popularList, currentFavIds)
            }
        }
    }

    private fun openBookDetail(book: BookModel) {
        val intent = Intent(this, BookDetailActivity::class.java)
        intent.putExtra("book_id", book.id)
        intent.putExtra("book_title", book.title)
        intent.putExtra("book_author", book.author)
        intent.putExtra("book_rating", book.rating)
        startActivity(intent)
    }

    private fun setupListeners() {
        // Hamburger Menu -> Open/Close Drawer
        btnMenu.setOnClickListener {
            if (drawerLayout.isDrawerOpen(GravityCompat.START)) {
                drawerLayout.closeDrawer(GravityCompat.START)
            } else {
                drawerLayout.openDrawer(GravityCompat.START)
            }
        }

        // Drawer Item Clicks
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

        val openSearchAction = View.OnClickListener {
            val intent = Intent(this, SearchActivity::class.java)
            startActivity(intent)
            @Suppress("DEPRECATION")
            overridePendingTransition(0, 0)
        }

        btnTopSearch.setOnClickListener(openSearchAction)
        cardSearch.setOnClickListener(openSearchAction)
        etSearch.setOnClickListener(openSearchAction)

        val openAllAction = View.OnClickListener {
            val intent = Intent(this, AllBooksActivity::class.java)
            startActivity(intent)
            @Suppress("DEPRECATION")
            overridePendingTransition(0, 0)
        }

        tvSeeAll.setOnClickListener(openAllAction)

        navCategories.setOnClickListener {
            val intent = Intent(this, CategoriesActivity::class.java)
            startActivity(intent)
            @Suppress("DEPRECATION")
            overridePendingTransition(0, 0)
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
    }

    private fun performLogout() {
        AuthRepository.logout()
        val sharedPreferences = getSharedPreferences("UserData", Context.MODE_PRIVATE)
        sharedPreferences.edit()
            .putBoolean("isLoggedIn", false)
            .putBoolean("isAdmin", false)
            .apply()

        Toast.makeText(this, "Logged out successfully", Toast.LENGTH_SHORT).show()
        val intent = Intent(this, LoginActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }
}
