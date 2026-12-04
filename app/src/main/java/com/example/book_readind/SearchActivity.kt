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
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.book_readind.firebase.BookFirebaseRepository
import com.example.book_readind.firebase.FavoriteFirebaseRepository
import com.example.book_readind.firebase.FirebaseManager
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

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
    private val favoriteBookIds = mutableSetOf<String>()

    private val speechRecognizerLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val spoken = result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.firstOrNull()
            if (!spoken.isNullOrBlank()) {
                etSearchInput.setText(spoken)
                etSearchInput.setSelection(spoken.length)
                performSearch(spoken)
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_search)

        findViewById<View>(R.id.searchMain)?.let { mainView ->
            ViewCompat.setOnApplyWindowInsetsListener(mainView) { v, insets ->
                val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
                v.setPadding(systemBars.left, systemBars.top, systemBars.right, 0)
                insets
            }
        }

        initViews()
        setupRecyclerView()
        setupListeners()
        setupRealtimeFavorites()

        val initialQuery = intent.getStringExtra("query")
        if (!initialQuery.isNullOrEmpty()) {
            etSearchInput.setText(initialQuery)
            etSearchInput.setSelection(initialQuery.length)
            performSearch(initialQuery)
        } else {
            performSearch("")
        }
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

    private fun setupRecyclerView() {
        rvSearchResults.layoutManager = LinearLayoutManager(this)
        searchAdapter = SearchResultAdapter(
            bookList = mutableListOf(),
            favoriteBookIds = favoriteBookIds,
            onItemClick = { book ->
                val intent = Intent(this, BookDetailActivity::class.java)
                intent.putExtra("book_id", book.id)
                intent.putExtra("book_title", book.title)
                startActivity(intent)
            },
            onBookmarkClick = { book, isFav ->
                val uid = FirebaseManager.currentUserId
                if (uid != null) {
                    lifecycleScope.launch {
                        val fbBook = com.example.book_readind.models.Book(
                            bookId = book.id,
                            title = book.title,
                            author = book.author,
                            coverImage = book.frontCoverUri ?: "",
                            rating = book.rating
                        )
                        FavoriteFirebaseRepository.toggleFavorite(uid, fbBook)
                    }
                }
            }
        )
        rvSearchResults.adapter = searchAdapter
    }

    private fun setupRealtimeFavorites() {
        val uid = FirebaseManager.currentUserId.orEmpty()
        if (uid.isNotEmpty()) {
            lifecycleScope.launch {
                FavoriteFirebaseRepository.getUserFavoritesLive(uid).collectLatest { favs ->
                    favoriteBookIds.clear()
                    favoriteBookIds.addAll(favs.map { it.bookId })
                    val currentText = etSearchInput.text?.toString().orEmpty()
                    performSearch(currentText)
                }
            }
        }
    }

    private fun performSearch(query: String) {
        val q = query.trim()
        btnClearSearch.visibility = if (q.isNotEmpty()) View.VISIBLE else View.GONE
        layoutRecentSearches.visibility = if (q.isEmpty()) View.VISIBLE else View.GONE

        lifecycleScope.launch {
            BookFirebaseRepository.searchBooks(q).collectLatest { firebaseBooks ->
                if (firebaseBooks.isNotEmpty()) {
                    BookRepository.syncWithFirebaseBooks(firebaseBooks)
                }
                val filtered = if (q.isEmpty()) {
                    BookRepository.activeBooks
                } else {
                    BookRepository.activeBooks.filter {
                        it.title.contains(q, ignoreCase = true) ||
                        it.author.contains(q, ignoreCase = true) ||
                        it.genres.any { g -> g.contains(q, ignoreCase = true) }
                    }
                }

                if (filtered.isEmpty() && q.isNotEmpty()) {
                    tvNoResults.visibility = View.VISIBLE
                    tvNoResults.text = "No results found for \"$q\""
                    rvSearchResults.visibility = View.GONE
                } else {
                    tvNoResults.visibility = View.GONE
                    rvSearchResults.visibility = View.VISIBLE
                    searchAdapter.updateData(filtered, favoriteBookIds)
                }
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

        btnProfileBadge.setOnClickListener {
            val userPrefs = getSharedPreferences("UserData", Context.MODE_PRIVATE)
            val isAdmin = userPrefs.getBoolean("isAdmin", false)
            val target = if (isAdmin) AdminProfileActivity::class.java else ProfileActivity::class.java
            startActivity(Intent(this, target))
        }

        btnClearSearch.setOnClickListener {
            etSearchInput.setText("")
            performSearch("")
        }

        btnVoiceSearch.setOnClickListener {
            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                putExtra(RecognizerIntent.EXTRA_PROMPT, "Speak book name, author, or category...")
            }
            try {
                speechRecognizerLauncher.launch(intent)
            } catch (e: Exception) {
                Toast.makeText(this, "Voice search is not supported on this device", Toast.LENGTH_SHORT).show()
            }
        }

        etSearchInput.doOnTextChanged { text, _, _, _ ->
            performSearch(text?.toString().orEmpty())
        }

        etSearchInput.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                hideKeyboard()
                true
            } else false
        }

        chipClassicLiterature.setOnClickListener {
            etSearchInput.setText("Classic Literature")
            etSearchInput.setSelection(etSearchInput.text.length)
            performSearch("Classic")
        }

        chipPhilosophy.setOnClickListener {
            etSearchInput.setText("Philosophy")
            etSearchInput.setSelection(etSearchInput.text.length)
            performSearch("Philosophy")
        }

        chipJaneAusten.setOnClickListener {
            etSearchInput.setText("Eleanor Sterling")
            etSearchInput.setSelection(etSearchInput.text.length)
            performSearch("Sterling")
        }

        btnClearAll.setOnClickListener {
            layoutRecentSearches.visibility = View.GONE
            Toast.makeText(this, "Recent searches cleared", Toast.LENGTH_SHORT).show()
        }

        val userPrefs = getSharedPreferences("UserData", Context.MODE_PRIVATE)
        val isAdmin = userPrefs.getBoolean("isAdmin", false)

        navHome.setOnClickListener {
            val target = if (isAdmin) AdminDashboardActivity::class.java else DashboardActivity::class.java
            val intent = Intent(this, target)
            intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            startActivity(intent)
            finish()
        }

        navCategories.setOnClickListener {
            val target = if (isAdmin) AdminCategoriesActivity::class.java else CategoriesActivity::class.java
            startActivity(Intent(this, target))
            finish()
        }

        navFavorites.setOnClickListener {
            val target = if (isAdmin) AdminBooksActivity::class.java else FavoritesActivity::class.java
            startActivity(Intent(this, target))
            finish()
        }

        navProfile.setOnClickListener {
            val target = if (isAdmin) AdminProfileActivity::class.java else ProfileActivity::class.java
            startActivity(Intent(this, target))
            finish()
        }
    }

    private fun hideKeyboard() {
        val imm = getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
        imm.hideSoftInputFromWindow(etSearchInput.windowToken, 0)
    }
}
