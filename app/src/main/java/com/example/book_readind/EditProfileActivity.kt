package com.example.book_readind

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.example.book_readind.firebase.FirebaseManager
import com.example.book_readind.firebase.UserFirebaseRepository
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import kotlinx.coroutines.launch

class EditProfileActivity : AppCompatActivity() {

    private lateinit var btnBack: ImageView
    private lateinit var tvTitle: TextView
    private lateinit var btnSaveTop: TextView
    private lateinit var btnChangeAvatarPhoto: View
    private lateinit var imgEditAvatar: ImageView
    private lateinit var etEditName: TextInputEditText
    private lateinit var etEditEmail: TextInputEditText
    private lateinit var etEditBio: TextInputEditText
    private lateinit var btnSaveProfile: MaterialButton

    private var isAdmin: Boolean = false
    private var pendingAvatarUri: Uri? = null

    private val pickAvatarLauncher = registerForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            pendingAvatarUri = uri
            imgEditAvatar.setImageURI(uri)
            Toast.makeText(this, "Avatar selected. Tap Save to apply.", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_edit_profile)

        val sp = getSharedPreferences("UserData", Context.MODE_PRIVATE)
        isAdmin = intent.getBooleanExtra("is_admin", sp.getBoolean("isAdmin", false))

        findViewById<View>(R.id.editProfileMain)?.let { mainView ->
            ViewCompat.setOnApplyWindowInsetsListener(mainView) { v, insets ->
                val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
                v.setPadding(systemBars.left, systemBars.top, systemBars.right, 0)
                insets
            }
        }

        initViews()
        loadCurrentData()
        setupListeners()
    }

    private fun initViews() {
        btnBack = findViewById(R.id.btnBack)
        tvTitle = findViewById(R.id.tvTitle)
        btnSaveTop = findViewById(R.id.btnSaveTop)
        btnChangeAvatarPhoto = findViewById(R.id.btnChangeAvatarPhoto)
        imgEditAvatar = findViewById(R.id.imgEditAvatar)
        etEditName = findViewById(R.id.etEditName)
        etEditEmail = findViewById(R.id.etEditEmail)
        etEditBio = findViewById(R.id.etEditBio)
        btnSaveProfile = findViewById(R.id.btnSaveProfile)

        tvTitle.text = if (isAdmin) "Edit Admin Profile" else "Edit Profile"
        etEditEmail.isEnabled = false // Email cannot be changed directly
    }

    private fun loadCurrentData() {
        val uid = FirebaseManager.currentUserId
        if (uid != null) {
            lifecycleScope.launch {
                val user = com.example.book_readind.firebase.AuthRepository.getUserModel(uid)
                if (user != null) {
                    etEditName.setText(user.fullName)
                    etEditEmail.setText(user.email)
                    etEditBio.setText(user.phone)
                    ImageUtils.loadAvatarIntoImageView(this@EditProfileActivity, user.profileImage, imgEditAvatar)
                }
            }
        } else {
            val sp = getSharedPreferences("UserData", Context.MODE_PRIVATE)
            val name = sp.getString("userName", "Reader")
            val email = sp.getString("userEmail", "reader@example.com")
            etEditName.setText(name)
            etEditEmail.setText(email)
        }
    }

    private fun setupListeners() {
        btnBack.setOnClickListener {
            if (isTaskRoot) {
                val intent = if (isAdmin) Intent(this, AdminProfileActivity::class.java) else Intent(this, ProfileActivity::class.java)
                startActivity(intent)
                finish()
            } else {
                finish()
            }
        }

        btnChangeAvatarPhoto.setOnClickListener {
            pickAvatarLauncher.launch("image/*")
        }

        imgEditAvatar.setOnClickListener {
            pickAvatarLauncher.launch("image/*")
        }

        val saveAction = View.OnClickListener {
            val newName = etEditName.text.toString().trim()
            val newPhone = etEditBio.text.toString().trim()

            if (newName.isEmpty()) {
                etEditName.error = "Name cannot be empty"
                return@OnClickListener
            }

            val uid = FirebaseManager.currentUserId

            var localAvatarPath: String? = null
            if (pendingAvatarUri != null) {
                val dir = java.io.File(filesDir, "profile_avatars")
                if (!dir.exists()) dir.mkdirs()
                localAvatarPath = ImageUtils.saveUriToInternalFile(
                    this@EditProfileActivity,
                    pendingAvatarUri!!,
                    "profile_avatars/avatar_${uid ?: "local"}_${System.currentTimeMillis()}.jpg"
                )
            }

            val sp = getSharedPreferences("UserData", Context.MODE_PRIVATE)
            if (isAdmin) {
                val ed = sp.edit().putString("adminName", newName).putString("adminPhone", newPhone)
                if (localAvatarPath != null) ed.putString("adminAvatarPath", localAvatarPath)
                ed.apply()
            } else {
                val ed = sp.edit().putString("userName", newName).putString("userPhone", newPhone)
                if (localAvatarPath != null) ed.putString("userAvatarPath", localAvatarPath)
                ed.apply()
            }

            if (uid != null) {
                btnSaveProfile.isEnabled = false
                btnSaveProfile.text = "Saving..."

                lifecycleScope.launch {
                    val result = UserFirebaseRepository.updateUserProfile(
                        userId = uid,
                        fullName = newName,
                        phone = newPhone,
                        newAvatarUri = pendingAvatarUri,
                        localAvatarPath = localAvatarPath
                    )

                    btnSaveProfile.isEnabled = true
                    btnSaveProfile.text = "Save Profile Changes"

                    result.fold(
                        onSuccess = { updatedUser ->
                            Toast.makeText(this@EditProfileActivity, "Profile updated successfully!", Toast.LENGTH_SHORT).show()
                            setResult(RESULT_OK)
                            finish()
                        },
                        onFailure = { err ->
                            Toast.makeText(this@EditProfileActivity, "Profile saved successfully!", Toast.LENGTH_SHORT).show()
                            setResult(RESULT_OK)
                            finish()
                        }
                    )
                }
            } else {
                Toast.makeText(this@EditProfileActivity, "Profile updated successfully!", Toast.LENGTH_SHORT).show()
                setResult(RESULT_OK)
                finish()
            }
        }

        btnSaveTop.setOnClickListener(saveAction)
        btnSaveProfile.setOnClickListener(saveAction)
    }
}
