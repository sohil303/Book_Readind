package com.example.book_readind

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.speech.RecognizerIntent
import android.view.View
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.widget.doOnTextChanged
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class SearchActivity : AppCompatActivity() {

    private lateinit var btnBack: ImageView
    private lateinit var btnProfileBadge: ImageView
    private lateinit var btnSearchIcon: ImageView
    private lateinit var etSearchInput: EditText
    private lateinit var btnClearSearch: ImageView
    private lateinit var btnVoiceSearch: ImageView
    private lateinit var btnClearAll: TextView
    private lateinit var layoutRecentSearches: View
    private lateinit var chipClassicLiterature: View
    private lateinit var chipPhilosophy: View
    private lateinit var chipJaneAusten: View
    private lateinit var rvSearchResults: RecyclerView
    private lateinit var tvNoResults: TextView

    // Bottom Navigation
    private lateinit var navHome: LinearLayout
    private lateinit var navCategories: LinearLayout
    private lateinit var navFavorites: LinearLayout
    private lateinit var navProfile: LinearLayout

    private lateinit var searchAdapter: SearchResultAdapter
    private var allBooks = listOf<BookModel>()
    private val favoriteBookIds = mutableSetOf<String>()

    private val speechRecognizerLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val spoken = result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.firstOrNull()
            if (!spoken.isNullOrBlank()) {
                etSearchInput.setText(spoken)
                etSearchInput.setSelection(spoken.length)
                filterBooks(spoken)
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_search)

        // Handle edge-to-edge system insets
        findViewById<View>(R.id.searchMain)?.let { mainView ->
            ViewCompat.setOnApplyWindowInsetsListener(mainView) { v, insets ->
                val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
                v.setPadding(systemBars.left, systemBars.top, systemBars.right, 0)
                insets
            }
        }

        initViews()
        loadFavorites()
        initData()
        setupRecyclerView()
        setupListeners()

        // If query was passed via Intent
        val initialQuery = intent.getStringExtra("query")
        if (!initialQuery.isNullOrEmpty()) {
            etSearchInput.setText(initialQuery)
            etSearchInput.setSelection(initialQuery.length)
            filterBooks(initialQuery)
        }
    }

    override fun onResume() {
        super.onResume()
        loadFavorites()
        initData()
        val query = etSearchInput.text?.toString().orEmpty()
        filterBooks(query)
    }

    private fun initViews() {
        btnBack = findViewById(R.id.btnBack)
        btnProfileBadge = findViewById(R.id.btnProfileBadge)
        btnSearchIcon = findViewById(R.id.btnSearchIcon)
        etSearchInput = findViewById(R.id.etSearchInput)
        btnClearSearch = findViewById(R.id.btnClearSearch)
        btnVoiceSearch = findViewById(R.id.btnVoiceSearch)
        btnClearAll = findViewById(R.id.btnClearAll)
        layoutRecentSearches = findViewById(R.id.layoutRecentSearches)
        chipClassicLiterature = findViewById(R.id.chipClassicLiterature)
        chipPhilosophy = findViewById(R.id.chipPhilosophy)
        chipJaneAusten = findViewById(R.id.chipJaneAusten)
        rvSearchResults = findViewById(R.id.rvSearchResults)
        tvNoResults = findViewById(R.id.tvNoResults)

        navHome = findViewById(R.id.navHome)
        navCategories = findViewById(R.id.navCategories)
        navFavorites = findViewById(R.id.navFavorites)
        navProfile = findViewById(R.id.navProfile)
    }

    private fun loadFavorites() {
        favoriteBookIds.clear()
        val sp = getSharedPreferences("UserFavorites", Context.MODE_PRIVATE)
        val saved = sp.getStringSet("favorite_ids", emptySet()).orEmpty()
        favoriteBookIds.addAll(saved)
    }

    private fun saveFavorites() {
        val sp = getSharedPreferences("UserFavorites", Context.MODE_PRIVATE)
        sp.edit().putStringSet("favorite_ids", favoriteBookIds).apply()
    }

    private fun initData() {
        // Load custom books added by admin, plus default books (active only for search)
        BookRepository.loadCustomBooks(this)
        allBooks = BookRepository.activeBooks
    }

    private fun setupRecyclerView() {
        searchAdapter = SearchResultAdapter(
            bookList = allBooks.toMutableList(),
            favoriteBookIds = favoriteBookIds,
            onItemClick = { book ->
                val intent = Intent(this, BookDetailActivity::class.java)
                intent.putExtra("book_id", book.id)
                intent.putExtra("book_title", book.title)
                intent.putExtra("book_author", book.author)
                intent.putExtra("book_rating", book.rating)
                startActivity(intent)
            },
            onBookmarkClick = { book, isBookmarked ->
                saveFavorites()
                val msg = if (isBookmarked) "Saved '${book.title}' to favorites" else "Removed from favorites"
                Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
            }
        )
        rvSearchResults.layoutManager = LinearLayoutManager(this)
        rvSearchResults.adapter = searchAdapter
    }

    private fun setupListeners() {
        btnBack.setOnClickListener {
            finish()
        }

        btnProfileBadge.setOnClickListener {
            val intent = Intent(this, ProfileActivity::class.java)
            startActivity(intent)
            @Suppress("DEPRECATION")
            overridePendingTransition(0, 0)
        }

        btnSearchIcon.setOnClickListener {
            filterBooks(etSearchInput.text?.toString().orEmpty())
            hideKeyboard()
        }

        btnVoiceSearch.setOnClickListener {
            startVoiceRecognition()
        }

        btnClearSearch.setOnClickListener {
            etSearchInput.text?.clear()
            filterBooks("")
            btnClearSearch.visibility = View.GONE
        }

        btnClearAll.setOnClickListener {
            layoutRecentSearches.visibility = View.GONE
            Toast.makeText(this, "Recent searches cleared", Toast.LENGTH_SHORT).show()
        }

        // Live text filter
        etSearchInput.doOnTextChanged { text, _, _, _ ->
            val q = text?.toString().orEmpty()
            btnClearSearch.visibility = if (q.isNotEmpty()) View.VISIBLE else View.GONE
            filterBooks(q)
        }

        // Keyboard search action (IME_ACTION_SEARCH)
        etSearchInput.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_SEARCH || actionId == EditorInfo.IME_ACTION_DONE) {
                filterBooks(etSearchInput.text?.toString().orEmpty())
                hideKeyboard()
                true
            } else {
                false
            }
        }

        // Recent search chip triggers
        chipClassicLiterature.setOnClickListener {
            etSearchInput.setText("Classic")
            etSearchInput.setSelection("Classic".length)
            filterBooks("Classic")
        }

        chipPhilosophy.setOnClickListener {
            etSearchInput.setText("Philosophy")
            etSearchInput.setSelection("Philosophy".length)
            filterBooks("Philosophy")
        }

        chipJaneAusten.setOnClickListener {
            etSearchInput.setText("Jane Austen")
            etSearchInput.setSelection("Jane Austen".length)
            filterBooks("Jane Austen")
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

    private fun startVoiceRecognition() {
        try {
            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                putExtra(RecognizerIntent.EXTRA_PROMPT, "Search for books, authors, or genres...")
            }
            speechRecognizerLauncher.launch(intent)
        } catch (e: Exception) {
            Toast.makeText(this, "Voice search is not available on this device", Toast.LENGTH_SHORT).show()
        }
    }

    private fun hideKeyboard() {
        val imm = getSystemService(Context.INPUT_METHOD_SERVICE) as? InputMethodManager
        imm?.hideSoftInputFromWindow(etSearchInput.windowToken, 0)
    }

    private fun filterBooks(query: String) {
        val trimmed = query.trim().lowercase()
        val filtered = if (trimmed.isEmpty()) {
            allBooks
        } else {
            allBooks.filter { book ->
                book.title.lowercase().contains(trimmed) ||
                book.author.lowercase().contains(trimmed) ||
                book.genres.any { it.lowercase().contains(trimmed) } ||
                book.description.lowercase().contains(trimmed)
            }
        }

        searchAdapter.updateData(filtered)

        if (filtered.isEmpty()) {
            tvNoResults.visibility = View.VISIBLE
            tvNoResults.text = "No books found matching \"$query\""
            rvSearchResults.visibility = View.GONE
        } else {
            tvNoResults.visibility = View.GONE
            rvSearchResults.visibility = View.VISIBLE
        }
    }
}
