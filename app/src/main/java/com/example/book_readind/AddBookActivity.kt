package com.example.book_readind

import android.net.Uri
import android.os.Bundle
import android.provider.OpenableColumns
import android.view.View
import android.widget.ArrayAdapter
import android.widget.AutoCompleteTextView
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.button.MaterialButton
import com.google.android.material.imageview.ShapeableImageView
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout

class AddBookActivity : AppCompatActivity() {

    private lateinit var btnBack: ImageView
    private lateinit var tvTopTitle: TextView

    // 1. Book Name
    private lateinit var tilBookName: TextInputLayout
    private lateinit var etBookName: TextInputEditText

    // 2. Category Dropdown
    private lateinit var tilCategory: TextInputLayout
    private lateinit var actvCategory: AutoCompleteTextView

    // 3. Author Name
    private lateinit var tilAuthorName: TextInputLayout
    private lateinit var etAuthorName: TextInputEditText

    // 4. Language
    private lateinit var tilLanguage: TextInputLayout
    private lateinit var etLanguage: TextInputEditText

    // 5. Publisher
    private lateinit var tilPublisher: TextInputLayout
    private lateinit var etPublisher: TextInputEditText

    // 6. Description
    private lateinit var tilDescription: TextInputLayout
    private lateinit var etDescription: TextInputEditText

    // 7. Rating Stars
    private lateinit var star1: ImageView
    private lateinit var star2: ImageView
    private lateinit var star3: ImageView
    private lateinit var star4: ImageView
    private lateinit var star5: ImageView
    private lateinit var tvRatingScore: TextView
    private var currentRating: Double = 5.0

    // 8. Front Cover
    private lateinit var btnUploadFrontCover: MaterialButton
    private lateinit var imgFrontCoverPreview: ShapeableImageView
    private lateinit var tvFrontCoverStatus: TextView
    private var frontCoverUri: Uri? = null
    private var selectedCoverResId: Int = R.drawable.book_cover_ancient_code

    // 9. Back Cover
    private lateinit var btnUploadBackCover: MaterialButton
    private lateinit var imgBackCoverPreview: ShapeableImageView
    private lateinit var tvBackCoverStatus: TextView
    private var backCoverUri: Uri? = null

    // 10. Book PDF
    private lateinit var btnUploadPdf: MaterialButton
    private lateinit var tvPdfStatus: TextView
    private var pdfUri: Uri? = null
    private var pdfFileName: String? = null

    // 11. Status Dropdown
    private lateinit var tilStatus: TextInputLayout
    private lateinit var actvStatus: AutoCompleteTextView

    // 12. Bottom Buttons
    private lateinit var btnCancel: MaterialButton
    private lateinit var btnAddBook: MaterialButton

    // Edit Mode State
    private var editingBookId: String? = null
    private var originalBook: BookModel? = null

    // Activity Result Launchers
    private val pickFrontCoverLauncher = registerForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            frontCoverUri = it
            imgFrontCoverPreview.setImageURI(it)
            tvFrontCoverStatus.text = "✓ Front cover uploaded"
            tvFrontCoverStatus.setTextColor(getColor(R.color.primary_blue))
        }
    }

    private val pickBackCoverLauncher = registerForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            backCoverUri = it
            imgBackCoverPreview.setImageURI(it)
            tvBackCoverStatus.text = "✓ Back cover uploaded"
            tvBackCoverStatus.setTextColor(getColor(R.color.primary_blue))
        }
    }

    private val pickPdfLauncher = registerForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            pdfUri = it
            val name = getFileName(it) ?: "Book_Document.pdf"
            pdfFileName = name
            tvPdfStatus.text = "✓ $name"
            tvPdfStatus.setTextColor(getColor(R.color.primary_blue))
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_add_book)

        // Handle edge-to-edge system insets
        findViewById<View>(R.id.addBookMain)?.let { mainView ->
            ViewCompat.setOnApplyWindowInsetsListener(mainView) { v, insets ->
                val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
                v.setPadding(systemBars.left, systemBars.top, systemBars.right, 0)
                insets
            }
        }

        initViews()
        setupDropdowns()
        setupRatingStars()
        setupListeners()
        checkAndSetupEditMode()
    }

    private fun initViews() {
        btnBack = findViewById(R.id.btnBack)
        tvTopTitle = findViewById(R.id.tvTopTitle)

        tilBookName = findViewById(R.id.tilBookName)
        etBookName = findViewById(R.id.etBookName)

        tilCategory = findViewById(R.id.tilCategory)
        actvCategory = findViewById(R.id.actvCategory)

        tilAuthorName = findViewById(R.id.tilAuthorName)
        etAuthorName = findViewById(R.id.etAuthorName)

        tilLanguage = findViewById(R.id.tilLanguage)
        etLanguage = findViewById(R.id.etLanguage)

        tilPublisher = findViewById(R.id.tilPublisher)
        etPublisher = findViewById(R.id.etPublisher)

        tilDescription = findViewById(R.id.tilDescription)
        etDescription = findViewById(R.id.etDescription)

        star1 = findViewById(R.id.star1)
        star2 = findViewById(R.id.star2)
        star3 = findViewById(R.id.star3)
        star4 = findViewById(R.id.star4)
        star5 = findViewById(R.id.star5)
        tvRatingScore = findViewById(R.id.tvRatingScore)

        btnUploadFrontCover = findViewById(R.id.btnUploadFrontCover)
        imgFrontCoverPreview = findViewById(R.id.imgFrontCoverPreview)
        tvFrontCoverStatus = findViewById(R.id.tvFrontCoverStatus)

        btnUploadBackCover = findViewById(R.id.btnUploadBackCover)
        imgBackCoverPreview = findViewById(R.id.imgBackCoverPreview)
        tvBackCoverStatus = findViewById(R.id.tvBackCoverStatus)

        btnUploadPdf = findViewById(R.id.btnUploadPdf)
        tvPdfStatus = findViewById(R.id.tvPdfStatus)

        tilStatus = findViewById(R.id.tilStatus)
        actvStatus = findViewById(R.id.actvStatus)

        btnCancel = findViewById(R.id.btnCancel)
        btnAddBook = findViewById(R.id.btnAddBook)
    }

    private fun setupDropdowns() {
        // Only 6 primary category options as requested
        val categories = arrayOf(
            "Programming",
            "Novels",
            "Science",
            "History",
            "Business",
            "AI"
        )
        val catAdapter = ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, categories)
        actvCategory.setAdapter(catAdapter)

        // Status options
        val statuses = arrayOf("Active", "Inactive")
        val statusAdapter = ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, statuses)
        actvStatus.setAdapter(statusAdapter)
        actvStatus.setText("Active", false)
    }

    private fun setupRatingStars() {
        val stars = listOf(star1, star2, star3, star4, star5)
        stars.forEachIndexed { index, starView ->
            starView.setOnClickListener {
                setRating(index + 1)
            }
        }
        setRating(5)
    }

    private fun setRating(rating: Int) {
        currentRating = rating.toDouble()
        val stars = listOf(star1, star2, star3, star4, star5)
        for (i in stars.indices) {
            if (i < rating) {
                stars[i].setImageResource(R.drawable.ic_star_gold)
            } else {
                stars[i].setImageResource(R.drawable.ic_star_empty)
            }
        }
        tvRatingScore.text = "$rating.0 / 5.0 ⭐"
    }

    private fun checkAndSetupEditMode() {
        editingBookId = intent.getStringExtra("edit_book_id")
        if (editingBookId == null) return

        BookRepository.loadCustomBooks(this)
        val book = BookRepository.getBookById(editingBookId!!)
        originalBook = book

        tvTopTitle.text = "EDIT BOOK"
        btnAddBook.text = "Update Book"

        etBookName.setText(book.title)
        val cat = book.genres.firstOrNull { g ->
            g in listOf("Programming", "Novels", "Science", "History", "Business", "AI")
        } ?: book.genres.firstOrNull() ?: "Programming"
        actvCategory.setText(cat, false)

        etAuthorName.setText(book.author)
        etLanguage.setText(book.language)
        etPublisher.setText(book.publisher)
        etDescription.setText(book.description)

        val r = book.rating.toInt().coerceIn(1, 5)
        setRating(r)

        selectedCoverResId = book.coverResId

        if (!book.frontCoverUri.isNullOrEmpty()) {
            try {
                frontCoverUri = Uri.parse(book.frontCoverUri)
                imgFrontCoverPreview.setImageURI(frontCoverUri)
                tvFrontCoverStatus.text = "✓ Current front cover"
                tvFrontCoverStatus.setTextColor(getColor(R.color.primary_blue))
            } catch (e: Exception) {
                imgFrontCoverPreview.setImageResource(book.coverResId)
            }
        } else {
            imgFrontCoverPreview.setImageResource(book.coverResId)
        }

        if (!book.backCoverUri.isNullOrEmpty()) {
            try {
                backCoverUri = Uri.parse(book.backCoverUri)
                imgBackCoverPreview.setImageURI(backCoverUri)
                tvBackCoverStatus.text = "✓ Current back cover"
                tvBackCoverStatus.setTextColor(getColor(R.color.primary_blue))
            } catch (e: Exception) {
                // Ignore
            }
        }

        if (!book.pdfUri.isNullOrEmpty()) {
            try {
                pdfUri = Uri.parse(book.pdfUri)
                pdfFileName = book.pdfName ?: "Book_Document.pdf"
                tvPdfStatus.text = "✓ $pdfFileName"
                tvPdfStatus.setTextColor(getColor(R.color.primary_blue))
            } catch (e: Exception) {
                // Ignore
            }
        }

        actvStatus.setText(book.status.ifEmpty { "Active" }, false)
    }

    private fun setupListeners() {
        btnBack.setOnClickListener {
            finish()
        }

        btnCancel.setOnClickListener {
            finish()
        }

        btnUploadFrontCover.setOnClickListener {
            pickFrontCoverLauncher.launch("image/*")
        }

        btnUploadBackCover.setOnClickListener {
            pickBackCoverLauncher.launch("image/*")
        }

        btnUploadPdf.setOnClickListener {
            pickPdfLauncher.launch("application/pdf")
        }

        btnAddBook.setOnClickListener {
            saveAndAddBook()
        }
    }

    private fun saveAndAddBook() {
        val bookName = etBookName.text?.toString()?.trim().orEmpty()
        val category = actvCategory.text?.toString()?.trim().orEmpty()
        val authorName = etAuthorName.text?.toString()?.trim().orEmpty()
        val language = etLanguage.text?.toString()?.trim().orEmpty().ifEmpty { "English" }
        val publisher = etPublisher.text?.toString()?.trim().orEmpty()
        val description = etDescription.text?.toString()?.trim().orEmpty()
        val status = actvStatus.text?.toString()?.trim().orEmpty().ifEmpty { "Active" }

        var isValid = true

        if (bookName.isEmpty()) {
            tilBookName.error = "Book name is required"
            isValid = false
        } else {
            tilBookName.error = null
        }

        if (category.isEmpty()) {
            tilCategory.error = "Please select a category"
            isValid = false
        } else {
            tilCategory.error = null
        }

        if (authorName.isEmpty()) {
            tilAuthorName.error = "Author name is required"
            isValid = false
        } else {
            tilAuthorName.error = null
        }

        if (description.isEmpty()) {
            tilDescription.error = "Book description is required"
            isValid = false
        } else {
            tilDescription.error = null
        }

        if (!isValid) {
            Toast.makeText(this, "Please fill in all required fields marked with *", Toast.LENGTH_SHORT).show()
            return
        }

        // Map category to a suitable default cover if not picked
        selectedCoverResId = when {
            category.contains("novel", ignoreCase = true) || category.contains("fiction", ignoreCase = true) -> R.drawable.book_cover_detail
            category.contains("program", ignoreCase = true) || category.contains("code", ignoreCase = true) -> R.drawable.book_cover_ancient_code
            category.contains("science", ignoreCase = true) -> R.drawable.book_cover_project_hail_mary
            category.contains("business", ignoreCase = true) -> R.drawable.book_cover_momentum
            category.contains("ai", ignoreCase = true) -> R.drawable.book_cover_silent_algorithm
            else -> R.drawable.book_cover_silent_echo
        }

        if (editingBookId != null && originalBook != null) {
            // Update existing book
            val updatedBook = originalBook!!.copy(
                title = bookName,
                author = authorName,
                rating = currentRating,
                language = language,
                publisher = publisher,
                description = description,
                genres = listOf(category, status),
                coverResId = selectedCoverResId,
                frontCoverUri = frontCoverUri?.toString() ?: originalBook!!.frontCoverUri,
                backCoverUri = backCoverUri?.toString() ?: originalBook!!.backCoverUri,
                pdfUri = pdfUri?.toString() ?: originalBook!!.pdfUri,
                pdfName = pdfFileName ?: originalBook!!.pdfName,
                status = status
            )
            BookRepository.updateBook(this, updatedBook)
            Toast.makeText(this, "Book '$bookName' updated successfully!", Toast.LENGTH_LONG).show()
            finish()
            return
        }

        val newBookId = "book_" + System.currentTimeMillis()

        val newBook = BookModel(
            id = newBookId,
            title = bookName,
            author = authorName,
            rating = currentRating,
            reviewCount = "1 review",
            pagesCount = 350,
            language = language,
            fileSize = if (pdfFileName != null) "PDF Document" else "12.5 MB",
            coverResId = selectedCoverResId,
            description = description,
            genres = listOf(category, "New Arrival", status),
            pages = listOf(
                ReadingPage(
                    pageNumber = 1,
                    chapterTitle = "Chapter 1: The Beginning",
                    paragraph1 = description,
                    paragraph2 = "Thank you for reading $bookName by $authorName.",
                    illustrationRes = selectedCoverResId,
                    illustrationCaption = "Frontispiece: $bookName",
                    paragraph3 = "Published by ${if (publisher.isNotEmpty()) publisher else "Independent Publishing"}.",
                    paragraph4 = "Language: $language | Status: $status"
                )
            ),
            publisher = publisher,
            frontCoverUri = frontCoverUri?.toString(),
            backCoverUri = backCoverUri?.toString(),
            pdfUri = pdfUri?.toString(),
            pdfName = pdfFileName,
            status = status
        )

        // Save into BookRepository
        BookRepository.addBook(this, newBook)

        Toast.makeText(this, "Book '$bookName' added successfully!", Toast.LENGTH_LONG).show()
        finish()
    }

    private fun getFileName(uri: Uri): String? {
        var name: String? = null
        if (uri.scheme == "content") {
            try {
                contentResolver.query(uri, null, null, null, null)?.use { cursor ->
                    if (cursor.moveToFirst()) {
                        val index = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                        if (index != -1) {
                            name = cursor.getString(index)
                        }
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
        if (name == null) {
            name = uri.path?.substringAfterLast('/')
        }
        return name
    }
}
