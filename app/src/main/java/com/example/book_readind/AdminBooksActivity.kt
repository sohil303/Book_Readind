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
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.button.MaterialButton

class AdminBooksActivity : AppCompatActivity() {

    private lateinit var drawerLayout: DrawerLayout
    private lateinit var btnAdminMenu: ImageView
    private lateinit var btnAdminNotifications: ImageView
    private lateinit var etSearchBooks: EditText
    private lateinit var btnAddBook: MaterialButton

    private lateinit var chipAll: TextView
    private lateinit var chipFiction: TextView
    private lateinit var chipNonFiction: TextView
    private lateinit var chipSciFi: TextView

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
        setupRecyclerView()
        setupListeners()
    }

    override fun onResume() {
        super.onResume()
        // Reload books when returning from AddBookActivity
        loadBooks()
    }

    private fun initViews() {
        drawerLayout = findViewById(R.id.adminDrawerLayout)
        btnAdminMenu = findViewById(R.id.btnAdminMenu)
        btnAdminNotifications = findViewById(R.id.btnAdminNotifications)
        etSearchBooks = findViewById(R.id.etSearchBooks)
        btnAddBook = findViewById(R.id.btnAddBook)

        chipAll = findViewById(R.id.chipAll)
        chipFiction = findViewById(R.id.chipFiction)
        chipNonFiction = findViewById(R.id.chipNonFiction)
        chipSciFi = findViewById(R.id.chipSciFi)

        rvAdminBooks = findViewById(R.id.rvAdminBooks)
        tvNoBooksFound = findViewById(R.id.tvNoBooksFound)

        adminNavDashboard = findViewById(R.id.adminNavDashboard)
        adminNavBooks = findViewById(R.id.adminNavBooks)
        adminNavCategories = findViewById(R.id.adminNavCategories)
        adminNavProfile = findViewById(R.id.adminNavProfile)

        // Drawer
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

    private fun loadBooks() {
        BookRepository.loadCustomBooks(this)
        allAdminBooks = BookRepository.books
        applyFilter()
    }

    private fun applyFilter() {
        var filtered = allAdminBooks

        // Apply Category Filter
        if (currentFilterCategory != "All") {
            val filter = currentFilterCategory.lowercase()
            filtered = filtered.filter { book ->
                book.genres.any { it.lowercase().contains(filter) } ||
                (filter == "fiction" && (book.genres.any { it.contains("fiction", ignoreCase = true) || it.contains("novel", ignoreCase = true) })) ||
                (filter == "non-fiction" && (book.genres.any { it.contains("business", ignoreCase = true) || it.contains("programming", ignoreCase = true) || it.contains("history", ignoreCase = true) })) ||
                (filter == "sci-fi" && (book.genres.any { it.contains("sci", ignoreCase = true) || it.contains("ai", ignoreCase = true) }))
            }
        }

        // Apply Search Query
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

    private fun setupListeners() {
        btnAdminMenu.setOnClickListener {
            if (drawerLayout.isDrawerOpen(GravityCompat.START)) {
                drawerLayout.closeDrawer(GravityCompat.START)
            } else {
                drawerLayout.openDrawer(GravityCompat.START)
            }
        }

        btnAdminNotifications.setOnClickListener {
            Toast.makeText(this, "BookAdmin: All books active and available in library.", Toast.LENGTH_SHORT).show()
        }

        // Launch Add Book Activity!
        btnAddBook.setOnClickListener {
            val intent = Intent(this, AddBookActivity::class.java)
            startActivity(intent)
        }

        // Search text watcher
        etSearchBooks.doOnTextChanged { text, _, _, _ ->
            currentSearchQuery = text?.toString().orEmpty()
            applyFilter()
        }

        // Chip Clicks
        val chipPairs = listOf(
            chipAll to "All",
            chipFiction to "Fiction",
            chipNonFiction to "Non-Fiction",
            chipSciFi to "Sci-Fi"
        )

        chipPairs.forEach { (chip, cat) ->
            chip.setOnClickListener {
                chipPairs.forEach { (c, _) ->
                    c.setBackgroundResource(R.drawable.bg_admin_chip_inactive)
                    c.setTextColor(Color.parseColor("#475569"))
                }
                chip.setBackgroundResource(R.drawable.bg_admin_chip_active)
                chip.setTextColor(Color.WHITE)
                currentFilterCategory = cat
                applyFilter()
            }
        }

        // Bottom Navigation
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
            finish()
        }

        adminNavProfile.setOnClickListener {
            val intent = Intent(this, AdminProfileActivity::class.java)
            startActivity(intent)
            @Suppress("DEPRECATION")
            overridePendingTransition(0, 0)
            finish()
        }

        // Drawer items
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
            val sharedPreferences = getSharedPreferences("UserData", Context.MODE_PRIVATE)
            sharedPreferences.edit().putBoolean("isLoggedIn", false).apply()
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
        BookRepository.updateBookStatus(this, book.id, newStatus)
        Toast.makeText(this, "'${book.title}' is now $newStatus", Toast.LENGTH_SHORT).show()
        loadBooks()
    }

    private fun showBookOptionsMenu(book: BookModel) {
        val statusAction = if (book.status.equals("Active", ignoreCase = true)) "Mark as Inactive" else "Mark as Active"
        val options = arrayOf("Edit Book", statusAction, "Delete Book", "Preview / Read Book", "View Book Details")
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
                        startActivity(intent)
                    }
                    4 -> {
                        val intent = Intent(this, BookDetailActivity::class.java)
                        intent.putExtra("book_id", book.id)
                        intent.putExtra("book_title", book.title)
                        startActivity(intent)
                    }
                }
            }
            .show()
    }

    private fun confirmDeleteBook(book: BookModel) {
        AlertDialog.Builder(this)
            .setTitle("Delete Book")
            .setMessage("Are you sure you want to remove '${book.title}' from the catalog?")
            .setPositiveButton("Delete") { _, _ ->
                BookRepository.deleteBook(this, book.id)
                Toast.makeText(this, "'${book.title}' deleted successfully", Toast.LENGTH_SHORT).show()
                loadBooks()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
}
