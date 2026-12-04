package com.example.book_readind

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.GravityCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.widget.doOnTextChanged
import androidx.drawerlayout.widget.DrawerLayout
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.book_readind.firebase.AuthRepository
import com.example.book_readind.firebase.BookFirebaseRepository
import com.google.android.material.button.MaterialButton
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class AdminBooksActivity : AppCompatActivity() {

    private lateinit var drawerLayout: DrawerLayout
    private lateinit var btnAdminMenu: ImageView
    private lateinit var btnAdminNotifications: ImageView
    private lateinit var etSearchBooks: EditText
    private lateinit var btnAddBook: MaterialButton

    private lateinit var chipAll: TextView
    private lateinit var chipProgramming: TextView
    private lateinit var chipNovels: TextView
    private lateinit var chipScience: TextView
    private lateinit var chipHistory: TextView
    private lateinit var chipBusiness: TextView
    private lateinit var chipAi: TextView

    private lateinit var rvAdminBooks: RecyclerView
    private lateinit var tvNoBooksFound: TextView
    private lateinit var adminBooksAdapter: AdminBooksAdapter

    private var allAdminBooks: List<BookModel> = emptyList()
    private var currentFilterCategory: String = "All"
    private var currentSearchQuery: String = ""

    // Bottom Navigation
    private lateinit var adminNavDashboard: LinearLayout
    private lateinit var adminNavBooks: LinearLayout
    private lateinit var adminNavCategories: LinearLayout
    private lateinit var adminNavProfile: LinearLayout

    // Drawer items
    private lateinit var itemDrawerLibrary: LinearLayout
    private lateinit var itemDrawerDownloads: LinearLayout
    private lateinit var itemDrawerHistory: LinearLayout
    private lateinit var itemDrawerSettings: LinearLayout
    private lateinit var itemDrawerHelp: LinearLayout
    private lateinit var itemDrawerLogout: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_admin_books)

        findViewById<View>(R.id.adminBooksMain)?.let { mainView ->
            ViewCompat.setOnApplyWindowInsetsListener(mainView) { v, insets ->
                val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
                v.setPadding(systemBars.left, systemBars.top, systemBars.right, 0)
                insets
            }
        }

        initViews()
        NavigationDrawerHelper.setupDrawerHeader(this, true)
        setupRecyclerView()
        setupListeners()
        setupRealtimeBooks()

        val initialFilter = intent.getStringExtra("filter_category")
        if (!initialFilter.isNullOrEmpty()) {
            selectCategoryChip(initialFilter)
        }
    }

    override fun onResume() {
        super.onResume()
        NavigationDrawerHelper.setupDrawerHeader(this, true)
    }

    private fun initViews() {
        drawerLayout = findViewById(R.id.adminDrawerLayout)
        btnAdminMenu = findViewById(R.id.btnAdminMenu)
        btnAdminNotifications = findViewById(R.id.btnAdminNotifications)
        etSearchBooks = findViewById(R.id.etSearchBooks)
        btnAddBook = findViewById(R.id.btnAddBook)

        chipAll = findViewById(R.id.chipAll)
        chipProgramming = findViewById(R.id.chipProgramming)
        chipNovels = findViewById(R.id.chipNovels)
        chipScience = findViewById(R.id.chipScience)
        chipHistory = findViewById(R.id.chipHistory)
        chipBusiness = findViewById(R.id.chipBusiness)
        chipAi = findViewById(R.id.chipAi)

        rvAdminBooks = findViewById(R.id.rvAdminBooks)
        tvNoBooksFound = findViewById(R.id.tvNoBooksFound)

        adminNavDashboard = findViewById(R.id.adminNavDashboard)
        adminNavBooks = findViewById(R.id.adminNavBooks)
        adminNavCategories = findViewById(R.id.adminNavCategories)
        adminNavProfile = findViewById(R.id.adminNavProfile)

        itemDrawerLibrary = findViewById(R.id.itemDrawerLibrary)
        itemDrawerDownloads = findViewById(R.id.itemDrawerDownloads)
        itemDrawerHistory = findViewById(R.id.itemDrawerHistory)
        itemDrawerSettings = findViewById(R.id.itemDrawerSettings)
        itemDrawerHelp = findViewById(R.id.itemDrawerHelp)
        itemDrawerLogout = findViewById(R.id.itemDrawerLogout)
    }

    private fun setupRecyclerView() {
        rvAdminBooks.layoutManager = LinearLayoutManager(this)
        adminBooksAdapter = AdminBooksAdapter(
            bookList = emptyList(),
            onItemClick = { book ->
                val intent = Intent(this, BookDetailActivity::class.java)
                intent.putExtra("book_id", book.id)
                intent.putExtra("book_title", book.title)
                intent.putExtra("is_admin", true)
                startActivity(intent)
            },
            onEditClick = { book ->
                editBook(book)
            },
            onDeleteClick = { book ->
                confirmDeleteBook(book)
            },
            onStatusToggleClick = { book ->
                toggleBookStatus(book)
            },
            onOptionsClick = { book, _ ->
                showBookOptionsMenu(book)
            }
        )
        rvAdminBooks.adapter = adminBooksAdapter
    }

    private fun setupRealtimeBooks() {
        lifecycleScope.launch {
            BookFirebaseRepository.getAllBooksLive().collectLatest { firebaseBooks ->
                BookRepository.syncWithFirebaseBooks(firebaseBooks)
                allAdminBooks = BookRepository.books
                applyFilter()
            }
        }
    }

    private fun applyFilter() {
        var filtered = allAdminBooks

        if (currentFilterCategory != "All") {
            val filter = currentFilterCategory.lowercase()
            filtered = filtered.filter { book ->
                book.genres.any { it.lowercase().contains(filter) }
            }
        }

        if (currentSearchQuery.isNotEmpty()) {
            val q = currentSearchQuery.lowercase().trim()
            filtered = filtered.filter { book ->
                book.title.lowercase().contains(q) ||
                book.author.lowercase().contains(q) ||
                book.genres.any { it.lowercase().contains(q) }
            }
        }

        adminBooksAdapter.updateBooks(filtered)

        if (filtered.isEmpty()) {
            tvNoBooksFound.visibility = View.VISIBLE
            rvAdminBooks.visibility = View.GONE
        } else {
            tvNoBooksFound.visibility = View.GONE
            rvAdminBooks.visibility = View.VISIBLE
        }
    }

    private fun getChipPairs(): List<Pair<TextView, String>> {
        return listOf(
            chipAll to "All",
            chipProgramming to "Programming",
            chipNovels to "Novels",
            chipScience to "Science",
            chipHistory to "History",
            chipBusiness to "Business",
            chipAi to "AI"
        )
    }

    private fun selectCategoryChip(cat: String) {
        val chipPairs = getChipPairs()
        val matchingPair = chipPairs.firstOrNull { it.second.equals(cat, ignoreCase = true) } ?: (chipAll to "All")
        chipPairs.forEach { (c, _) ->
            c.setBackgroundResource(R.drawable.bg_admin_chip_inactive)
            c.setTextColor(Color.parseColor("#475569"))
        }
        matchingPair.first.setBackgroundResource(R.drawable.bg_admin_chip_active)
        matchingPair.first.setTextColor(Color.WHITE)
        currentFilterCategory = matchingPair.second
        applyFilter()
    }

    private fun setupListeners() {
        btnAdminMenu.setOnClickListener {
            if (drawerLayout.isDrawerOpen(GravityCompat.START)) {
                drawerLayout.closeDrawer(GravityCompat.START)
            } else {
                drawerLayout.openDrawer(GravityCompat.START)
            }
        }

        btnAdminNotifications.setOnClickListener {
            Toast.makeText(this, "BookAdmin: All books synced with Firestore.", Toast.LENGTH_SHORT).show()
        }

        btnAddBook.setOnClickListener {
            val intent = Intent(this, AddBookActivity::class.java)
            startActivity(intent)
        }

        etSearchBooks.doOnTextChanged { text, _, _, _ ->
            currentSearchQuery = text?.toString().orEmpty()
            applyFilter()
        }

        val chipPairs = getChipPairs()
        chipPairs.forEach { (chip, cat) ->
            chip.setOnClickListener {
                selectCategoryChip(cat)
            }
        }

        adminNavDashboard.setOnClickListener {
            val intent = Intent(this, AdminDashboardActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            startActivity(intent)
            @Suppress("DEPRECATION")
            overridePendingTransition(0, 0)
            finish()
        }

        adminNavBooks.setOnClickListener {
            // Already here
        }

        adminNavCategories.setOnClickListener {
            val intent = Intent(this, AdminCategoriesActivity::class.java)
            startActivity(intent)
            @Suppress("DEPRECATION")
            overridePendingTransition(0, 0)
        }

        adminNavProfile.setOnClickListener {
            val intent = Intent(this, AdminProfileActivity::class.java)
            startActivity(intent)
            @Suppress("DEPRECATION")
            overridePendingTransition(0, 0)
        }

        onBackPressedDispatcher.addCallback(this, object : androidx.activity.OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                val intent = Intent(this@AdminBooksActivity, AdminDashboardActivity::class.java)
                intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
                startActivity(intent)
                finish()
            }
        })

        itemDrawerLibrary.setOnClickListener {
            drawerLayout.closeDrawer(GravityCompat.START)
            startActivity(Intent(this, MyLibraryActivity::class.java))
        }

        itemDrawerDownloads.setOnClickListener {
            drawerLayout.closeDrawer(GravityCompat.START)
            startActivity(Intent(this, MyLibraryActivity::class.java))
        }

        itemDrawerHistory.setOnClickListener {
            drawerLayout.closeDrawer(GravityCompat.START)
            startActivity(Intent(this, MyLibraryActivity::class.java))
        }

        itemDrawerSettings.setOnClickListener {
            drawerLayout.closeDrawer(GravityCompat.START)
            startActivity(Intent(this, SettingsActivity::class.java))
        }

        itemDrawerHelp.setOnClickListener {
            drawerLayout.closeDrawer(GravityCompat.START)
            startActivity(Intent(this, HelpActivity::class.java))
        }

        itemDrawerLogout.setOnClickListener {
            drawerLayout.closeDrawer(GravityCompat.START)
            com.example.book_readind.firebase.AuthRepository.logout(this)
            val intent = Intent(this, LoginActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            finish()
        }
    }

    private fun editBook(book: BookModel) {
        val intent = Intent(this, AddBookActivity::class.java)
        intent.putExtra("edit_book_id", book.id)
        startActivity(intent)
    }

    private fun toggleBookStatus(book: BookModel) {
        val newStatus = if (book.status.equals("Active", ignoreCase = true)) "Inactive" else "Active"
        lifecycleScope.launch {
            val result = BookFirebaseRepository.updateBookStatus(book.id, newStatus)
            result.fold(
                onSuccess = {
                    val message = "Book '${book.title}' is now $newStatus"
                    Toast.makeText(this@AdminBooksActivity, message, Toast.LENGTH_SHORT).show()
                },
                onFailure = { err ->
                    Toast.makeText(this@AdminBooksActivity, err.localizedMessage, Toast.LENGTH_SHORT).show()
                }
            )
        }
    }

    private fun showBookOptionsMenu(book: BookModel) {
        val statusAction = if (book.status.equals("Active", ignoreCase = true)) "Mark as Inactive" else "Mark as Active"
        val options = arrayOf("Edit Book", statusAction, "Delete Book", "Preview Book")
        AlertDialog.Builder(this)
            .setTitle(book.title)
            .setItems(options) { _, which ->
                when (which) {
                    0 -> editBook(book)
                    1 -> toggleBookStatus(book)
                    2 -> confirmDeleteBook(book)
                    3 -> {
                        val intent = Intent(this, BookReadingActivity::class.java)
                        intent.putExtra("book_id", book.id)
                        intent.putExtra("book_title", book.title)
                        intent.putExtra("book_pdf_uri", book.pdfUri ?: "")
                        startActivity(intent)
                    }
                }
            }
            .show()
    }

    private fun confirmDeleteBook(book: BookModel) {
        AlertDialog.Builder(this)
            .setTitle("Delete Book")
            .setMessage("Are you sure you want to permanently delete '${book.title}' from Firebase?")
            .setPositiveButton("Delete") { _, _ ->
                lifecycleScope.launch {
                    val result = BookFirebaseRepository.deleteBook(book.id)
                    result.fold(
                        onSuccess = {
                            Toast.makeText(this@AdminBooksActivity, "'${book.title}' deleted from Firebase", Toast.LENGTH_SHORT).show()
                        },
                        onFailure = { err ->
                            Toast.makeText(this@AdminBooksActivity, err.localizedMessage, Toast.LENGTH_LONG).show()
                        }
                    )
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
}
