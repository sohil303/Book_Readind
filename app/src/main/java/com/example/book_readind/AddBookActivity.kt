package com.example.book_readind

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.OpenableColumns
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Filter
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.example.book_readind.firebase.BookFirebaseRepository
import com.example.book_readind.firebase.CategoryFirebaseRepository
import com.example.book_readind.firebase.FirebaseManager
import com.example.book_readind.models.Book
import com.google.android.material.button.MaterialButton
import com.google.android.material.imageview.ShapeableImageView
import com.google.android.material.textfield.MaterialAutoCompleteTextView
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import java.io.File
import java.io.FileOutputStream
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import java.util.UUID

class AddBookActivity : AppCompatActivity() {

    private lateinit var btnBack: ImageView
    private lateinit var tvTopTitle: TextView

    // 1. Book Name
    private lateinit var tilBookName: TextInputLayout
    private lateinit var etBookName: TextInputEditText

    // 2. Category Dropdown
    private lateinit var tilCategory: TextInputLayout
    private lateinit var actvCategory: MaterialAutoCompleteTextView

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

    private var currentRating: Double = 0.0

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
    private lateinit var actvStatus: MaterialAutoCompleteTextView

    // 12. Bottom Buttons
    private lateinit var btnCancel: MaterialButton
    private lateinit var btnAddBook: MaterialButton

    // Edit Mode State
    private var editingBookId: String? = null
    private var originalBook: BookModel? = null

    private val pickFrontCoverLauncher = registerForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            frontCoverUri = it
            imgFrontCoverPreview.setImageURI(it)
            tvFrontCoverStatus.text = "✓ Front cover selected"
            tvFrontCoverStatus.setTextColor(getColor(R.color.primary_blue))
        }
    }

    private val pickBackCoverLauncher = registerForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            backCoverUri = it
            imgBackCoverPreview.setImageURI(it)
            tvBackCoverStatus.text = "✓ Back cover selected"
            tvBackCoverStatus.setTextColor(getColor(R.color.primary_blue))
        }
    }

    private val pickPdfLauncher = registerForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            pdfUri = it
            pdfFileName = getFileName(it)
            tvPdfStatus.text = "✓ PDF selected: ${pdfFileName ?: "Document"}"
            tvPdfStatus.setTextColor(getColor(R.color.primary_blue))
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_add_book)

        findViewById<View>(R.id.addBookMain)?.let { mainView ->
            ViewCompat.setOnApplyWindowInsetsListener(mainView) { v, insets ->
                val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
                v.setPadding(systemBars.left, systemBars.top, systemBars.right, 0)
                insets
            }
        }

        initViews()
        setupDropdowns()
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

    private fun createNoFilterAdapter(items: List<String>): ArrayAdapter<String> {
        return object : ArrayAdapter<String>(this, android.R.layout.simple_dropdown_item_1line, items) {
            private val noOpFilter = object : Filter() {
                override fun performFiltering(constraint: CharSequence?): FilterResults {
                    return FilterResults().apply {
                        values = items
                        count = items.size
                    }
                }

                override fun publishResults(constraint: CharSequence?, results: FilterResults?) {
                    notifyDataSetChanged()
                }
            }

            override fun getFilter(): Filter = noOpFilter
        }
    }

    private fun setupDropdowns() {
        val standardCats = listOf("Programming", "Novels", "Science", "History", "Business", "AI")
        var currentCategories = standardCats
        actvCategory.setAdapter(createNoFilterAdapter(currentCategories))
        actvCategory.setOnItemClickListener { _, _, _, _ ->
            tilCategory.error = null
            tilCategory.isErrorEnabled = false
        }

        lifecycleScope.launch {
            CategoryFirebaseRepository.getCategoriesLive().collectLatest { cats ->
                val activeNames = cats
                    .filter { it.status.isEmpty() || it.status.equals("Active", ignoreCase = true) }
                    .map { it.categoryName.trim() }
                    .filter { it.isNotEmpty() }
                val merged = (standardCats + activeNames).distinct()
                if (merged != currentCategories) {
                    currentCategories = merged
                    if (!actvCategory.isPopupShowing) {
                        actvCategory.setAdapter(createNoFilterAdapter(currentCategories))
                    }
                }
            }
        }

        val statuses = listOf("Active", "Inactive")
        actvStatus.setAdapter(createNoFilterAdapter(statuses))
        actvStatus.setText("Active", false)
    }

    private fun checkAndSetupEditMode() {
        editingBookId = intent.getStringExtra("edit_book_id")
        if (editingBookId == null) return

        originalBook = BookRepository.getBookById(editingBookId!!)

        tvTopTitle.text = "EDIT BOOK"
        btnAddBook.text = "Update Book"

        originalBook?.let { book ->
            etBookName.setText(book.title)
            val cat = book.genres.firstOrNull() ?: "Programming"
            actvCategory.setText(cat, false)

            etAuthorName.setText(book.author)
            etLanguage.setText(book.language)
            etPublisher.setText(book.publisher)
            etDescription.setText(book.description)

            currentRating = book.rating
            selectedCoverResId = book.coverResId

            if (!book.frontCoverUri.isNullOrEmpty()) {
                ImageUtils.loadBookCover(this, book.frontCoverUri, imgFrontCoverPreview, book.coverResId)
                tvFrontCoverStatus.text = "✓ Front cover loaded"
                tvFrontCoverStatus.setTextColor(getColor(R.color.primary_blue))
            }

            if (!book.pdfUri.isNullOrEmpty()) {
                tvPdfStatus.text = "✓ PDF attached: ${book.pdfName ?: "Document.pdf"}"
                tvPdfStatus.setTextColor(getColor(R.color.primary_blue))
            }

            actvStatus.setText(book.status, false)
        }
    }

    private fun setupListeners() {
        btnBack.setOnClickListener {
            handleBackNavigation()
        }

        btnCancel.setOnClickListener {
            handleBackNavigation()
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

    private fun handleBackNavigation() {
        if (isTaskRoot) {
            val intent = Intent(this, AdminBooksActivity::class.java)
            startActivity(intent)
            finish()
        } else {
            finish()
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
        } else tilBookName.error = null

        if (category.isEmpty()) {
            tilCategory.error = "Please select a category"
            isValid = false
        } else tilCategory.error = null

        if (authorName.isEmpty()) {
            tilAuthorName.error = "Author name is required"
            isValid = false
        } else tilAuthorName.error = null

        if (description.isEmpty()) {
            tilDescription.error = "Book description is required"
            isValid = false
        } else tilDescription.error = null

        if (!isValid) {
            Toast.makeText(this, "Please fill in all required fields", Toast.LENGTH_SHORT).show()
            return
        }

        btnAddBook.isEnabled = false
        btnAddBook.text = "Saving to Firebase..."

        lifecycleScope.launch {
            if (editingBookId != null && originalBook != null) {
                var coverPath = originalBook?.frontCoverUri ?: ""
                if (frontCoverUri != null) {
                    val file = File(File(filesDir, "book_covers"), "${editingBookId}_front.jpg")
                    coverPath = copyUriToInternalFile(frontCoverUri!!, file)
                }

                var backCoverPath = originalBook?.backCoverUri ?: ""
                if (backCoverUri != null) {
                    val file = File(File(filesDir, "book_covers"), "${editingBookId}_back.jpg")
                    backCoverPath = copyUriToInternalFile(backCoverUri!!, file)
                }

                var pdfPath = originalBook?.pdfUri ?: ""
                if (pdfUri != null) {
                    val file = File(File(filesDir, "book_pdfs"), "${editingBookId}.pdf")
                    pdfPath = copyUriToInternalFile(pdfUri!!, file)
                }

                val fbBook = Book(
                    bookId = editingBookId!!,
                    title = bookName,
                    author = authorName,
                    description = description,
                    categoryId = "cat_${category.lowercase().take(8)}",
                    categoryName = category,
                    coverImage = coverPath,
                    backCoverImage = backCoverPath,
                    pdfUrl = pdfPath,
                    language = language,
                    publisher = publisher,
                    totalPages = originalBook?.pagesCount ?: 300,
                    rating = currentRating,
                    status = status
                )

                val result = BookFirebaseRepository.updateBook(
                    book = fbBook,
                    newCoverUri = if (coverPath.isNotEmpty()) Uri.fromFile(File(coverPath)) else frontCoverUri,
                    newBackCoverUri = if (backCoverPath.isNotEmpty()) Uri.fromFile(File(backCoverPath)) else backCoverUri,
                    newPdfUri = if (pdfPath.isNotEmpty()) Uri.fromFile(File(pdfPath)) else pdfUri
                ) { progress ->
                    btnAddBook.text = "Uploading... $progress%"
                }

                result.fold(
                    onSuccess = {
                        Toast.makeText(this@AddBookActivity, "Book updated successfully!", Toast.LENGTH_SHORT).show()
                        finish()
                    },
                    onFailure = { err ->
                        btnAddBook.isEnabled = true
                        btnAddBook.text = "Update Book"
                        Toast.makeText(this@AddBookActivity, err.localizedMessage, Toast.LENGTH_LONG).show()
                    }
                )
            } else {
                val newBookId = "book_" + UUID.randomUUID().toString().take(12)

                var coverPath = ""
                if (frontCoverUri != null) {
                    val file = File(File(filesDir, "book_covers"), "${newBookId}_front.jpg")
                    coverPath = copyUriToInternalFile(frontCoverUri!!, file)
                }

                var backCoverPath = ""
                if (backCoverUri != null) {
                    val file = File(File(filesDir, "book_covers"), "${newBookId}_back.jpg")
                    backCoverPath = copyUriToInternalFile(backCoverUri!!, file)
                }

                var pdfPath = ""
                if (pdfUri != null) {
                    val file = File(File(filesDir, "book_pdfs"), "${newBookId}.pdf")
                    pdfPath = copyUriToInternalFile(pdfUri!!, file)
                }

                val fbBook = Book(
                    bookId = newBookId,
                    title = bookName,
                    author = authorName,
                    description = description,
                    categoryId = "cat_${category.lowercase().take(8)}",
                    categoryName = category,
                    coverImage = coverPath,
                    backCoverImage = backCoverPath,
                    pdfUrl = pdfPath,
                    language = language,
                    publisher = publisher,
                    fileSize = if (pdfFileName != null) "PDF Document" else "12.0 MB",
                    totalPages = 320,
                    rating = 0.0,
                    totalReviews = 0,
                    status = status,
                    uploadedBy = FirebaseManager.currentUserId ?: "admin",
                    createdAt = System.currentTimeMillis(),
                    updatedAt = System.currentTimeMillis()
                )

                val result = BookFirebaseRepository.addBook(
                    book = fbBook,
                    coverUri = if (coverPath.isNotEmpty()) Uri.fromFile(File(coverPath)) else frontCoverUri,
                    backCoverUri = if (backCoverPath.isNotEmpty()) Uri.fromFile(File(backCoverPath)) else backCoverUri,
                    pdfUri = if (pdfPath.isNotEmpty()) Uri.fromFile(File(pdfPath)) else pdfUri
                ) { progress ->
                    btnAddBook.text = "Uploading... $progress%"
                }

                result.fold(
                    onSuccess = {
                        Toast.makeText(this@AddBookActivity, "Book added successfully to Firebase!", Toast.LENGTH_SHORT).show()
                        handleBackNavigation()
                    },
                    onFailure = { err ->
                        btnAddBook.isEnabled = true
                        btnAddBook.text = "Add Book"
                        Toast.makeText(this@AddBookActivity, err.localizedMessage, Toast.LENGTH_LONG).show()
                    }
                )
            }
        }
    }

    private fun copyUriToInternalFile(uri: Uri, destFile: File): String {
        return try {
            destFile.parentFile?.mkdirs()
            contentResolver.openInputStream(uri)?.use { input ->
                FileOutputStream(destFile).use { output ->
                    input.copyTo(output)
                }
            }
            destFile.absolutePath
        } catch (e: Exception) {
            e.printStackTrace()
            uri.toString()
        }
    }

    private fun getFileName(uri: Uri): String? {
        var name: String? = null
        if (uri.scheme == "content") {
            try {
                contentResolver.query(uri, null, null, null, null)?.use { cursor ->
                    if (cursor.moveToFirst()) {
                        val index = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                        if (index != -1) name = cursor.getString(index)
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
        if (name == null) name = uri.path?.substringAfterLast('/')
        return name
    }
}
