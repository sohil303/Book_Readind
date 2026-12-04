package com.example.book_readind

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.example.book_readind.firebase.AuthRepository
import com.example.book_readind.firebase.BookFirebaseRepository
import com.example.book_readind.firebase.CategoryFirebaseRepository
import com.example.book_readind.firebase.FirebaseManager
import com.example.book_readind.firebase.UserFirebaseRepository
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class AdminProfileActivity : AppCompatActivity() {

    private lateinit var btnBack: ImageView
    private lateinit var btnSearch: ImageView
    private lateinit var imgAdminAvatar: ImageView
    private lateinit var tvAdminName: TextView
    private lateinit var tvAdminEmail: TextView
    private lateinit var tvStatBooksAdded: TextView
    private lateinit var tvStatCategories: TextView

    private lateinit var menuAdminEditProfile: LinearLayout
    private lateinit var menuAdminChangePassword: LinearLayout
    private lateinit var menuAdminLogout: LinearLayout

    // Bottom Navigation
    private lateinit var adminNavDashboard: LinearLayout
    private lateinit var adminNavBooks: LinearLayout
    private lateinit var adminNavCategories: LinearLayout
    private lateinit var adminNavProfile: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_admin_profile)

        findViewById<View>(R.id.adminProfileMain)?.let { mainView ->
            ViewCompat.setOnApplyWindowInsetsListener(mainView) { v, insets ->
                val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
                v.setPadding(systemBars.left, systemBars.top, systemBars.right, 0)
                insets
            }
        }

        initViews()
        reloadAdminData()
        setupRealtimeAdminData()
        setupListeners()
    }

    private fun initViews() {
        btnBack = findViewById(R.id.btnBack)
        btnSearch = findViewById(R.id.btnSearch)
        imgAdminAvatar = findViewById(R.id.imgAdminAvatar)
        tvAdminName = findViewById(R.id.tvAdminName)
        tvAdminEmail = findViewById(R.id.tvAdminEmail)
        tvStatBooksAdded = findViewById(R.id.tvStatBooksAdded)
        tvStatCategories = findViewById(R.id.tvStatCategories)

        menuAdminEditProfile = findViewById(R.id.menuAdminEditProfile)
        menuAdminChangePassword = findViewById(R.id.menuAdminChangePassword)
        menuAdminLogout = findViewById(R.id.menuAdminLogout)

        adminNavDashboard = findViewById(R.id.adminNavDashboard)
        adminNavBooks = findViewById(R.id.adminNavBooks)
        adminNavCategories = findViewById(R.id.adminNavCategories)
        adminNavProfile = findViewById(R.id.adminNavProfile)
    }

    override fun onResume() {
        super.onResume()
        reloadAdminData()
    }

    private fun reloadAdminData() {
        val sp = getSharedPreferences("UserData", Context.MODE_PRIVATE)
        val name = sp.getString("adminName", "Admin")
        val email = sp.getString("adminEmail", "admin@bookreading.com")
        val avatar = sp.getString("adminAvatarPath", null)

        tvAdminName.text = name
        tvAdminEmail.text = email
        ImageUtils.loadAvatarIntoImageView(this, avatar, imgAdminAvatar)
        NavigationDrawerHelper.setupDrawerHeader(this, true)
    }

    private fun setupRealtimeAdminData() {
        val uid = FirebaseManager.currentUserId
        if (uid != null) {
            lifecycleScope.launch {
                UserFirebaseRepository.getUserProfileLive(uid).collectLatest { user ->
                    if (user != null) {
                        tvAdminName.text = user.fullName
                        tvAdminEmail.text = user.email
                        ImageUtils.loadAvatarIntoImageView(this@AdminProfileActivity, user.profileImage, imgAdminAvatar)
                        NavigationDrawerHelper.setupDrawerHeader(this@AdminProfileActivity, true)
                    }
                }
            }
        } else {
            reloadAdminData()
        }

        lifecycleScope.launch {
            BookFirebaseRepository.getAllBooksLive().collectLatest { books ->
                tvStatBooksAdded.text = books.size.toString()
            }
        }

        lifecycleScope.launch {
            CategoryFirebaseRepository.getCategoriesLive().collectLatest { categories ->
                tvStatCategories.text = categories.size.toString()
            }
        }
    }

    private fun setupListeners() {
        btnBack.setOnClickListener {
            if (isTaskRoot) {
                val intent = Intent(this, AdminDashboardActivity::class.java)
                startActivity(intent)
                finish()
            } else {
                finish()
            }
        }

        btnSearch.setOnClickListener {
            val intent = Intent(this, SearchActivity::class.java)
            startActivity(intent)
        }

        menuAdminEditProfile.setOnClickListener {
            val intent = Intent(this, EditProfileActivity::class.java)
            intent.putExtra("is_admin", true)
            startActivity(intent)
        }

        menuAdminChangePassword.setOnClickListener {
            val intent = Intent(this, AdminChangePasswordActivity::class.java)
            startActivity(intent)
        }

        menuAdminLogout.setOnClickListener {
            AuthRepository.logout(this)
            val intent = Intent(this, LoginActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            finish()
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
            val intent = Intent(this, AdminBooksActivity::class.java)
            startActivity(intent)
            @Suppress("DEPRECATION")
            overridePendingTransition(0, 0)
        }

        adminNavCategories.setOnClickListener {
            val intent = Intent(this, AdminCategoriesActivity::class.java)
            startActivity(intent)
            @Suppress("DEPRECATION")
            overridePendingTransition(0, 0)
        }

        adminNavProfile.setOnClickListener {
            // Already here
        }

        onBackPressedDispatcher.addCallback(this, object : androidx.activity.OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                val intent = Intent(this@AdminProfileActivity, AdminDashboardActivity::class.java)
                intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
                startActivity(intent)
                finish()
            }
        })
    }
}
