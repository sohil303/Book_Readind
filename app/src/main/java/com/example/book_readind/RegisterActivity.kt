package com.example.book_readind

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.text.SpannableString
import android.text.Spanned
import android.text.TextPaint
import android.text.method.LinkMovementMethod
import android.text.style.ClickableSpan
import android.text.style.StyleSpan
import android.util.Patterns
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.widget.doOnTextChanged
import androidx.lifecycle.lifecycleScope
import com.example.book_readind.firebase.AuthRepository
import com.google.android.material.button.MaterialButton
import com.google.android.material.imageview.ShapeableImageView
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import kotlinx.coroutines.launch

class RegisterActivity : AppCompatActivity() {

    private lateinit var tilFullName: TextInputLayout
    private lateinit var tilRegEmail: TextInputLayout
    private lateinit var tilMobile: TextInputLayout
    private lateinit var tilRegPassword: TextInputLayout
    private lateinit var tilConfirmPassword: TextInputLayout

    private lateinit var etFullName: TextInputEditText
    private lateinit var etRegEmail: TextInputEditText
    private lateinit var etMobile: TextInputEditText
    private lateinit var etRegPassword: TextInputEditText
    private lateinit var etConfirmPassword: TextInputEditText

    private lateinit var btnRegister: MaterialButton
    private lateinit var tvLoginLink: TextView
    private lateinit var btnBack: ImageView

    private var imgRegisterAvatar: ShapeableImageView? = null
    private var btnSelectAvatar: TextView? = null
    private var selectedAvatarUri: Uri? = null

    private val pickAvatarLauncher = registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        if (uri != null) {
            selectedAvatarUri = uri
            imgRegisterAvatar?.setImageURI(uri)
            btnSelectAvatar?.text = "Change Profile Photo"
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_register)

        // Handle edge-to-edge system bar padding
        findViewById<View>(android.R.id.content)?.let { view ->
            ViewCompat.setOnApplyWindowInsetsListener(view) { v, insets ->
                val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
                v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
                insets
            }
        }

        initViews()
        setupLoginFooterSpan()
        setupTextWatchers()
        setupListeners()
    }

    private fun initViews() {
        btnBack = findViewById(R.id.btnBack)
        tilFullName = findViewById(R.id.tilFullName)
        tilRegEmail = findViewById(R.id.tilRegEmail)
        tilMobile = findViewById(R.id.tilMobile)
        tilRegPassword = findViewById(R.id.tilRegPassword)
        tilConfirmPassword = findViewById(R.id.tilConfirmPassword)

        etFullName = findViewById(R.id.etFullName)
        etRegEmail = findViewById(R.id.etRegEmail)
        etMobile = findViewById(R.id.etMobile)
        etRegPassword = findViewById(R.id.etRegPassword)
        etConfirmPassword = findViewById(R.id.etConfirmPassword)

        btnRegister = findViewById(R.id.btnRegister)
        tvLoginLink = findViewById(R.id.tvLoginLink)

        imgRegisterAvatar = findViewById(R.id.imgRegisterAvatar)
        btnSelectAvatar = findViewById(R.id.btnSelectAvatar)
    }

    private fun setupTextWatchers() {
        etFullName.doOnTextChanged { _, _, _, _ ->
            tilFullName.error = null
            tilFullName.isErrorEnabled = false
        }

        etRegEmail.doOnTextChanged { _, _, _, _ ->
            tilRegEmail.error = null
            tilRegEmail.isErrorEnabled = false
        }

        etMobile.doOnTextChanged { _, _, _, _ ->
            tilMobile.error = null
            tilMobile.isErrorEnabled = false
        }

        etRegPassword.doOnTextChanged { _, _, _, _ ->
            tilRegPassword.error = null
            tilRegPassword.isErrorEnabled = false
        }

        etConfirmPassword.doOnTextChanged { _, _, _, _ ->
            tilConfirmPassword.error = null
            tilConfirmPassword.isErrorEnabled = false
        }
    }

    private fun setupLoginFooterSpan() {
        val fullText = getString(R.string.already_have_account) + getString(R.string.action_login)
        val spannable = SpannableString(fullText)

        val loginWord = getString(R.string.action_login)
        val startIndex = fullText.indexOf(loginWord)
        if (startIndex >= 0) {
            val endIndex = startIndex + loginWord.length

            val clickableSpan = object : ClickableSpan() {
                override fun onClick(widget: View) {
                    navigateToLogin()
                }

                override fun updateDrawState(ds: TextPaint) {
                    super.updateDrawState(ds)
                    ds.isUnderlineText = false
                    ds.color = ContextCompat.getColor(this@RegisterActivity, R.color.primary_blue)
                }
            }

            spannable.setSpan(clickableSpan, startIndex, endIndex, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
            spannable.setSpan(StyleSpan(android.graphics.Typeface.BOLD), startIndex, endIndex, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
        }

        tvLoginLink.text = spannable
        tvLoginLink.movementMethod = LinkMovementMethod.getInstance()
        tvLoginLink.highlightColor = Color.TRANSPARENT
    }

    private fun setupListeners() {
        btnBack.setOnClickListener {
            finish()
        }

        btnSelectAvatar?.setOnClickListener {
            pickAvatarLauncher.launch("image/*")
        }

        imgRegisterAvatar?.setOnClickListener {
            pickAvatarLauncher.launch("image/*")
        }

        btnRegister.setOnClickListener {
            performRegister()
        }
    }

    private fun performRegister() {
        tilFullName.error = null
        tilFullName.isErrorEnabled = false
        tilRegEmail.error = null
        tilRegEmail.isErrorEnabled = false
        tilMobile.error = null
        tilMobile.isErrorEnabled = false
        tilRegPassword.error = null
        tilRegPassword.isErrorEnabled = false
        tilConfirmPassword.error = null
        tilConfirmPassword.isErrorEnabled = false

        val fullName = etFullName.text?.toString()?.trim().orEmpty()
        val email = etRegEmail.text?.toString()?.trim().orEmpty()
        val mobile = etMobile.text?.toString()?.trim().orEmpty()
        val password = etRegPassword.text?.toString()?.trim().orEmpty()
        val confirmPassword = etConfirmPassword.text?.toString()?.trim().orEmpty()

        var isValid = true

        if (fullName.isEmpty()) {
            tilFullName.error = "Please enter your name"
            isValid = false
        }

        if (email.isEmpty()) {
            tilRegEmail.error = "Please enter email"
            isValid = false
        } else if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            tilRegEmail.error = "Email is not valid"
            isValid = false
        }

        if (mobile.isEmpty()) {
            tilMobile.error = "Please enter mobile number"
            isValid = false
        }

        if (password.isEmpty()) {
            tilRegPassword.error = "Please enter password"
            isValid = false
        } else if (password.length < 6) {
            tilRegPassword.error = "Password must be at least 6 characters"
            isValid = false
        }

        if (confirmPassword.isEmpty()) {
            tilConfirmPassword.error = "Please confirm password"
            isValid = false
        } else if (password != confirmPassword) {
            tilConfirmPassword.error = "Passwords do not match"
            isValid = false
        }

        if (!isValid) return

        setLoading(true)

        // Clear previous user's cached profile so new user starts completely fresh
        getSharedPreferences("UserData", Context.MODE_PRIVATE).edit().clear().apply()

        lifecycleScope.launch {
            var localAvatarPath = ""
            if (selectedAvatarUri != null) {
                val dir = java.io.File(filesDir, "profile_avatars")
                if (!dir.exists()) dir.mkdirs()
                localAvatarPath = ImageUtils.saveUriToInternalFile(
                    this@RegisterActivity,
                    selectedAvatarUri!!,
                    "profile_avatars/avatar_${email.trim().lowercase().hashCode()}_${System.currentTimeMillis()}.jpg"
                ) ?: ""
            }

            val result = AuthRepository.register(
                fullName = fullName,
                email = email,
                phone = mobile,
                password = password,
                confirmPassword = confirmPassword,
                profileImageUri = selectedAvatarUri,
                localAvatarPath = localAvatarPath
            )

            setLoading(false)

            result.fold(
                onSuccess = {
                    Toast.makeText(
                        this@RegisterActivity,
                        "Registration Successful! Verification email sent. Please log in.",
                        Toast.LENGTH_LONG
                    ).show()

                    val intent = Intent(this@RegisterActivity, LoginActivity::class.java)
                    intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
                    startActivity(intent)
                    finish()
                },
                onFailure = { error ->
                    val rawMessage = error.localizedMessage ?: "Registration failed."
                    val lower = rawMessage.lowercase()
                    val message = when {
                        lower.contains("already in use") || lower.contains("already registered") ->
                            "Email is already registered. Please log in."
                        lower.contains("badly formatted") || lower.contains("valid email") ->
                            "Email is not valid"
                        lower.contains("weak-password") || lower.contains("6 characters") ->
                            "Password must be at least 6 characters"
                        else -> "Registration failed. Please check your details."
                    }
                    tilRegEmail.error = message
                    Toast.makeText(this@RegisterActivity, message, Toast.LENGTH_SHORT).show()
                }
            )
        }
    }

    private fun setLoading(loading: Boolean) {
        btnRegister.isEnabled = !loading
        btnRegister.text = if (loading) "Creating Account..." else getString(R.string.btn_register)
    }

    private fun navigateToLogin() {
        finish()
    }
}
