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
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.button.MaterialButton
import com.google.android.material.card.MaterialCardView

class BookDetailActivity : AppCompatActivity() {

    private lateinit var btnBack: ImageView
    private lateinit var btnOptions: ImageView
    private lateinit var tvBookDetailTitle: TextView
    private lateinit var tvBookDetailAuthor: TextView
    private lateinit var tvRatingReviews: TextView
    private lateinit var tvBookDescription: TextView
    private lateinit var tvReadMore: TextView
    private lateinit var btnReadNow: MaterialButton
    private lateinit var btnFavorite: MaterialCardView
    private lateinit var imgFavoriteHeart: ImageView

    // Bottom Navigation
    private lateinit var navHome: LinearLayout
    private lateinit var navCategories: LinearLayout
    private lateinit var navFavorites: LinearLayout
    private lateinit var navProfile: LinearLayout

    private var isExpanded = false
    private var isFavorited = false
    private lateinit var currentBook: BookModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_book_detail)

        // Handle edge-to-edge system insets
        findViewById<View>(R.id.bookDetailMain)?.let { mainView ->
            ViewCompat.setOnApplyWindowInsetsListener(mainView) { v, insets ->
                val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
                v.setPadding(systemBars.left, systemBars.top, systemBars.right, 0)
                insets
            }
        }

        initViews()
        loadBookData()
        setupListeners()
    }

    private fun initViews() {
        btnBack = findViewById(R.id.btnBack)
        btnOptions = findViewById(R.id.btnOptions)
        tvBookDetailTitle = findViewById(R.id.tvBookDetailTitle)
        tvBookDetailAuthor = findViewById(R.id.tvBookDetailAuthor)
        tvRatingReviews = findViewById(R.id.tvRatingReviews)
        tvBookDescription = findViewById(R.id.tvBookDescription)
        tvReadMore = findViewById(R.id.tvReadMore)
        btnReadNow = findViewById(R.id.btnReadNow)
        btnFavorite = findViewById(R.id.btnFavorite)
        imgFavoriteHeart = findViewById(R.id.imgFavoriteHeart)

        navHome = findViewById(R.id.navHome)
        navCategories = findViewById(R.id.navCategories)
        navFavorites = findViewById(R.id.navFavorites)
        navProfile = findViewById(R.id.navProfile)
    }

    private fun loadBookData() {
        BookRepository.loadCustomBooks(this)
        val idExtra = intent.getStringExtra("book_id").orEmpty()
        val titleExtra = intent.getStringExtra("book_title").orEmpty()

        currentBook = if (idExtra.isNotEmpty()) {
            BookRepository.getBookById(idExtra)
        } else if (titleExtra.isNotEmpty()) {
            BookRepository.getBookByTitle(titleExtra)
        } else {
            BookRepository.getBookById("")
        }

        val imgCover: ImageView = findViewById(R.id.imgBookCover)
        imgCover.setImageResource(currentBook.coverResId)

        tvBookDetailTitle.text = currentBook.title
        tvBookDetailAuthor.text = currentBook.author
        tvRatingReviews.text = "${currentBook.rating} (${currentBook.reviewCount})"

        findViewById<TextView>(R.id.tvMetricPages).text = currentBook.pagesCount.toString()
        findViewById<TextView>(R.id.tvMetricLanguage).text = currentBook.language
        findViewById<TextView>(R.id.tvMetricSize).text = currentBook.fileSize

        tvBookDescription.text = currentBook.description

        val sp = getSharedPreferences("UserFavorites", Context.MODE_PRIVATE)
        val savedIds = sp.getStringSet("favorite_ids", emptySet()) ?: emptySet()
        isFavorited = savedIds.contains(currentBook.id)
        updateFavoriteUI()
    }

    private fun updateFavoriteUI() {
        if (isFavorited) {
            imgFavoriteHeart.setImageResource(R.drawable.ic_heart_filled_red)
            imgFavoriteHeart.clearColorFilter()
            btnFavorite.setCardBackgroundColor(ContextCompat.getColor(this, R.color.favorite_red_light))
            btnFavorite.strokeColor = ContextCompat.getColor(this, R.color.favorite_red)
        } else {
            imgFavoriteHeart.setImageResource(R.drawable.ic_favorites)
            imgFavoriteHeart.setColorFilter(ContextCompat.getColor(this, R.color.favorite_red))
            btnFavorite.setCardBackgroundColor(ContextCompat.getColor(this, R.color.white))
            btnFavorite.strokeColor = ContextCompat.getColor(this, R.color.favorite_red)
        }
    }

    private fun setupListeners() {
        btnBack.setOnClickListener {
            finish()
        }

        btnOptions.setOnClickListener {
            Toast.makeText(this, "Options clicked", Toast.LENGTH_SHORT).show()
        }

        // Toggle Read More / Read Less
        tvReadMore.setOnClickListener {
            isExpanded = !isExpanded
            if (isExpanded) {
                tvBookDescription.maxLines = Int.MAX_VALUE
                tvReadMore.text = "Read Less ⌃"
            } else {
                tvBookDescription.maxLines = 6
                tvReadMore.text = "Read More ⌵"
            }
        }

        // Read Now button -> open BookReadingActivity with book ID
        btnReadNow.setOnClickListener {
            val intent = Intent(this, BookReadingActivity::class.java)
            intent.putExtra("book_id", currentBook.id)
            intent.putExtra("book_title", currentBook.title)
            startActivity(intent)
        }

        // Favorite Toggle
        btnFavorite.setOnClickListener {
            isFavorited = !isFavorited
            val sp = getSharedPreferences("UserFavorites", Context.MODE_PRIVATE)
            val savedIds = sp.getStringSet("favorite_ids", emptySet())?.toMutableSet() ?: mutableSetOf()
            if (isFavorited) {
                savedIds.add(currentBook.id)
                Toast.makeText(this, "Added to Favorites", Toast.LENGTH_SHORT).show()
            } else {
                savedIds.remove(currentBook.id)
                Toast.makeText(this, "Removed from Favorites", Toast.LENGTH_SHORT).show()
            }
            sp.edit().putStringSet("favorite_ids", savedIds).apply()
            updateFavoriteUI()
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
