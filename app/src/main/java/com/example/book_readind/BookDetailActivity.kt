package com.example.book_readind

import android.content.Context
import android.content.Intent
import android.graphics.Color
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
import androidx.lifecycle.lifecycleScope
import com.example.book_readind.firebase.BookFirebaseRepository
import com.example.book_readind.firebase.FavoriteFirebaseRepository
import com.example.book_readind.firebase.FirebaseManager
import com.example.book_readind.firebase.ReviewFirebaseRepository
import com.google.android.material.button.MaterialButton
import com.google.android.material.card.MaterialCardView
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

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

    // Rating Views
    private lateinit var cardRateBook: MaterialCardView
    private lateinit var rateStar1: ImageView
    private lateinit var rateStar2: ImageView
    private lateinit var rateStar3: ImageView
    private lateinit var rateStar4: ImageView
    private lateinit var rateStar5: ImageView
    private lateinit var tvUserRatingStatus: TextView

    // Genre Tag Views
    private lateinit var tvGenre1: TextView
    private lateinit var tvGenre2: TextView
    private lateinit var tvGenre3: TextView

    // Bottom Navigation
    private lateinit var navHome: LinearLayout
    private lateinit var navCategories: LinearLayout
    private lateinit var navFavorites: LinearLayout
    private lateinit var navProfile: LinearLayout

    private var isExpanded = false
    private var isFavorited = false
    private var isAdminUser = false
    private var hasUserRated = false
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

        cardRateBook = findViewById(R.id.cardRateBook)
        rateStar1 = findViewById(R.id.rateStar1)
        rateStar2 = findViewById(R.id.rateStar2)
        rateStar3 = findViewById(R.id.rateStar3)
        rateStar4 = findViewById(R.id.rateStar4)
        rateStar5 = findViewById(R.id.rateStar5)
        tvUserRatingStatus = findViewById(R.id.tvUserRatingStatus)

        tvGenre1 = findViewById(R.id.tvGenre1)
        tvGenre2 = findViewById(R.id.tvGenre2)
        tvGenre3 = findViewById(R.id.tvGenre3)

        navHome = findViewById(R.id.navHome)
        navCategories = findViewById(R.id.navCategories)
        navFavorites = findViewById(R.id.navFavorites)
        navProfile = findViewById(R.id.navProfile)
    }

    private fun loadBookData() {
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
        var isShowingFront = true
        ImageUtils.loadBookCover(this, currentBook.frontCoverUri, imgCover, currentBook.coverResId)

        // Allow tapping book cover to toggle between Front and Back cover
        if (!currentBook.backCoverUri.isNullOrEmpty()) {
            findViewById<View>(R.id.cardCoverLarge)?.setOnClickListener {
                isShowingFront = !isShowingFront
                val coverToShow = if (isShowingFront) currentBook.frontCoverUri else currentBook.backCoverUri
                ImageUtils.loadBookCover(this, coverToShow, imgCover, currentBook.coverResId)
                Toast.makeText(this, if (isShowingFront) "Showing Front Cover" else "Showing Back Cover", Toast.LENGTH_SHORT).show()
            }
        }

        tvBookDetailTitle.text = currentBook.title
        tvBookDetailAuthor.text = currentBook.author
        if (currentBook.rating <= 0.0) {
            tvRatingReviews.text = "No ratings yet"
        } else {
            tvRatingReviews.text = "${String.format("%.1f", currentBook.rating)} (${currentBook.reviewCount})"
        }

        findViewById<TextView>(R.id.tvMetricPages).text = currentBook.pagesCount.toString()
        findViewById<TextView>(R.id.tvMetricLanguage).text = currentBook.language
        findViewById<TextView>(R.id.tvMetricSize).text = currentBook.fileSize

        tvBookDescription.text = currentBook.description

        val genres = currentBook.genres
        tvGenre1.visibility = if (genres.isNotEmpty()) View.VISIBLE else View.GONE
        if (genres.isNotEmpty()) tvGenre1.text = genres[0]

        tvGenre2.visibility = if (genres.size > 1) View.VISIBLE else View.GONE
        if (genres.size > 1) tvGenre2.text = genres[1]

        tvGenre3.visibility = if (genres.size > 2) View.VISIBLE else View.GONE
        if (genres.size > 2) tvGenre3.text = genres[2]

        val userPrefs = getSharedPreferences("UserData", Context.MODE_PRIVATE)
        isAdminUser = userPrefs.getBoolean("isAdmin", false) || intent.getBooleanExtra("is_admin", false)

        if (isAdminUser) {
            cardRateBook.visibility = View.GONE
            btnFavorite.visibility = View.GONE
        } else {
            cardRateBook.visibility = View.VISIBLE
            btnFavorite.visibility = View.VISIBLE
            setupRatingListener()
            setupFavoriteListener()
        }
    }

    private fun setupFavoriteListener() {
        val uid = FirebaseManager.currentUserId
        if (uid != null) {
            lifecycleScope.launch {
                FavoriteFirebaseRepository.isFavoriteLive(uid, currentBook.id).collectLatest { fav ->
                    isFavorited = fav
                    updateFavoriteUI()
                }
            }
        }
    }

    private fun checkUserRating() {
        val uid = FirebaseManager.currentUserId ?: return
        val sp = getSharedPreferences("UserBookRatings", Context.MODE_PRIVATE)
        val localRating = sp.getInt("user_rated_${currentBook.id}_$uid", 0)
        if (localRating > 0) {
            hasUserRated = true
            updateRatingStarsUI(localRating)
            tvUserRatingStatus.text = "You rated this book $localRating / 5 ⭐"
            disableRatingStars()
            return
        }

        lifecycleScope.launch {
            val review = ReviewFirebaseRepository.getUserReviewForBook(uid, currentBook.id)
            if (review != null) {
                val r = review.rating.toInt().coerceIn(1, 5)
                hasUserRated = true
                sp.edit().putInt("user_rated_${currentBook.id}_$uid", r).apply()
                updateRatingStarsUI(r)
                tvUserRatingStatus.text = "You rated this book $r / 5 ⭐"
                disableRatingStars()
            }
        }
    }

    private fun disableRatingStars() {
        val stars = listOf(rateStar1, rateStar2, rateStar3, rateStar4, rateStar5)
        stars.forEach { star ->
            star.isClickable = false
        }
    }

    private fun setupRatingListener() {
        checkUserRating()
        val stars = listOf(rateStar1, rateStar2, rateStar3, rateStar4, rateStar5)
        stars.forEachIndexed { index, starView ->
            starView.setOnClickListener {
                if (hasUserRated) {
                    Toast.makeText(this, "You have already rated this book! ⭐", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }
                val rating = index + 1
                val uid = FirebaseManager.currentUserId
                if (uid == null) {
                    Toast.makeText(this, "Please log in to rate", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }

                lifecycleScope.launch {
                    val result = ReviewFirebaseRepository.submitReview(
                        bookId = currentBook.id,
                        bookTitle = currentBook.title,
                        rating = rating.toDouble(),
                        reviewText = "Rated $rating stars"
                    )

                    result.fold(
                        onSuccess = {
                            hasUserRated = true
                            val sp = getSharedPreferences("UserBookRatings", Context.MODE_PRIVATE)
                            sp.edit().putInt("user_rated_${currentBook.id}_$uid", rating).apply()
                            updateRatingStarsUI(rating)
                            tvUserRatingStatus.text = "You rated this book $rating / 5 ⭐"
                            disableRatingStars()
                            if (tvRatingReviews.text.toString().contains("No ratings", ignoreCase = true)) {
                                tvRatingReviews.text = "${String.format("%.1f", rating.toDouble())} (1 review)"
                            }
                            Toast.makeText(this@BookDetailActivity, "Rating saved successfully! ⭐", Toast.LENGTH_SHORT).show()
                        },
                        onFailure = { err ->
                            if (err.localizedMessage?.contains("already reviewed", ignoreCase = true) == true) {
                                hasUserRated = true
                                val sp = getSharedPreferences("UserBookRatings", Context.MODE_PRIVATE)
                                sp.edit().putInt("user_rated_${currentBook.id}_$uid", rating).apply()
                                updateRatingStarsUI(rating)
                                tvUserRatingStatus.text = "You rated this book $rating / 5 ⭐"
                                disableRatingStars()
                                Toast.makeText(this@BookDetailActivity, "You have already rated this book! ⭐", Toast.LENGTH_SHORT).show()
                            } else {
                                Toast.makeText(this@BookDetailActivity, err.localizedMessage ?: "Failed to save rating", Toast.LENGTH_SHORT).show()
                            }
                        }
                    )
                }
            }
        }
    }

    private fun updateRatingStarsUI(rating: Int) {
        val stars = listOf(rateStar1, rateStar2, rateStar3, rateStar4, rateStar5)
        for (i in stars.indices) {
            if (i < rating) {
                stars[i].setImageResource(R.drawable.ic_star_gold)
            } else {
                stars[i].setImageResource(R.drawable.ic_star_empty)
            }
        }
    }

    private fun updateFavoriteUI() {
        if (isFavorited) {
            imgFavoriteHeart.setImageResource(R.drawable.ic_heart_filled_red)
            imgFavoriteHeart.clearColorFilter()
            btnFavorite.setCardBackgroundColor(ContextCompat.getColor(this, R.color.favorite_red_light))
            btnFavorite.strokeColor = ContextCompat.getColor(this, R.color.favorite_red)
        } else {
            imgFavoriteHeart.setImageResource(R.drawable.ic_favorites)
            imgFavoriteHeart.setColorFilter(Color.parseColor("#0F172A"))
            btnFavorite.setCardBackgroundColor(ContextCompat.getColor(this, R.color.white))
            btnFavorite.strokeColor = Color.parseColor("#CBD5E1")
        }
    }

    private fun setupListeners() {
        btnBack.setOnClickListener {
            if (isTaskRoot) {
                val intent = if (isAdminUser) Intent(this, AdminBooksActivity::class.java) else Intent(this, DashboardActivity::class.java)
                startActivity(intent)
                finish()
            } else {
                finish()
            }
        }

        btnOptions.setOnClickListener {
            Toast.makeText(this, "Book: ${currentBook.title}", Toast.LENGTH_SHORT).show()
        }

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

        btnReadNow.setOnClickListener {
            val intent = Intent(this, BookReadingActivity::class.java)
            intent.putExtra("book_id", currentBook.id)
            intent.putExtra("book_title", currentBook.title)
            intent.putExtra("book_pdf_uri", currentBook.pdfUri ?: "")
            intent.putExtra("is_admin", isAdminUser)
            startActivity(intent)
        }

        btnFavorite.setOnClickListener {
            val uid = FirebaseManager.currentUserId
            if (uid == null) {
                Toast.makeText(this, "Please log in to add favorites", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            lifecycleScope.launch {
                val fbBook = com.example.book_readind.models.Book(
                    bookId = currentBook.id,
                    title = currentBook.title,
                    author = currentBook.author,
                    coverImage = currentBook.frontCoverUri ?: "",
                    rating = currentBook.rating
                )
                val result = FavoriteFirebaseRepository.toggleFavorite(uid, fbBook)
                result.fold(
                    onSuccess = { added ->
                        isFavorited = added
                        updateFavoriteUI()
                        val msg = if (added) "Added to Favorites ❤️" else "Removed from Favorites"
                        Toast.makeText(this@BookDetailActivity, msg, Toast.LENGTH_SHORT).show()
                    },
                    onFailure = { err ->
                        Toast.makeText(this@BookDetailActivity, err.localizedMessage, Toast.LENGTH_SHORT).show()
                    }
                )
            }
        }

        navHome.setOnClickListener {
            val targetClass = if (isAdminUser) AdminDashboardActivity::class.java else DashboardActivity::class.java
            val intent = Intent(this, targetClass)
            intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            startActivity(intent)
            @Suppress("DEPRECATION")
            overridePendingTransition(0, 0)
            finish()
        }

        navCategories.setOnClickListener {
            val targetClass = if (isAdminUser) AdminCategoriesActivity::class.java else CategoriesActivity::class.java
            val intent = Intent(this, targetClass)
            startActivity(intent)
            @Suppress("DEPRECATION")
            overridePendingTransition(0, 0)
            finish()
        }

        navFavorites.setOnClickListener {
            val targetClass = if (isAdminUser) AdminBooksActivity::class.java else FavoritesActivity::class.java
            val intent = Intent(this, targetClass)
            startActivity(intent)
            @Suppress("DEPRECATION")
            overridePendingTransition(0, 0)
            finish()
        }

        navProfile.setOnClickListener {
            val targetClass = if (isAdminUser) AdminProfileActivity::class.java else ProfileActivity::class.java
            val intent = Intent(this, targetClass)
            startActivity(intent)
            @Suppress("DEPRECATION")
            overridePendingTransition(0, 0)
            finish()
        }
    }
}
