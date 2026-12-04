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
import androidx.core.view.GravityCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.drawerlayout.widget.DrawerLayout
import androidx.lifecycle.lifecycleScope
import com.example.book_readind.firebase.AuthRepository
import com.example.book_readind.firebase.FirebaseManager
import com.example.book_readind.firebase.ReadingFirebaseRepository
import com.example.book_readind.firebase.UserFirebaseRepository
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class ProfileActivity : AppCompatActivity() {

    private lateinit var drawerLayout: DrawerLayout
    private lateinit var btnBack: ImageView
    private lateinit var btnSearch: ImageView
    private lateinit var imgProfileAvatar: ImageView
    private lateinit var btnEditAvatar: View

    private lateinit var tvProfileName: TextView
    private lateinit var tvProfileEmail: TextView
    private lateinit var tvProfileLibraryCount: TextView
    private lateinit var tvProfileAchievementsBadge: TextView

    // Action Menu items
    private lateinit var btnMenuEditProfile: LinearLayout
    private lateinit var btnMenuMyLibrary: LinearLayout
    private lateinit var btnMenuAchievements: LinearLayout
    private lateinit var btnMenuLogout: LinearLayout

    // Drawer items
    private lateinit var itemDrawerLibrary: LinearLayout
    private lateinit var itemDrawerDownloads: LinearLayout
    private lateinit var itemDrawerHistory: LinearLayout
    private lateinit var itemDrawerSettings: LinearLayout
    private lateinit var itemDrawerHelp: LinearLayout
    private lateinit var itemDrawerLogout: LinearLayout

    // Bottom Navigation
    private lateinit var navHome: LinearLayout
    private lateinit var navCategories: LinearLayout
    private lateinit var navFavorites: LinearLayout
    private lateinit var navProfile: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_profile)

        findViewById<View>(R.id.profileMain)?.let { mainView ->
            ViewCompat.setOnApplyWindowInsetsListener(mainView) { v, insets ->
                val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
                v.setPadding(systemBars.left, systemBars.top, systemBars.right, 0)
                insets
            }
        }

        initViews()
        reloadProfileData()
        setupRealtimeUserData()
        setupListeners()

        onBackPressedDispatcher.addCallback(this, object : androidx.activity.OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                if (drawerLayout.isDrawerOpen(GravityCompat.START)) {
                    drawerLayout.closeDrawer(GravityCompat.START)
                } else {
                    val intent = Intent(this@ProfileActivity, DashboardActivity::class.java)
                    intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
                    startActivity(intent)
                    finish()
                }
            }
        })
    }

    private fun initViews() {
        drawerLayout = findViewById(R.id.drawerLayout)
        btnBack = findViewById(R.id.btnBack)
        btnSearch = findViewById(R.id.btnSearch)
        imgProfileAvatar = findViewById(R.id.imgProfileAvatar)
        btnEditAvatar = findViewById(R.id.btnEditAvatar)

        tvProfileName = findViewById(R.id.tvProfileName)
        tvProfileEmail = findViewById(R.id.tvProfileEmail)
        tvProfileLibraryCount = findViewById(R.id.tvProfileLibraryCount)
        tvProfileAchievementsBadge = findViewById(R.id.tvProfileAchievementsBadge)

        btnMenuEditProfile = findViewById(R.id.btnMenuEditProfile)
        btnMenuMyLibrary = findViewById(R.id.btnMenuMyLibrary)
        btnMenuAchievements = findViewById(R.id.btnMenuAchievements)
        btnMenuLogout = findViewById(R.id.btnMenuLogout)

        itemDrawerLibrary = findViewById(R.id.itemDrawerLibrary)
        itemDrawerDownloads = findViewById(R.id.itemDrawerDownloads)
        itemDrawerHistory = findViewById(R.id.itemDrawerHistory)
        itemDrawerSettings = findViewById(R.id.itemDrawerSettings)
        itemDrawerHelp = findViewById(R.id.itemDrawerHelp)
        itemDrawerLogout = findViewById(R.id.itemDrawerLogout)

        navHome = findViewById(R.id.navHome)
        navCategories = findViewById(R.id.navCategories)
        navFavorites = findViewById(R.id.navFavorites)
        navProfile = findViewById(R.id.navProfile)
    }

    override fun onResume() {
        super.onResume()
        reloadProfileData()
    }

    private fun reloadProfileData() {
        val sp = getSharedPreferences("UserData", Context.MODE_PRIVATE)
        val name = sp.getString("userName", "Reader")
        val email = sp.getString("userEmail", "reader@example.com")
        val avatar = sp.getString("userAvatarPath", null)

        tvProfileName.text = name
        tvProfileEmail.text = email
        ImageUtils.loadAvatarIntoImageView(this, avatar, imgProfileAvatar)
        NavigationDrawerHelper.setupDrawerHeader(this, false)
    }

    private fun setupRealtimeUserData() {
        val uid = FirebaseManager.currentUserId
        if (uid != null) {
            lifecycleScope.launch {
                UserFirebaseRepository.getUserProfileLive(uid).collectLatest { user ->
                    if (user != null) {
                        tvProfileName.text = user.fullName
                        tvProfileEmail.text = user.email
                        ImageUtils.loadAvatarIntoImageView(this@ProfileActivity, user.profileImage, imgProfileAvatar)
                        NavigationDrawerHelper.setupDrawerHeader(this@ProfileActivity, false)
                    }
                }
            }
            lifecycleScope.launch {
                ReadingFirebaseRepository.getUserReadingHistoryLive(uid).collectLatest { list ->
                    val count = list.size
                    tvProfileLibraryCount.text = if (count == 1) "1 Book" else "$count Books"
                    val completed = list.count { it.readingProgress >= 95 || it.currentPage >= it.totalPages }
                    val level = 1 + (completed / 2)
                    tvProfileAchievementsBadge.text = "Level $level"
                }
            }
        } else {
            reloadProfileData()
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

        btnSearch.setOnClickListener {
            val intent = Intent(this, SearchActivity::class.java)
            startActivity(intent)
            @Suppress("DEPRECATION")
            overridePendingTransition(0, 0)
        }

        val openEditProfileAction = View.OnClickListener {
            val intent = Intent(this, EditProfileActivity::class.java)
            intent.putExtra("is_admin", false)
            startActivity(intent)
        }
        btnMenuEditProfile.setOnClickListener(openEditProfileAction)
        btnEditAvatar.setOnClickListener(openEditProfileAction)
        imgProfileAvatar.setOnClickListener(openEditProfileAction)

        btnMenuMyLibrary.setOnClickListener {
            val intent = Intent(this, MyLibraryActivity::class.java)
            startActivity(intent)
        }

        btnMenuAchievements.setOnClickListener {
            val intent = Intent(this, AchievementsActivity::class.java)
            startActivity(intent)
        }

        btnMenuLogout.setOnClickListener {
            performLogout()
        }

        itemDrawerLibrary.setOnClickListener {
            drawerLayout.closeDrawer(GravityCompat.START)
            startActivity(Intent(this, MyLibraryActivity::class.java))
        }

        itemDrawerDownloads.setOnClickListener {
            drawerLayout.closeDrawer(GravityCompat.START)
            val intent = Intent(this, MyLibraryActivity::class.java)
            intent.putExtra("selected_tab", 1)
            startActivity(intent)
        }

        itemDrawerHistory.setOnClickListener {
            drawerLayout.closeDrawer(GravityCompat.START)
            val intent = Intent(this, MyLibraryActivity::class.java)
            intent.putExtra("selected_tab", 2)
            startActivity(intent)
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
            performLogout()
        }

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
        }

        navFavorites.setOnClickListener {
            val intent = Intent(this, FavoritesActivity::class.java)
            startActivity(intent)
            @Suppress("DEPRECATION")
            overridePendingTransition(0, 0)
        }

        navProfile.setOnClickListener {
            // Already here
        }
    }

    private fun performLogout() {
        AuthRepository.logout(this)
        Toast.makeText(this, "Logged out successfully", Toast.LENGTH_SHORT).show()
        val intent = Intent(this, LoginActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }
}
