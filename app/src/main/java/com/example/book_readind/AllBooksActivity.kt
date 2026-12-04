package com.example.book_readind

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
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.book_readind.firebase.BookFirebaseRepository
import com.example.book_readind.firebase.FavoriteFirebaseRepository
import com.example.book_readind.firebase.FirebaseManager
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class AllBooksActivity : AppCompatActivity() {

    private lateinit var btnBack: ImageView
    private lateinit var btnSearch: ImageView
    private lateinit var rvAllBooks: RecyclerView
    private lateinit var allBooksAdapter: AllBooksAdapter

    // Bottom Navigation
    private lateinit var navHome: LinearLayout
    private lateinit var navCategories: LinearLayout
    private lateinit var navFavorites: LinearLayout
    private lateinit var navProfile: LinearLayout

    private var currentFavoriteIds = mutableSetOf<String>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_all_books)

        // Handle edge-to-edge system insets
        findViewById<View>(R.id.allBooksMain)?.let { mainView ->
            ViewCompat.setOnApplyWindowInsetsListener(mainView) { v, insets ->
                val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
                v.setPadding(systemBars.left, systemBars.top, systemBars.right, 0)
                insets
            }
        }

        initViews()
        setupRecyclerView()
        setupRealtimeData()
        setupListeners()
    }

    private fun initViews() {
        btnBack = findViewById(R.id.btnBack)
        btnSearch = findViewById(R.id.btnSearch)
        rvAllBooks = findViewById(R.id.rvAllBooks)

        navHome = findViewById(R.id.navHome)
        navCategories = findViewById(R.id.navCategories)
        navFavorites = findViewById(R.id.navFavorites)
        navProfile = findViewById(R.id.navProfile)
    }

    private fun setupRecyclerView() {
        rvAllBooks.layoutManager = GridLayoutManager(this, 2)
        allBooksAdapter = AllBooksAdapter(
            bookList = emptyList(),
            favoriteIds = currentFavoriteIds,
            showFavoriteButton = true,
            onFavoriteToggle = { bookModel, isFav ->
                val uid = FirebaseManager.currentUserId
                if (uid != null) {
                    lifecycleScope.launch {
                        val fbBook = com.example.book_readind.models.Book(
                            bookId = bookModel.id,
                            title = bookModel.title,
                            author = bookModel.author,
                            coverImage = bookModel.frontCoverUri ?: "",
                            rating = bookModel.rating
                        )
                        FavoriteFirebaseRepository.toggleFavorite(uid, fbBook)
                    }
                } else {
                    Toast.makeText(this, "Please log in to add favorites", Toast.LENGTH_SHORT).show()
                }
            },
            onItemClick = { book ->
                val intent = Intent(this, BookDetailActivity::class.java)
                intent.putExtra("book_id", book.id)
                intent.putExtra("book_title", book.title)
                startActivity(intent)
            }
        )
        rvAllBooks.adapter = allBooksAdapter
    }

    private fun setupRealtimeData() {
        val uid = FirebaseManager.currentUserId.orEmpty()
        if (uid.isNotEmpty()) {
            lifecycleScope.launch {
                FavoriteFirebaseRepository.getUserFavoritesLive(uid).collectLatest { favs ->
                    currentFavoriteIds.clear()
                    currentFavoriteIds.addAll(favs.map { it.bookId })
                    allBooksAdapter.updateBooks(BookRepository.activeBooks, currentFavoriteIds)
                }
            }
        }

        lifecycleScope.launch {
            BookFirebaseRepository.getAllBooksLive().collectLatest { firebaseBooks ->
                BookRepository.syncWithFirebaseBooks(firebaseBooks)
                allBooksAdapter.updateBooks(BookRepository.activeBooks, currentFavoriteIds)
            }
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

        btnSearch.setOnClickListener {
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
}
