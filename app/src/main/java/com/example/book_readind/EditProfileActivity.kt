package com.example.book_readind

import android.content.Context
import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.activity.result.contract.ActivityResultContracts
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText

class EditProfileActivity : AppCompatActivity() {

    private lateinit var btnBack: ImageView
    private lateinit var btnSaveTop: TextView
    private lateinit var btnChangeAvatarPhoto: View
    private lateinit var etEditName: TextInputEditText
    private lateinit var etEditEmail: TextInputEditText
    private lateinit var etEditBio: TextInputEditText
    private lateinit var btnSaveProfile: MaterialButton

    private val pickAvatarLauncher = registerForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri: android.net.Uri? ->
        uri?.let {
            val sp = getSharedPreferences("UserData", Context.MODE_PRIVATE)
            sp.edit().putString("userAvatarUri", it.toString()).apply()
            findViewById<ImageView>(R.id.imgEditAvatar).setImageURI(it)
            Toast.makeText(this, "Profile picture updated", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_edit_profile)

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
        btnSaveTop = findViewById(R.id.btnSaveTop)
        btnChangeAvatarPhoto = findViewById(R.id.btnChangeAvatarPhoto)
        etEditName = findViewById(R.id.etEditName)
        etEditEmail = findViewById(R.id.etEditEmail)
        etEditBio = findViewById(R.id.etEditBio)
        btnSaveProfile = findViewById(R.id.btnSaveProfile)
    }

    private fun loadCurrentData() {
        val sp = getSharedPreferences("UserData", Context.MODE_PRIVATE)
        val name = sp.getString("userName", "John Doe")
        val email = sp.getString("userEmail", "john.doe@example.com")
        val bio = sp.getString("userBio", "Avid reader of science fiction, historical mysteries, and self-improvement classics.")

        etEditName.setText(name)
        etEditEmail.setText(email)
        etEditBio.setText(bio)

        val avatarUriStr = sp.getString("userAvatarUri", null)
        if (!avatarUriStr.isNullOrEmpty()) {
            try {
                findViewById<ImageView>(R.id.imgEditAvatar).setImageURI(android.net.Uri.parse(avatarUriStr))
            } catch (_: Exception) {
                // Ignore parsing errors, keep default image
            }
        }
    }

    private fun setupListeners() {
        btnBack.setOnClickListener {
            finish()
        }

        btnChangeAvatarPhoto.setOnClickListener {
            pickAvatarLauncher.launch("image/*")
        }

        val saveAction = View.OnClickListener {
            val newName = etEditName.text.toString().trim()
            val newEmail = etEditEmail.text.toString().trim()
            val newBio = etEditBio.text.toString().trim()

            if (newName.isEmpty()) {
                etEditName.error = "Name cannot be empty"
                return@OnClickListener
            }

            val sp = getSharedPreferences("UserData", Context.MODE_PRIVATE)
            sp.edit()
                .putString("userName", newName)
                .putString("userEmail", newEmail)
                .putString("userBio", newBio)
                .apply()

            Toast.makeText(this, "Profile saved successfully!", Toast.LENGTH_SHORT).show()
            finish()
        }

        btnSaveTop.setOnClickListener(saveAction)
        btnSaveProfile.setOnClickListener(saveAction)
    }
}
