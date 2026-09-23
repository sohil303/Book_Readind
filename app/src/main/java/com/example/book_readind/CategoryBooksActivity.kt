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
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class CategoryBooksActivity : AppCompatActivity() {

    private lateinit var btnBack: ImageView
    private lateinit var tvCategoryTitle: TextView
    private lateinit var btnSearch: ImageView
    private lateinit var imgCategoryIcon: ImageView
    private lateinit var tvCategoryHeading: TextView
    private lateinit var tvCategoryBookCount: TextView
    private lateinit var rvCategoryBooks: RecyclerView
    private lateinit var tvNoBooks: TextView

    // Bottom Navigation
    private lateinit var navHome: LinearLayout
    private lateinit var navCategories: LinearLayout
    private lateinit var navFavorites: LinearLayout
    private lateinit var navProfile: LinearLayout

    private lateinit var adapter: CategoryBooksAdapter
    private var categoryName: String = "Programming"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_category_books)

        categoryName = intent.getStringExtra("category_name") ?: "Programming"

        findViewById<View>(R.id.categoryBooksMain)?.let { mainView ->
            ViewCompat.setOnApplyWindowInsetsListener(mainView) { v, insets ->
                val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
                v.setPadding(systemBars.left, systemBars.top, systemBars.right, 0)
                insets
            }
        }

        initViews()
        setupCategoryHeader()
        setupRecyclerView()
        setupListeners()
    }

    private fun initViews() {
        btnBack = findViewById(R.id.btnBack)
        tvCategoryTitle = findViewById(R.id.tvCategoryTitle)
        btnSearch = findViewById(R.id.btnSearch)
        imgCategoryIcon = findViewById(R.id.imgCategoryIcon)
        tvCategoryHeading = findViewById(R.id.tvCategoryHeading)
        tvCategoryBookCount = findViewById(R.id.tvCategoryBookCount)
        rvCategoryBooks = findViewById(R.id.rvCategoryBooks)
        tvNoBooks = findViewById(R.id.tvNoBooks)

        navHome = findViewById(R.id.navHome)
        navCategories = findViewById(R.id.navCategories)
        navFavorites = findViewById(R.id.navFavorites)
        navProfile = findViewById(R.id.navProfile)
    }

    private fun setupCategoryHeader() {
        tvCategoryTitle.text = when (categoryName.lowercase()) {
            "ai" -> "AI & Technology"
            "novels" -> "Novels"
            else -> "$categoryName Books"
        }

        tvCategoryHeading.text = when (categoryName.lowercase()) {
            "ai" -> "Artificial Intelligence"
            else -> categoryName
        }

        // Set matching vector icon
        when (categoryName.lowercase()) {
            "programming" -> imgCategoryIcon.setImageResource(R.drawable.ic_cat_programming)
            "novels" -> imgCategoryIcon.setImageResource(R.drawable.ic_cat_novels)
            "science" -> imgCategoryIcon.setImageResource(R.drawable.ic_cat_science)
            "history" -> imgCategoryIcon.setImageResource(R.drawable.ic_cat_history)
            "business" -> imgCategoryIcon.setImageResource(R.drawable.ic_cat_business)
            "ai" -> imgCategoryIcon.setImageResource(R.drawable.ic_cat_ai)
            else -> imgCategoryIcon.setImageResource(R.drawable.ic_categories)
        }
    }

    override fun onResume() {
        super.onResume()
        BookRepository.loadCustomBooks(this)
        setupRecyclerView()
    }

    private fun setupRecyclerView() {
        BookRepository.loadCustomBooks(this)
        val books = BookRepository.getBooksByCategory(categoryName)
        tvCategoryBookCount.text = "${books.size} Books Available"

        if (books.isEmpty()) {
            tvNoBooks.visibility = View.VISIBLE
            rvCategoryBooks.visibility = View.GONE
        } else {
            tvNoBooks.visibility = View.GONE
            rvCategoryBooks.visibility = View.VISIBLE
        }

        val sp = getSharedPreferences("UserFavorites", Context.MODE_PRIVATE)
        val initialFavorites = sp.getStringSet("favorite_ids", emptySet()) ?: emptySet()

        adapter = CategoryBooksAdapter(
            books = books,
            initialFavorites = initialFavorites,
            onBookClick = { book ->
                val intent = Intent(this, BookDetailActivity::class.java)
                intent.putExtra("book_id", book.id)
                intent.putExtra("book_title", book.title)
                startActivity(intent)
            },
            onReadNowClick = { book ->
                val intent = Intent(this, BookReadingActivity::class.java)
                intent.putExtra("book_id", book.id)
                intent.putExtra("book_title", book.title)
                startActivity(intent)
            },
            onFavoriteToggle = { book, isFav ->
                val prefs = getSharedPreferences("UserFavorites", Context.MODE_PRIVATE)
                val savedIds = prefs.getStringSet("favorite_ids", emptySet())?.toMutableSet() ?: mutableSetOf()
                if (isFav) {
                    savedIds.add(book.id)
                } else {
                    savedIds.remove(book.id)
                }
                prefs.edit().putStringSet("favorite_ids", savedIds).apply()
                val msg = if (isFav) "Added '${book.title}' to Favorites" else "Removed '${book.title}' from Favorites"
                Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
            }
        )

        rvCategoryBooks.layoutManager = LinearLayoutManager(this)
        rvCategoryBooks.adapter = adapter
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
