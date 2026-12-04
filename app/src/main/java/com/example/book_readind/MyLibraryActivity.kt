package com.example.book_readind

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.example.book_readind.firebase.BookFirebaseRepository
import com.example.book_readind.firebase.FavoriteFirebaseRepository
import com.example.book_readind.firebase.FirebaseManager
import com.example.book_readind.firebase.ReadingFirebaseRepository
import com.example.book_readind.models.Favorite
import com.example.book_readind.models.ReadingHistory
import com.google.android.material.button.MaterialButton
import com.google.android.material.card.MaterialCardView
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class MyLibraryActivity : AppCompatActivity() {

    private lateinit var btnBack: ImageView
    private lateinit var btnSearch: ImageView
    private lateinit var tabReading: TextView
    private lateinit var tabCompleted: TextView
    private lateinit var tabWantToRead: TextView

    private lateinit var layoutLibraryList: LinearLayout
    private lateinit var layoutEmptyState: LinearLayout
    private lateinit var tvEmptyTitle: TextView
    private lateinit var tvEmptySubtitle: TextView
    private lateinit var btnExploreBooks: MaterialButton

    private lateinit var cardLibraryBook1: View
    private lateinit var cardLibraryBook2: View
    private lateinit var cardLibraryBook3: View

    // Bottom Navigation
    private lateinit var navHome: LinearLayout
    private lateinit var navCategories: LinearLayout
    private lateinit var navFavorites: LinearLayout
    private lateinit var navProfile: LinearLayout

    private var currentTabIndex = 0
    private var readingHistoryList: List<ReadingHistory> = emptyList()
    private var favoritesList: List<Favorite> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_my_library)

        findViewById<View>(R.id.myLibraryMain)?.let { mainView ->
            ViewCompat.setOnApplyWindowInsetsListener(mainView) { v, insets ->
                val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
                v.setPadding(systemBars.left, systemBars.top, systemBars.right, 0)
                insets
            }
        }

        initViews()
        setupListeners()

        val selectedTab = intent.getIntExtra("selected_tab", 0)
        selectTab(selectedTab.coerceIn(0, 2))

        loadRealData()
    }

    private fun initViews() {
        btnBack = findViewById(R.id.btnBack)
        btnSearch = findViewById(R.id.btnSearch)
        tabReading = findViewById(R.id.tabReading)
        tabCompleted = findViewById(R.id.tabCompleted)
        tabWantToRead = findViewById(R.id.tabWantToRead)

        layoutLibraryList = findViewById(R.id.layoutLibraryList)
        layoutEmptyState = findViewById(R.id.layoutEmptyState)
        tvEmptyTitle = findViewById(R.id.tvEmptyTitle)
        tvEmptySubtitle = findViewById(R.id.tvEmptySubtitle)
        btnExploreBooks = findViewById(R.id.btnExploreBooks)

        cardLibraryBook1 = findViewById(R.id.cardLibraryBook1)
        cardLibraryBook2 = findViewById(R.id.cardLibraryBook2)
        cardLibraryBook3 = findViewById(R.id.cardLibraryBook3)

        // Hide static placeholders by default
        cardLibraryBook1.visibility = View.GONE
        cardLibraryBook2.visibility = View.GONE
        cardLibraryBook3.visibility = View.GONE

        navHome = findViewById(R.id.navHome)
        navCategories = findViewById(R.id.navCategories)
        navFavorites = findViewById(R.id.navFavorites)
        navProfile = findViewById(R.id.navProfile)
    }

    private fun loadRealData() {
        val uid = FirebaseManager.currentUserId
        if (uid != null) {
            lifecycleScope.launch {
                ReadingFirebaseRepository.getUserReadingHistoryLive(uid).collectLatest { list ->
                    readingHistoryList = list
                    updateTabContent()
                }
            }
            lifecycleScope.launch {
                FavoriteFirebaseRepository.getUserFavoritesLive(uid).collectLatest { list ->
                    favoritesList = list
                    updateTabContent()
                }
            }
        }
        lifecycleScope.launch {
            BookFirebaseRepository.getAllBooksLive().collectLatest { serverBooks ->
                BookRepository.syncWithFirebaseBooks(serverBooks)
                updateTabContent()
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

        // Tab Switching
        tabReading.setOnClickListener { selectTab(0) }
        tabCompleted.setOnClickListener { selectTab(1) }
        tabWantToRead.setOnClickListener { selectTab(2) }

        btnExploreBooks.setOnClickListener {
            val intent = Intent(this, DashboardActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            startActivity(intent)
            finish()
        }

        // Bottom Navigation (Routes to Admin panel if user is Admin, else to User panel)
        val userPrefs = getSharedPreferences("UserData", Context.MODE_PRIVATE)
        val isAdmin = userPrefs.getBoolean("isAdmin", false)

        navHome.setOnClickListener {
            val targetClass = if (isAdmin) AdminDashboardActivity::class.java else DashboardActivity::class.java
            val intent = Intent(this, targetClass)
            intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            startActivity(intent)
            @Suppress("DEPRECATION")
            overridePendingTransition(0, 0)
            finish()
        }

        navCategories.setOnClickListener {
            val targetClass = if (isAdmin) AdminCategoriesActivity::class.java else CategoriesActivity::class.java
            val intent = Intent(this, targetClass)
            startActivity(intent)
            @Suppress("DEPRECATION")
            overridePendingTransition(0, 0)
            finish()
        }

        navFavorites.setOnClickListener {
            val targetClass = if (isAdmin) AdminBooksActivity::class.java else FavoritesActivity::class.java
            val intent = Intent(this, targetClass)
            startActivity(intent)
            @Suppress("DEPRECATION")
            overridePendingTransition(0, 0)
            finish()
        }

        navProfile.setOnClickListener {
            val targetClass = if (isAdmin) AdminProfileActivity::class.java else ProfileActivity::class.java
            val intent = Intent(this, targetClass)
            startActivity(intent)
            @Suppress("DEPRECATION")
            overridePendingTransition(0, 0)
            finish()
        }
    }

    private fun selectTab(index: Int) {
        currentTabIndex = index
        val tabs = listOf(tabReading, tabCompleted, tabWantToRead)
        tabs.forEachIndexed { i, tab ->
            if (i == index) {
                tab.setBackgroundResource(R.drawable.bg_page_pill)
                tab.setTextColor(Color.parseColor("#2563EB"))
                tab.setTypeface(null, Typeface.BOLD)
            } else {
                tab.background = null
                tab.setTextColor(Color.parseColor("#64748B"))
                tab.setTypeface(null, Typeface.NORMAL)
            }
        }
        updateTabContent()
    }

    private fun updateTabContent() {
        // Clear all dynamically added views from layoutLibraryList except placeholder cards and empty state
        val childCount = layoutLibraryList.childCount
        for (i in childCount - 1 downTo 0) {
            val child = layoutLibraryList.getChildAt(i)
            if (child != cardLibraryBook1 && child != cardLibraryBook2 && child != cardLibraryBook3 && child != layoutEmptyState) {
                layoutLibraryList.removeViewAt(i)
            }
        }
        cardLibraryBook1.visibility = View.GONE
        cardLibraryBook2.visibility = View.GONE
        cardLibraryBook3.visibility = View.GONE

        when (currentTabIndex) {
            0 -> renderReadingTab()
            1 -> renderCompletedTab()
            2 -> renderWantToReadTab()
        }
    }

    private fun renderReadingTab() {
        val readingItems = readingHistoryList.filter { it.readingProgress < 95 && it.currentPage < it.totalPages }
        if (readingItems.isEmpty()) {
            layoutEmptyState.visibility = View.VISIBLE
            tvEmptyTitle.text = "No Books Currently Reading"
            tvEmptySubtitle.text = "You haven't started reading any books yet. Explore our collection and start reading!"
            btnExploreBooks.visibility = View.VISIBLE
        } else {
            layoutEmptyState.visibility = View.GONE
            for (history in readingItems) {
                val book = BookRepository.getBookById(history.bookId)
                val cover = if (history.bookCoverImage.isNotEmpty()) history.bookCoverImage else book.frontCoverUri
                val title = history.bookTitle.ifEmpty { book.title }
                val author = history.bookAuthor.ifEmpty { book.author }
                val progressText = "Page ${history.currentPage} of ${history.totalPages} (${history.readingProgress}%)"

                addBookCardToLayout(
                    bookId = history.bookId,
                    title = title,
                    author = author,
                    coverUri = cover,
                    coverRes = book.coverResId,
                    progress = history.readingProgress,
                    progressText = progressText
                )
            }
        }
    }

    private fun renderCompletedTab() {
        val completedItems = readingHistoryList.filter { it.readingProgress >= 95 || it.currentPage >= it.totalPages }
        if (completedItems.isEmpty()) {
            layoutEmptyState.visibility = View.VISIBLE
            tvEmptyTitle.text = "No Completed Books Yet"
            tvEmptySubtitle.text = "Finish reading your first book to celebrate your reading milestone here!"
            btnExploreBooks.visibility = View.VISIBLE
        } else {
            layoutEmptyState.visibility = View.GONE
            for (history in completedItems) {
                val book = BookRepository.getBookById(history.bookId)
                val cover = if (history.bookCoverImage.isNotEmpty()) history.bookCoverImage else book.frontCoverUri
                val title = history.bookTitle.ifEmpty { book.title }
                val author = history.bookAuthor.ifEmpty { book.author }
                val progressText = "Completed 100% • Finished"

                addBookCardToLayout(
                    bookId = history.bookId,
                    title = title,
                    author = author,
                    coverUri = cover,
                    coverRes = book.coverResId,
                    progress = 100,
                    progressText = progressText
                )
            }
        }
    }

    private fun renderWantToReadTab() {
        val favBookIds = favoritesList.map { it.bookId }.toSet()
        val allBooks = BookRepository.activeBooks
        val wantToReadBooks = allBooks.filter { it.id in favBookIds }

        if (wantToReadBooks.isEmpty()) {
            layoutEmptyState.visibility = View.VISIBLE
            tvEmptyTitle.text = "Your Reading List is Empty"
            tvEmptySubtitle.text = "Tap the heart icon on any book to add it to your Want to Read wishlist!"
            btnExploreBooks.visibility = View.VISIBLE
        } else {
            layoutEmptyState.visibility = View.GONE
            for (book in wantToReadBooks) {
                val history = readingHistoryList.find { it.bookId == book.id }
                val progress = history?.readingProgress ?: 0
                val progressText = if (progress > 0) "Progress: $progress%" else "Saved to Wishlist • ${book.genres.firstOrNull() ?: "General"}"

                addBookCardToLayout(
                    bookId = book.id,
                    title = book.title,
                    author = book.author,
                    coverUri = book.frontCoverUri,
                    coverRes = book.coverResId,
                    progress = progress,
                    progressText = progressText
                )
            }
        }
    }

    private fun addBookCardToLayout(
        bookId: String,
        title: String,
        author: String,
        coverUri: String?,
        coverRes: Int,
        progress: Int,
        progressText: String
    ) {
        val density = resources.displayMetrics.density

        val cardView = MaterialCardView(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                bottomMargin = (12 * density).toInt()
            }
            radius = 16 * density
            cardElevation = 2 * density
            setCardBackgroundColor(Color.WHITE)
            strokeColor = Color.parseColor("#F1F5F9")
            strokeWidth = (1 * density).toInt()
            isClickable = true
            isFocusable = true
            val outValue = android.util.TypedValue()
            theme.resolveAttribute(android.R.attr.selectableItemBackground, outValue, true)
            foreground = androidx.core.content.ContextCompat.getDrawable(this@MyLibraryActivity, outValue.resourceId)
        }

        val rowLayout = LinearLayout(this).apply {
            layoutParams = ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            val pad = (12 * density).toInt()
            setPadding(pad, pad, pad, pad)
        }

        // Book Cover Card
        val coverCard = MaterialCardView(this).apply {
            layoutParams = LinearLayout.LayoutParams((68 * density).toInt(), (96 * density).toInt())
            radius = 10 * density
            cardElevation = 2 * density
            strokeWidth = 0
        }
        val imgCover = ImageView(this).apply {
            layoutParams = ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)
            scaleType = ImageView.ScaleType.CENTER_CROP
        }
        ImageUtils.loadBookCover(this, coverUri, imgCover, coverRes)
        coverCard.addView(imgCover)
        rowLayout.addView(coverCard)

        // Text & Progress Container
        val infoLayout = LinearLayout(this).apply {
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f).apply {
                marginStart = (14 * density).toInt()
            }
            orientation = LinearLayout.VERTICAL
        }

        val tvTitle = TextView(this).apply {
            this.text = title
            setTextColor(Color.parseColor("#0F172A"))
            textSize = 14.5f
            typeface = Typeface.DEFAULT_BOLD
            maxLines = 2
            ellipsize = android.text.TextUtils.TruncateAt.END
        }
        infoLayout.addView(tvTitle)

        val tvAuthor = TextView(this).apply {
            this.text = author
            setTextColor(Color.parseColor("#64748B"))
            textSize = 12f
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply {
                topMargin = (2 * density).toInt()
            }
        }
        infoLayout.addView(tvAuthor)

        val progressBar = ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal).apply {
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                (6 * density).toInt()
            ).apply {
                topMargin = (10 * density).toInt()
            }
            max = 100
            this.progress = progress
            progressDrawable = androidx.core.content.ContextCompat.getDrawable(this@MyLibraryActivity, R.drawable.bg_nav_active)
        }
        infoLayout.addView(progressBar)

        val tvProg = TextView(this).apply {
            this.text = progressText
            setTextColor(if (progress >= 95) Color.parseColor("#10B981") else Color.parseColor("#2563EB"))
            textSize = 11f
            typeface = Typeface.DEFAULT_BOLD
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply {
                topMargin = (4 * density).toInt()
            }
        }
        infoLayout.addView(tvProg)

        rowLayout.addView(infoLayout)
        cardView.addView(rowLayout)

        cardView.setOnClickListener {
            val intent = Intent(this, BookReadingActivity::class.java)
            intent.putExtra("book_id", bookId)
            intent.putExtra("book_title", title)
            startActivity(intent)
        }

        // Insert before layoutEmptyState
        val insertIndex = layoutLibraryList.indexOfChild(layoutEmptyState).coerceAtLeast(0)
        layoutLibraryList.addView(cardView, insertIndex)
    }
}
