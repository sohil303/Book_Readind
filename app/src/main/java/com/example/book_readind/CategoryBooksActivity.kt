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
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.book_readind.firebase.BookFirebaseRepository
import com.example.book_readind.firebase.FavoriteFirebaseRepository
import com.example.book_readind.firebase.FirebaseManager
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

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
    private var favoriteIds = mutableSetOf<String>()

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
        setupRealtimeData()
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

    private fun setupRecyclerView() {
        adapter = CategoryBooksAdapter(
            books = emptyList(),
            initialFavorites = favoriteIds,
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
                intent.putExtra("book_pdf_uri", book.pdfUri ?: "")
                startActivity(intent)
            },
            onFavoriteToggle = { book, _ ->
                val uid = FirebaseManager.currentUserId
                if (uid != null) {
                    lifecycleScope.launch {
                        val fbBook = com.example.book_readind.models.Book(
                            bookId = book.id,
                            title = book.title,
                            author = book.author,
                            coverImage = book.frontCoverUri ?: "",
                            rating = book.rating
                        )
                        FavoriteFirebaseRepository.toggleFavorite(uid, fbBook)
                    }
                }
            }
        )
        rvCategoryBooks.layoutManager = LinearLayoutManager(this)
        rvCategoryBooks.adapter = adapter
    }

    private fun setupRealtimeData() {
        val uid = FirebaseManager.currentUserId.orEmpty()
        if (uid.isNotEmpty()) {
            lifecycleScope.launch {
                FavoriteFirebaseRepository.getUserFavoritesLive(uid).collectLatest { favs ->
                    favoriteIds.clear()
                    favoriteIds.addAll(favs.map { it.bookId })
                }
            }
        }

        lifecycleScope.launch {
            BookFirebaseRepository.getBooksByCategory(categoryName).collectLatest { fbBooks ->
                if (fbBooks.isNotEmpty()) {
                    BookRepository.syncWithFirebaseBooks(fbBooks)
                }
                val books = if (fbBooks.isNotEmpty()) {
                    fbBooks.map { b ->
                        BookModel(
                            id = b.bookId,
                            title = b.title,
                            author = b.author,
                            rating = b.rating,
                            reviewCount = "${b.totalReviews} reviews",
                            pagesCount = if (b.totalPages > 0) b.totalPages else 320,
                            language = b.language,
                            fileSize = if (b.fileSize.isNotEmpty()) b.fileSize else "10 MB",
                            coverResId = R.drawable.book_cover_ancient_code,
                            description = b.description,
                            genres = listOf(if (b.categoryName.isNotEmpty()) b.categoryName else categoryName),
                            publisher = b.publisher,
                            frontCoverUri = b.coverImage.ifEmpty { null },
                            backCoverUri = b.backCoverImage.ifEmpty { null },
                            pdfUri = b.pdfUrl.ifEmpty { null },
                            pdfName = "${b.title}.pdf",
                            pages = emptyList(),
                            status = b.status
                        )
                    }
                } else {
                    BookRepository.getBooksByCategory(categoryName)
                }

                if (books.isEmpty()) {
                    tvNoBooks.visibility = View.VISIBLE
                    rvCategoryBooks.visibility = View.GONE
                    tvCategoryBookCount.text = "0 Books Available"
                } else {
                    tvNoBooks.visibility = View.GONE
                    rvCategoryBooks.visibility = View.VISIBLE
                    tvCategoryBookCount.text = "${books.size} Books Available"
                    adapter.updateData(books)
                }
            }
        }
    }

    private fun setupListeners() {
        btnBack.setOnClickListener {
            if (isTaskRoot) {
                val intent = Intent(this, CategoriesActivity::class.java)
                startActivity(intent)
                finish()
            } else {
                finish()
            }
        }

        btnSearch.setOnClickListener {
            val intent = Intent(this, SearchActivity::class.java)
            intent.putExtra("query", categoryName)
            startActivity(intent)
        }

        val userPrefs = getSharedPreferences("UserData", Context.MODE_PRIVATE)
        val isAdmin = userPrefs.getBoolean("isAdmin", false)

        navHome.setOnClickListener {
            val targetClass = if (isAdmin) AdminDashboardActivity::class.java else DashboardActivity::class.java
            val intent = Intent(this, targetClass)
            intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            startActivity(intent)
            finish()
        }

        navCategories.setOnClickListener {
            val targetClass = if (isAdmin) AdminCategoriesActivity::class.java else CategoriesActivity::class.java
            startActivity(Intent(this, targetClass))
            finish()
        }

        navFavorites.setOnClickListener {
            val targetClass = if (isAdmin) AdminBooksActivity::class.java else FavoritesActivity::class.java
            startActivity(Intent(this, targetClass))
            finish()
        }

        navProfile.setOnClickListener {
            val targetClass = if (isAdmin) AdminProfileActivity::class.java else ProfileActivity::class.java
            startActivity(Intent(this, targetClass))
            finish()
        }
    }
}
