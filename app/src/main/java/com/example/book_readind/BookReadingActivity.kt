package com.example.book_readind

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.pdf.PdfRenderer
import android.net.Uri
import android.os.Bundle
import android.os.ParcelFileDescriptor
import android.view.View
import android.view.ViewGroup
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
import androidx.lifecycle.lifecycleScope
import com.example.book_readind.firebase.AchievementFirebaseRepository
import com.example.book_readind.firebase.BookFirebaseRepository
import com.example.book_readind.firebase.FirebaseManager
import com.example.book_readind.firebase.ReadingFirebaseRepository
import com.google.android.material.card.MaterialCardView
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.net.URL

class BookReadingActivity : AppCompatActivity() {

    private lateinit var btnReaderBack: ImageView
    private lateinit var tvReaderBookTitle: TextView
    private lateinit var btnReaderBookmark: ImageView
    private lateinit var btnTextSize: ImageView
    private lateinit var layoutReaderLoading: LinearLayout
    private lateinit var tvReaderLoadingText: TextView
    private lateinit var scrollReader: NestedScrollView
    private lateinit var layoutReaderContent: LinearLayout
    private lateinit var cardReadingControls: MaterialCardView

    // Story Paragraphs & Illustration
    private lateinit var tvChapterTitle: TextView
    private lateinit var tvStoryParagraph1: TextView
    private lateinit var tvStoryParagraph2: TextView
    private lateinit var cardIllustration: MaterialCardView
    private lateinit var layoutIllustrationInner: LinearLayout
    private lateinit var imgChapterScene: ZoomableImageView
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

    private lateinit var currentBook: BookModel
    private var pageIndex = 0
    private var totalPagesCount = 1
    private var isBookmarked = false
    private var fontSizeLevel = 0

    // PDF Renderer state
    private var pdfRenderer: PdfRenderer? = null
    private var currentPdfPage: PdfRenderer.Page? = null
    private var parcelFileDescriptor: ParcelFileDescriptor? = null
    private var isPdfMode = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_book_reading)

        findViewById<View>(R.id.bookReadingMain)?.let { mainView ->
            ViewCompat.setOnApplyWindowInsetsListener(mainView) { v, insets ->
                val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
                v.setPadding(systemBars.left, systemBars.top, systemBars.right, 0)
                insets
            }
        }

        initViews()
        setupZoomableImage()
        loadBookData()
        setupListeners()
    }

    private fun initViews() {
        btnReaderBack = findViewById(R.id.btnReaderBack)
        tvReaderBookTitle = findViewById(R.id.tvReaderBookTitle)
        btnReaderBookmark = findViewById(R.id.btnReaderBookmark)
        btnTextSize = findViewById(R.id.btnTextSize)
        layoutReaderLoading = findViewById(R.id.layoutReaderLoading)
        tvReaderLoadingText = findViewById(R.id.tvReaderLoadingText)
        scrollReader = findViewById(R.id.scrollReader)
        layoutReaderContent = findViewById(R.id.layoutReaderContent)
        cardReadingControls = findViewById(R.id.cardReadingControls)

        tvChapterTitle = findViewById(R.id.tvChapterTitle)
        tvStoryParagraph1 = findViewById(R.id.tvStoryParagraph1)
        tvStoryParagraph2 = findViewById(R.id.tvStoryParagraph2)
        cardIllustration = findViewById(R.id.cardIllustration)
        layoutIllustrationInner = findViewById(R.id.layoutIllustrationInner)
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

    private fun resetZoom() {
        imgChapterScene.resetZoom()
    }

    private fun setupZoomableImage() {
        imgChapterScene.onScrollParentDisallowChanged = { disallow ->
            scrollReader.requestDisallowInterceptTouchEvent(disallow)
        }
    }

    private fun showReaderContent() {
        layoutReaderLoading.visibility = View.GONE
        scrollReader.visibility = View.VISIBLE
        cardReadingControls.visibility = View.VISIBLE
    }

    private fun loadBookData() {
        val idExtra = intent.getStringExtra("book_id").orEmpty()
        val titleExtra = intent.getStringExtra("book_title").orEmpty()
        val pdfUriExtra = intent.getStringExtra("book_pdf_uri").orEmpty()

        currentBook = if (idExtra.isNotEmpty()) {
            BookRepository.getBookById(idExtra)
        } else if (titleExtra.isNotEmpty()) {
            BookRepository.getBookByTitle(titleExtra)
        } else {
            BookRepository.getBookById("")
        }

        if (pdfUriExtra.isNotEmpty() && currentBook.pdfUri.isNullOrEmpty()) {
            currentBook = currentBook.copy(pdfUri = pdfUriExtra)
        }

        tvReaderBookTitle.text = if (titleExtra.isNotEmpty() && currentBook.id != idExtra && idExtra.isNotEmpty()) {
            titleExtra
        } else {
            currentBook.title
        }

        val initialPdfUri = currentBook.pdfUri?.takeIf { it.isNotBlank() } ?: pdfUriExtra.takeIf { it.isNotBlank() }
        if (initialPdfUri != null) {
            tvReaderLoadingText.text = "Opening PDF..."
            initializePdfReader(initialPdfUri)
        } else if (idExtra.isNotEmpty()) {
            // Fetch latest book record from Firestore in case BookRepository was not yet synced (e.g. opened from Favorites/Library)
            tvReaderLoadingText.text = "Loading book..."
            lifecycleScope.launch {
                val fbBook = BookFirebaseRepository.getBookById(idExtra)
                if (fbBook != null) {
                    currentBook = currentBook.copy(
                        id = fbBook.bookId,
                        title = fbBook.title.ifEmpty { currentBook.title },
                        author = fbBook.author.ifEmpty { currentBook.author },
                        description = fbBook.description.ifEmpty { currentBook.description },
                        frontCoverUri = fbBook.coverImage.ifEmpty { currentBook.frontCoverUri },
                        pdfUri = fbBook.pdfUrl.ifEmpty { null },
                        pagesCount = if (fbBook.totalPages > 0) fbBook.totalPages else currentBook.pagesCount
                    )
                    tvReaderBookTitle.text = currentBook.title
                }
                val resolvedPdf = currentBook.pdfUri?.takeIf { it.isNotBlank() }
                if (resolvedPdf != null) {
                    tvReaderLoadingText.text = "Opening PDF..."
                    initializePdfReader(resolvedPdf)
                } else {
                    totalPagesCount = currentBook.pages.size.coerceAtLeast(1)
                    seekBarProgress.max = totalPagesCount
                    restoreReadingPositionAndDisplay()
                }
            }
        } else {
            totalPagesCount = currentBook.pages.size.coerceAtLeast(1)
            seekBarProgress.max = totalPagesCount
            restoreReadingPositionAndDisplay()
        }
    }

    private fun initializePdfReader(pdfSource: String) {
        lifecycleScope.launch {
            try {
                val file = withContext(Dispatchers.IO) {
                    if (pdfSource.startsWith("http://") || pdfSource.startsWith("https://")) {
                        // Download and cache PDF from Firebase Storage
                        val tempFile = File(cacheDir, "book_${currentBook.id}_${pdfSource.hashCode()}.pdf")
                        if (!tempFile.exists() || tempFile.length() == 0L) {
                            val url = URL(pdfSource)
                            url.openStream().use { input ->
                                FileOutputStream(tempFile).use { output ->
                                    input.copyTo(output)
                                }
                            }
                        }
                        tempFile
                    } else if (pdfSource.startsWith("content://") || pdfSource.startsWith("file://")) {
                        val uri = Uri.parse(pdfSource)
                        val tempFile = File(cacheDir, "book_${currentBook.id}_${pdfSource.hashCode()}.pdf")
                        contentResolver.openInputStream(uri)?.use { input ->
                            FileOutputStream(tempFile).use { output ->
                                input.copyTo(output)
                            }
                        }
                        tempFile
                    } else {
                        File(pdfSource)
                    }
                }

                if (file.exists() && file.length() > 0) {
                    parcelFileDescriptor = ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY)
                    pdfRenderer = PdfRenderer(parcelFileDescriptor!!)
                    isPdfMode = true
                    btnTextSize.visibility = View.GONE
                    imgChapterScene.alignTopWhenFit = true
                    val padH = (4 * resources.displayMetrics.density).toInt()
                    layoutReaderContent.setPadding(padH, padH, padH, padH)
                    cardIllustration.layoutParams = (cardIllustration.layoutParams as LinearLayout.LayoutParams).apply {
                        width = ViewGroup.LayoutParams.MATCH_PARENT
                        height = ViewGroup.LayoutParams.MATCH_PARENT
                        topMargin = 0
                    }
                    layoutIllustrationInner.layoutParams = layoutIllustrationInner.layoutParams.apply {
                        width = ViewGroup.LayoutParams.MATCH_PARENT
                        height = ViewGroup.LayoutParams.MATCH_PARENT
                    }
                    imgChapterScene.adjustViewBounds = false
                    imgChapterScene.minimumHeight = 0
                    imgChapterScene.layoutParams = imgChapterScene.layoutParams.apply {
                        width = ViewGroup.LayoutParams.MATCH_PARENT
                        height = ViewGroup.LayoutParams.MATCH_PARENT
                    }
                    totalPagesCount = pdfRenderer?.pageCount ?: 1
                    seekBarProgress.max = totalPagesCount
                    restoreReadingPositionAndDisplay()
                } else {
                    Toast.makeText(this@BookReadingActivity, "Could not open PDF file", Toast.LENGTH_SHORT).show()
                    totalPagesCount = currentBook.pages.size.coerceAtLeast(1)
                    seekBarProgress.max = totalPagesCount
                    restoreReadingPositionAndDisplay()
                }
            } catch (e: Exception) {
                // Fallback to text reading mode
                Toast.makeText(this@BookReadingActivity, "Could not load PDF: ${e.localizedMessage ?: "error"}", Toast.LENGTH_SHORT).show()
                totalPagesCount = currentBook.pages.size.coerceAtLeast(1)
                seekBarProgress.max = totalPagesCount
                restoreReadingPositionAndDisplay()
            }
        }
    }

    private fun restoreReadingPositionAndDisplay() {
        val uid = FirebaseManager.currentUserId
        val sp = getSharedPreferences("ReadingPositions", Context.MODE_PRIVATE)
        val localKey = "${uid ?: "guest"}_${currentBook.id}_page"
        val localSavedPage = sp.getInt(localKey, 0)
        if (localSavedPage in 1..totalPagesCount) {
            pageIndex = localSavedPage - 1
        } else {
            pageIndex = 0
        }

        // Display PDF / content immediately without waiting for network
        showReaderContent()
        displayCurrentPage(smoothScroll = false)

        if (uid != null && localSavedPage !in 1..totalPagesCount) {
            lifecycleScope.launch {
                val lastPos = ReadingFirebaseRepository.getLastReadingPosition(uid, currentBook.id)
                if (lastPos != null && lastPos.currentPage in 1..totalPagesCount && lastPos.currentPage - 1 != pageIndex) {
                    pageIndex = lastPos.currentPage - 1
                    displayCurrentPage(smoothScroll = false)
                }
            }
        }
    }

    private fun displayCurrentPage(smoothScroll: Boolean) {
        resetZoom()
        val pageNum = pageIndex + 1
        tvPageIndicator.text = "Page $pageNum of $totalPagesCount"
        seekBarProgress.progress = pageNum

        btnPrevPage.alpha = if (pageIndex == 0) 0.4f else 1.0f
        btnNextPage.alpha = if (pageIndex == totalPagesCount - 1) 0.4f else 1.0f

        if (isPdfMode && pdfRenderer != null) {
            renderPdfPage(pageIndex)
        } else {
            renderTextPage(pageIndex)
        }

        if (smoothScroll) {
            scrollReader.smoothScrollTo(0, 0)
        }

        // Save locally for instant restore next time
        val uid = FirebaseManager.currentUserId
        val sp = getSharedPreferences("ReadingPositions", Context.MODE_PRIVATE)
        sp.edit().putInt("${uid ?: "guest"}_${currentBook.id}_page", pageNum).apply()

        // Persist reading position to Firebase
        if (uid != null) {
            lifecycleScope.launch {
                ReadingFirebaseRepository.saveReadingProgress(
                    userId = uid,
                    bookId = currentBook.id,
                    bookTitle = currentBook.title,
                    bookAuthor = currentBook.author,
                    bookCover = currentBook.frontCoverUri ?: "",
                    currentPage = pageNum,
                    totalPages = totalPagesCount
                )
            }
        }
    }

    private fun renderPdfPage(index: Int) {
        try {
            currentPdfPage?.close()
            val renderer = pdfRenderer ?: return
            val page = renderer.openPage(index)
            currentPdfPage = page

            val displayMetrics = resources.displayMetrics
            val targetWidth = (displayMetrics.widthPixels * 2.0f).toInt().coerceIn(page.width, 2200)
            val scale = targetWidth.toFloat() / page.width.toFloat()
            val targetHeight = (page.height * scale).toInt().coerceAtLeast(1)

            val bitmap = Bitmap.createBitmap(targetWidth, targetHeight, Bitmap.Config.ARGB_8888)
            bitmap.eraseColor(android.graphics.Color.WHITE)
            page.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)

            cardIllustration.visibility = View.VISIBLE
            imgChapterScene.setImageBitmap(bitmap)
            tvChapterTitle.visibility = View.GONE
            tvStoryParagraph1.visibility = View.GONE
            tvStoryParagraph2.visibility = View.GONE
            tvStoryParagraph3.visibility = View.GONE
            tvStoryParagraph4.visibility = View.GONE
            tvIllustrationCaption.visibility = View.GONE
        } catch (_: Throwable) {
            renderTextPage(index)
        }
    }

    private fun renderTextPage(index: Int) {
        tvChapterTitle.visibility = View.VISIBLE
        if (currentBook.pages.isEmpty()) {
            tvChapterTitle.text = currentBook.title
            tvStoryParagraph1.visibility = View.VISIBLE
            tvStoryParagraph1.text = currentBook.description.ifEmpty { "Welcome to ${currentBook.title} by ${currentBook.author}." }
            tvStoryParagraph2.visibility = View.VISIBLE
            tvStoryParagraph2.text = "Author: ${currentBook.author} | Language: ${currentBook.language} | Total Pages: ${currentBook.pagesCount}"
            cardIllustration.visibility = View.GONE
            tvStoryParagraph3.visibility = View.GONE
            tvStoryParagraph4.visibility = View.GONE
            return
        }
        val clampedIndex = index.coerceIn(0, currentBook.pages.size - 1)
        val page = currentBook.pages[clampedIndex]

        tvChapterTitle.text = page.chapterTitle
        tvStoryParagraph1.visibility = View.VISIBLE
        tvStoryParagraph1.text = page.paragraph1
        tvStoryParagraph2.visibility = View.VISIBLE
        tvStoryParagraph2.text = page.paragraph2

        if (page.illustrationRes != null) {
            cardIllustration.visibility = View.VISIBLE
            imgChapterScene.setImageResource(page.illustrationRes)
            if (!page.illustrationCaption.isNullOrEmpty()) {
                tvIllustrationCaption.visibility = View.VISIBLE
                tvIllustrationCaption.text = page.illustrationCaption
            } else {
                tvIllustrationCaption.visibility = View.GONE
            }
        } else {
            cardIllustration.visibility = View.GONE
        }

        if (!page.paragraph3.isNullOrEmpty()) {
            tvStoryParagraph3.visibility = View.VISIBLE
            tvStoryParagraph3.text = page.paragraph3
        } else {
            tvStoryParagraph3.visibility = View.GONE
        }

        if (!page.paragraph4.isNullOrEmpty()) {
            tvStoryParagraph4.visibility = View.VISIBLE
            tvStoryParagraph4.text = page.paragraph4
        } else {
            tvStoryParagraph4.visibility = View.GONE
        }
    }

    private fun setupListeners() {
        btnReaderBack.setOnClickListener {
            if (isTaskRoot) {
                val intent = Intent(this, DashboardActivity::class.java)
                startActivity(intent)
                finish()
            } else {
                finish()
            }
        }

        btnReaderBookmark.setOnClickListener {
            isBookmarked = !isBookmarked
            if (isBookmarked) {
                btnReaderBookmark.setImageResource(R.drawable.ic_bookmark_filled)
                Toast.makeText(this, "Page ${pageIndex + 1} bookmarked", Toast.LENGTH_SHORT).show()
            } else {
                btnReaderBookmark.setImageResource(R.drawable.ic_bookmark_outline)
                Toast.makeText(this, "Bookmark removed", Toast.LENGTH_SHORT).show()
            }
        }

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

        seekBarProgress.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                if (fromUser && progress in 1..totalPagesCount) {
                    pageIndex = progress - 1
                    displayCurrentPage(smoothScroll = true)
                }
            }
            override fun onStartTrackingTouch(seekBar: SeekBar?) {}
            override fun onStopTrackingTouch(seekBar: SeekBar?) {}
        })

        btnPrevPage.setOnClickListener {
            if (pageIndex > 0) {
                pageIndex--
                displayCurrentPage(smoothScroll = true)
            } else {
                Toast.makeText(this, "You are on the first page", Toast.LENGTH_SHORT).show()
            }
        }

        btnNextPage.setOnClickListener {
            if (pageIndex < totalPagesCount - 1) {
                pageIndex++
                displayCurrentPage(smoothScroll = true)
            } else {
                Toast.makeText(this, "You have reached the end of the book!", Toast.LENGTH_SHORT).show()
                val uid = FirebaseManager.currentUserId
                if (uid != null) {
                    lifecycleScope.launch {
                        AchievementFirebaseRepository.recordBookCompleted(uid)
                    }
                }
            }
        }

        val userPrefs = getSharedPreferences("UserData", Context.MODE_PRIVATE)
        val isAdmin = userPrefs.getBoolean("isAdmin", false) || intent.getBooleanExtra("is_admin", false)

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

    override fun onDestroy() {
        super.onDestroy()
        try {
            currentPdfPage?.close()
            pdfRenderer?.close()
            parcelFileDescriptor?.close()
        } catch (_: Exception) {}
    }
}
