package com.example.book_readind

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.SeekBar
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.widget.NestedScrollView
import com.google.android.material.card.MaterialCardView

class BookReadingActivity : AppCompatActivity() {

    private lateinit var btnReaderBack: ImageView
    private lateinit var tvReaderBookTitle: TextView
    private lateinit var btnReaderBookmark: ImageView
    private lateinit var btnTextSize: ImageView
    private lateinit var scrollReader: NestedScrollView

    // Story Paragraphs & Illustration
    private lateinit var tvChapterTitle: TextView
    private lateinit var tvStoryParagraph1: TextView
    private lateinit var tvStoryParagraph2: TextView
    private lateinit var cardIllustration: MaterialCardView
    private lateinit var imgChapterScene: ImageView
    private lateinit var tvIllustrationCaption: TextView
    private lateinit var tvStoryParagraph3: TextView
    private lateinit var tvStoryParagraph4: TextView

    // Reading Controls
    private lateinit var seekBarProgress: SeekBar
    private lateinit var btnPrevPage: TextView
    private lateinit var tvPageIndicator: TextView
    private lateinit var btnNextPage: TextView

    // Bottom Navigation
    private lateinit var navHome: LinearLayout
    private lateinit var navCategories: LinearLayout
    private lateinit var navFavorites: LinearLayout
    private lateinit var navProfile: LinearLayout

    private var currentBook: BookModel = BookRepository.books.first()
    private var pageIndex = 0
    private var isBookmarked = false
    private var fontSizeLevel = 0 // 0: Normal, 1: Medium, 2: Large

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_book_reading)

        // Handle edge-to-edge system insets
        findViewById<View>(R.id.bookReadingMain)?.let { mainView ->
            ViewCompat.setOnApplyWindowInsetsListener(mainView) { v, insets ->
                val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
                v.setPadding(systemBars.left, systemBars.top, systemBars.right, 0)
                insets
            }
        }

        initViews()
        loadBookData()
        setupListeners()
        displayCurrentPage(smoothScroll = false)
    }

    private fun initViews() {
        btnReaderBack = findViewById(R.id.btnReaderBack)
        tvReaderBookTitle = findViewById(R.id.tvReaderBookTitle)
        btnReaderBookmark = findViewById(R.id.btnReaderBookmark)
        btnTextSize = findViewById(R.id.btnTextSize)
        scrollReader = findViewById(R.id.scrollReader)

        tvChapterTitle = findViewById(R.id.tvChapterTitle)
        tvStoryParagraph1 = findViewById(R.id.tvStoryParagraph1)
        tvStoryParagraph2 = findViewById(R.id.tvStoryParagraph2)
        cardIllustration = findViewById(R.id.cardIllustration)
        imgChapterScene = findViewById(R.id.imgChapterScene)
        tvIllustrationCaption = findViewById(R.id.tvIllustrationCaption)
        tvStoryParagraph3 = findViewById(R.id.tvStoryParagraph3)
        tvStoryParagraph4 = findViewById(R.id.tvStoryParagraph4)

        seekBarProgress = findViewById(R.id.seekBarProgress)
        btnPrevPage = findViewById(R.id.btnPrevPage)
        tvPageIndicator = findViewById(R.id.tvPageIndicator)
        btnNextPage = findViewById(R.id.btnNextPage)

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
            BookRepository.books.first()
        }

        tvReaderBookTitle.text = currentBook.title
        seekBarProgress.max = currentBook.pages.size
    }

    private fun setupListeners() {
        btnReaderBack.setOnClickListener {
            finish()
        }

        // Bookmark Toggle
        btnReaderBookmark.setOnClickListener {
            isBookmarked = !isBookmarked
            if (isBookmarked) {
                btnReaderBookmark.setImageResource(R.drawable.ic_bookmark_filled)
                Toast.makeText(this, "Page bookmarked", Toast.LENGTH_SHORT).show()
            } else {
                btnReaderBookmark.setImageResource(R.drawable.ic_bookmark_outline)
                Toast.makeText(this, "Bookmark removed", Toast.LENGTH_SHORT).show()
            }
        }

        // Font Size Adjuster
        btnTextSize.setOnClickListener {
            fontSizeLevel = (fontSizeLevel + 1) % 3
            val (sizeSp, label) = when (fontSizeLevel) {
                1 -> Pair(16.5f, "Medium")
                2 -> Pair(18.5f, "Large")
                else -> Pair(14.5f, "Default")
            }
            tvStoryParagraph1.textSize = sizeSp
            tvStoryParagraph2.textSize = sizeSp
            tvStoryParagraph3.textSize = sizeSp
            tvStoryParagraph4.textSize = sizeSp
            Toast.makeText(this, "Text size: $label", Toast.LENGTH_SHORT).show()
        }

        // SeekBar Progress
        seekBarProgress.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                if (fromUser && progress in 1..currentBook.pages.size) {
                    pageIndex = progress - 1
                    displayCurrentPage(smoothScroll = true)
                }
            }

            override fun onStartTrackingTouch(seekBar: SeekBar?) {}
            override fun onStopTrackingTouch(seekBar: SeekBar?) {}
        })

        // Prev Page Button Click
        btnPrevPage.setOnClickListener {
            if (pageIndex > 0) {
                pageIndex--
                displayCurrentPage(smoothScroll = true)
                Toast.makeText(this, "Page ${pageIndex + 1}", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(this, "You are on the first page", Toast.LENGTH_SHORT).show()
            }
        }

        // Next Page Button Click
        btnNextPage.setOnClickListener {
            if (pageIndex < currentBook.pages.size - 1) {
                pageIndex++
                displayCurrentPage(smoothScroll = true)
                Toast.makeText(this, "Page ${pageIndex + 1}", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(this, "You reached the end of the chapter", Toast.LENGTH_SHORT).show()
            }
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

    private fun displayCurrentPage(smoothScroll: Boolean) {
        if (currentBook.pages.isEmpty()) return

        val page = currentBook.pages[pageIndex]
        val pageNum = pageIndex + 1
        val total = currentBook.pages.size

        tvPageIndicator.text = "Page $pageNum of $total"
        seekBarProgress.progress = pageNum

        // Update button visual alpha states
        btnPrevPage.alpha = if (pageIndex == 0) 0.4f else 1.0f
        btnNextPage.alpha = if (pageIndex == total - 1) 0.4f else 1.0f

        // Set chapter title & narrative
        tvChapterTitle.text = page.chapterTitle
        tvStoryParagraph1.text = page.paragraph1
        tvStoryParagraph2.text = page.paragraph2

        // Set Illustration
        if (page.illustrationRes != null) {
            cardIllustration.visibility = View.VISIBLE
            imgChapterScene.setImageResource(page.illustrationRes)
            tvIllustrationCaption.text = page.illustrationCaption ?: ""
        } else {
            cardIllustration.visibility = View.GONE
        }

        // Paragraph 3
        if (!page.paragraph3.isNullOrEmpty()) {
            tvStoryParagraph3.visibility = View.VISIBLE
            tvStoryParagraph3.text = page.paragraph3
        } else {
            tvStoryParagraph3.visibility = View.GONE
        }

        // Paragraph 4
        if (!page.paragraph4.isNullOrEmpty()) {
            tvStoryParagraph4.visibility = View.VISIBLE
            tvStoryParagraph4.text = page.paragraph4
        } else {
            tvStoryParagraph4.visibility = View.GONE
        }

        if (smoothScroll) {
            scrollReader.smoothScrollTo(0, 0)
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
