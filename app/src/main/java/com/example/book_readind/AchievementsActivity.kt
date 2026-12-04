package com.example.book_readind

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.example.book_readind.firebase.FirebaseManager
import com.example.book_readind.firebase.ReadingFirebaseRepository
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class AchievementsActivity : AppCompatActivity() {

    private lateinit var btnBack: ImageView

    // Metrics views
    private lateinit var tvStreakTitle: TextView
    private lateinit var tvStreakSubtitle: TextView
    private lateinit var tvBooksReadCount: TextView
    private lateinit var tvHoursReadTotal: TextView
    private lateinit var tvUserLevel: TextView
    private lateinit var tvUserRank: TextView

    // Badge status views
    private lateinit var tvBadge1Status: TextView
    private lateinit var tvBadge2Status: TextView
    private lateinit var tvBadge3Status: TextView
    private lateinit var tvBadge4Status: TextView

    // Bottom Navigation
    private lateinit var navHome: LinearLayout
    private lateinit var navCategories: LinearLayout
    private lateinit var navFavorites: LinearLayout
    private lateinit var navProfile: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_achievements)

        findViewById<View>(R.id.achievementsMain)?.let { mainView ->
            ViewCompat.setOnApplyWindowInsetsListener(mainView) { v, insets ->
                val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
                v.setPadding(systemBars.left, systemBars.top, systemBars.right, 0)
                insets
            }
        }

        initViews()
        setupRealtimeAchievements()
        setupListeners()
    }

    private fun initViews() {
        btnBack = findViewById(R.id.btnBack)

        tvStreakTitle = findViewById(R.id.tvStreakTitle)
        tvStreakSubtitle = findViewById(R.id.tvStreakSubtitle)
        tvBooksReadCount = findViewById(R.id.tvBooksReadCount)
        tvHoursReadTotal = findViewById(R.id.tvHoursReadTotal)
        tvUserLevel = findViewById(R.id.tvUserLevel)
        tvUserRank = findViewById(R.id.tvUserRank)

        tvBadge1Status = findViewById(R.id.tvBadge1Status)
        tvBadge2Status = findViewById(R.id.tvBadge2Status)
        tvBadge3Status = findViewById(R.id.tvBadge3Status)
        tvBadge4Status = findViewById(R.id.tvBadge4Status)

        navHome = findViewById(R.id.navHome)
        navCategories = findViewById(R.id.navCategories)
        navFavorites = findViewById(R.id.navFavorites)
        navProfile = findViewById(R.id.navProfile)
    }

    private fun setupRealtimeAchievements() {
        val uid = FirebaseManager.currentUserId
        if (uid != null) {
            lifecycleScope.launch {
                ReadingFirebaseRepository.getUserReadingHistoryLive(uid).collectLatest { list ->
                    val totalBooksStarted = list.size
                    val completedBooks = list.filter { it.readingProgress >= 95 || it.currentPage >= it.totalPages }
                    val completedCount = completedBooks.size
                    val totalPages = list.sumOf { it.currentPage }

                    tvBooksReadCount.text = "$completedCount"
                    tvHoursReadTotal.text = "$totalPages pgs"

                    val level = 1 + (completedCount / 2)
                    tvUserLevel.text = "Level $level"
                    tvUserRank.text = when {
                        level >= 5 -> "Grand Master"
                        level >= 3 -> "Scholar"
                        level >= 2 -> "Avid Reader"
                        else -> "Beginner"
                    }

                    if (completedCount > 0) {
                        tvStreakTitle.text = "$completedCount Book${if (completedCount > 1) "s" else ""} Completed! 🏆"
                        tvStreakSubtitle.text = "You've read $totalPages pages so far. Keep reading to unlock higher scholar ranks!"
                    } else if (totalBooksStarted > 0) {
                        tvStreakTitle.text = "$totalBooksStarted Book${if (totalBooksStarted > 1) "s" else ""} in Progress! 📖"
                        tvStreakSubtitle.text = "Keep going! Finish your first book to unlock the Book Finisher badge."
                    } else {
                        tvStreakTitle.text = "Start Your Reading Streak! 🔥"
                        tvStreakSubtitle.text = "Open any book and start reading to begin unlocking achievement badges."
                    }

                    // Badge 1: Novice Reader (started 1 book)
                    updateBadgeUI(tvBadge1Status, totalBooksStarted >= 1)

                    // Badge 2: Book Finisher (completed 1 book)
                    updateBadgeUI(tvBadge2Status, completedCount >= 1)

                    // Badge 3: Avid Scholar (completed 3 books)
                    updateBadgeUI(tvBadge3Status, completedCount >= 3)

                    // Badge 4: Page Explorer (read 20+ pages)
                    updateBadgeUI(tvBadge4Status, totalPages >= 20)
                }
            }
        }
    }

    private fun updateBadgeUI(textView: TextView, isUnlocked: Boolean) {
        if (isUnlocked) {
            textView.text = "UNLOCKED"
            textView.setTextColor(Color.parseColor("#10B981"))
        } else {
            textView.text = "LOCKED"
            textView.setTextColor(Color.parseColor("#94A3B8"))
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

        val prefs = getSharedPreferences("UserData", Context.MODE_PRIVATE)
        val isAdmin = prefs.getBoolean("isAdmin", false)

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
}
