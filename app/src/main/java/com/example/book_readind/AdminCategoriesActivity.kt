package com.example.book_readind

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.GravityCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.drawerlayout.widget.DrawerLayout
import androidx.lifecycle.lifecycleScope
import com.example.book_readind.firebase.AuthRepository
import com.example.book_readind.firebase.CategoryFirebaseRepository
import com.example.book_readind.models.Category
import com.google.android.material.card.MaterialCardView
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class AdminCategoriesActivity : AppCompatActivity() {

    private lateinit var drawerLayout: DrawerLayout
    private lateinit var btnAdminMenu: ImageView
    private lateinit var btnAdminSearch: ImageView
    private lateinit var btnAdminNotifications: ImageView

    private lateinit var cardCatProgramming: MaterialCardView
    private lateinit var cardCatNovels: MaterialCardView
    private lateinit var cardCatScience: MaterialCardView
    private lateinit var cardCatHistory: MaterialCardView
    private lateinit var cardCatBusiness: MaterialCardView
    private lateinit var cardCatAi: MaterialCardView

    private lateinit var tvCountProgramming: android.widget.TextView
    private lateinit var tvCountNovels: android.widget.TextView
    private lateinit var tvCountScience: android.widget.TextView
    private lateinit var tvCountHistory: android.widget.TextView
    private lateinit var tvCountBusiness: android.widget.TextView
    private lateinit var tvCountAi: android.widget.TextView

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
        setContentView(R.layout.activity_admin_categories)

        findViewById<View>(R.id.adminCategoriesMain)?.let { mainView ->
            ViewCompat.setOnApplyWindowInsetsListener(mainView) { v, insets ->
                val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
                v.setPadding(systemBars.left, systemBars.top, systemBars.right, 0)
                insets
            }
        }

        initViews()
        NavigationDrawerHelper.setupDrawerHeader(this, true)
        setupListeners()
        setupRealtimeCategories()
    }

    private fun initViews() {
        drawerLayout = findViewById(R.id.adminDrawerLayout)
        btnAdminMenu = findViewById(R.id.btnAdminMenu)
        btnAdminSearch = findViewById(R.id.btnAdminSearch)
        btnAdminNotifications = findViewById(R.id.btnAdminNotifications)

        cardCatProgramming = findViewById(R.id.cardCatProgramming)
        cardCatNovels = findViewById(R.id.cardCatNovels)
        cardCatScience = findViewById(R.id.cardCatScience)
        cardCatHistory = findViewById(R.id.cardCatHistory)
        cardCatBusiness = findViewById(R.id.cardCatBusiness)
        cardCatAi = findViewById(R.id.cardCatAi)

        tvCountProgramming = findViewById(R.id.tvCountProgramming)
        tvCountNovels = findViewById(R.id.tvCountNovels)
        tvCountScience = findViewById(R.id.tvCountScience)
        tvCountHistory = findViewById(R.id.tvCountHistory)
        tvCountBusiness = findViewById(R.id.tvCountBusiness)
        tvCountAi = findViewById(R.id.tvCountAi)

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

    override fun onResume() {
        super.onResume()
        NavigationDrawerHelper.setupDrawerHeader(this, true)
    }

    private fun setupRealtimeCategories() {
        lifecycleScope.launch {
            CategoryFirebaseRepository.getCategoriesLive().collectLatest { categories ->
                // Real-time synchronization
            }
        }

        lifecycleScope.launch {
            com.example.book_readind.firebase.BookFirebaseRepository.getAllBooksLive().collectLatest { allBooks ->
                val active = allBooks.filter { it.status.isEmpty() || it.status.equals("Active", ignoreCase = true) }

                fun countFor(cat: String): Int {
                    val catLow = cat.lowercase().trim()
                    return active.count { b ->
                        val bCat = b.categoryName.lowercase().trim()
                        val bId = b.categoryId.lowercase().trim()
                        bCat.equals(catLow) || bId.equals(catLow) || bCat.contains(catLow) ||
                        (catLow.contains("program") && bCat.contains("program")) ||
                        (catLow.contains("novel") && (bCat.contains("novel") || bCat.contains("fiction"))) ||
                        (catLow.contains("sci") && bCat.contains("sci")) ||
                        (catLow.contains("hist") && bCat.contains("hist")) ||
                        (catLow.contains("busi") && bCat.contains("busi")) ||
                        (catLow.contains("ai") && (bCat.contains("ai") || bCat.contains("intelligence")))
                    }
                }

                fun formatCount(count: Int): String = if (count == 1) "1 Book" else "$count Books"

                tvCountProgramming.text = formatCount(countFor("Programming"))
                tvCountNovels.text = formatCount(countFor("Novels"))
                tvCountScience.text = formatCount(countFor("Science"))
                tvCountHistory.text = formatCount(countFor("History"))
                tvCountBusiness.text = formatCount(countFor("Business"))
                tvCountAi.text = formatCount(countFor("AI"))
            }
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

        btnAdminSearch.setOnClickListener {
            val intent = Intent(this, SearchActivity::class.java)
            startActivity(intent)
        }

        btnAdminNotifications.setOnClickListener {
            showAddCategoryDialog()
        }

        // Category clicks with options menu (View Books, Edit Category, Delete Category)
        cardCatProgramming.setOnClickListener { showCategoryDialog("cat_prog", "Programming") }
        cardCatNovels.setOnClickListener { showCategoryDialog("cat_novels", "Novels") }
        cardCatScience.setOnClickListener { showCategoryDialog("cat_sci", "Science") }
        cardCatHistory.setOnClickListener { showCategoryDialog("cat_hist", "History") }
        cardCatBusiness.setOnClickListener { showCategoryDialog("cat_biz", "Business") }
        cardCatAi.setOnClickListener { showCategoryDialog("cat_ai", "AI") }

        adminNavDashboard.setOnClickListener {
            val intent = Intent(this, AdminDashboardActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            startActivity(intent)
            @Suppress("DEPRECATION")
            overridePendingTransition(0, 0)
            finish()
        }

        adminNavBooks.setOnClickListener {
            val intent = Intent(this, AdminBooksActivity::class.java)
            startActivity(intent)
            @Suppress("DEPRECATION")
            overridePendingTransition(0, 0)
        }

        adminNavCategories.setOnClickListener {
            // Already here
        }

        adminNavProfile.setOnClickListener {
            val intent = Intent(this, AdminProfileActivity::class.java)
            startActivity(intent)
            @Suppress("DEPRECATION")
            overridePendingTransition(0, 0)
        }

        onBackPressedDispatcher.addCallback(this, object : androidx.activity.OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                val intent = Intent(this@AdminCategoriesActivity, AdminDashboardActivity::class.java)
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
            AuthRepository.logout(this)
            val intent = Intent(this, LoginActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            finish()
        }
    }

    private fun showCategoryDialog(categoryId: String, categoryName: String) {
        val options = arrayOf("View Associated Books", "Edit Category Name", "Delete Category")
        AlertDialog.Builder(this)
            .setTitle("Category: $categoryName")
            .setItems(options) { _, which ->
                when (which) {
                    0 -> openCategoryBooks(categoryName)
                    1 -> showEditCategoryDialog(categoryId, categoryName)
                    2 -> confirmDeleteCategory(categoryId, categoryName)
                }
            }
            .show()
    }

    private fun showAddCategoryDialog() {
        val input = EditText(this)
        input.hint = "Category Name (e.g. Technology)"
        AlertDialog.Builder(this)
            .setTitle("Add New Category")
            .setView(input)
            .setPositiveButton("Create") { _, _ ->
                val name = input.text.toString().trim()
                if (name.isNotEmpty()) {
                    lifecycleScope.launch {
                        val cat = Category(categoryName = name, description = "$name books", status = "Active")
                        CategoryFirebaseRepository.addCategory(cat, null)
                        Toast.makeText(this@AdminCategoriesActivity, "Category '$name' created in Firebase!", Toast.LENGTH_SHORT).show()
                    }
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun showEditCategoryDialog(categoryId: String, currentName: String) {
        val input = EditText(this)
        input.setText(currentName)
        AlertDialog.Builder(this)
            .setTitle("Edit Category")
            .setView(input)
            .setPositiveButton("Update") { _, _ ->
                val updatedName = input.text.toString().trim()
                if (updatedName.isNotEmpty()) {
                    lifecycleScope.launch {
                        val cat = Category(categoryId = categoryId, categoryName = updatedName, status = "Active")
                        CategoryFirebaseRepository.updateCategory(cat, null)
                        Toast.makeText(this@AdminCategoriesActivity, "Category updated to '$updatedName'", Toast.LENGTH_SHORT).show()
                    }
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun confirmDeleteCategory(categoryId: String, categoryName: String) {
        AlertDialog.Builder(this)
            .setTitle("Delete Category")
            .setMessage("Are you sure you want to delete '$categoryName'? Any active books in this category will prevent deletion for data safety.")
            .setPositiveButton("Delete") { _, _ ->
                lifecycleScope.launch {
                    val result = CategoryFirebaseRepository.deleteCategory(categoryId, categoryName)
                    result.fold(
                        onSuccess = {
                            Toast.makeText(this@AdminCategoriesActivity, "Category deleted successfully", Toast.LENGTH_SHORT).show()
                        },
                        onFailure = { err ->
                            Toast.makeText(this@AdminCategoriesActivity, err.localizedMessage, Toast.LENGTH_LONG).show()
                        }
                    )
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun openCategoryBooks(categoryName: String) {
        val intent = Intent(this, AdminBooksActivity::class.java)
        intent.putExtra("filter_category", categoryName)
        startActivity(intent)
    }
}
