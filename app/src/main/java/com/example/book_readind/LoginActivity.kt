package com.example.book_readind

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.text.SpannableString
import android.text.Spanned
import android.text.TextPaint
import android.text.method.LinkMovementMethod
import android.text.style.ClickableSpan
import android.text.style.StyleSpan
import android.util.Patterns
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.widget.doOnTextChanged
import androidx.lifecycle.lifecycleScope
import com.example.book_readind.firebase.AuthRepository
import com.example.book_readind.firebase.BookFirebaseRepository
import com.example.book_readind.firebase.CategoryFirebaseRepository
import com.example.book_readind.firebase.FirebaseManager
import com.example.book_readind.models.UserModel
import com.google.android.material.button.MaterialButton
import com.google.android.material.checkbox.MaterialCheckBox
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import kotlinx.coroutines.launch

class LoginActivity : AppCompatActivity() {

    private lateinit var tilEmail: TextInputLayout
    private lateinit var tilPassword: TextInputLayout
    private lateinit var etEmail: TextInputEditText
    private lateinit var etPassword: TextInputEditText
    private lateinit var cbRememberMe: MaterialCheckBox
    private lateinit var btnLogin: MaterialButton
    private lateinit var tvForgotPassword: TextView
    private lateinit var tvRegisterLink: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Check if user is already logged in via Firebase Auth
        if (FirebaseManager.isUserLoggedIn) {
            checkCurrentSessionAndNavigate()
            return
        }

        enableEdgeToEdge()
        setContentView(R.layout.activity_login)

        // Handle edge-to-edge system bar padding
        findViewById<View>(android.R.id.content)?.let { view ->
            ViewCompat.setOnApplyWindowInsetsListener(view) { v, insets ->
                val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
                v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
                insets
            }
        }

        initViews()
        setupRegisterFooterSpan()
        setupTextWatchers()
        setupListeners()
        loadSavedCredentials()
    }

    private fun checkCurrentSessionAndNavigate() {
        val uid = FirebaseManager.currentUserId ?: return
        lifecycleScope.launch {
            val user = AuthRepository.getUserModel(uid)
            if (user != null) {
                if (user.accountStatus.equals("deactivated", ignoreCase = true) ||
                    user.accountStatus.equals("inactive", ignoreCase = true)) {
                    AuthRepository.logout()
                    Toast.makeText(this@LoginActivity, "Account deactivated. Contact Admin.", Toast.LENGTH_LONG).show()
                    enableEdgeToEdge()
                    setContentView(R.layout.activity_login)
                    initViews()
                    setupRegisterFooterSpan()
                    setupTextWatchers()
                    setupListeners()
                    return@launch
                }
                navigateBasedOnRole(user.role)
            } else {
                // Default to user dashboard
                startActivity(Intent(this@LoginActivity, DashboardActivity::class.java))
                finish()
            }
        }
    }

    private fun navigateBasedOnRole(role: String) {
        val sp = getSharedPreferences("UserData", Context.MODE_PRIVATE)
        val isAdmin = role.equals("admin", ignoreCase = true)
        sp.edit().putBoolean("isAdmin", isAdmin).putBoolean("isLoggedIn", true).apply()

        if (isAdmin) {
            val intent = Intent(this, AdminDashboardActivity::class.java)
            startActivity(intent)
        } else {
            val intent = Intent(this, DashboardActivity::class.java)
            startActivity(intent)
        }
        finish()
    }

    private fun initViews() {
        tilEmail = findViewById(R.id.tilEmail)
        tilPassword = findViewById(R.id.tilPassword)
        etEmail = findViewById(R.id.etEmail)
        etPassword = findViewById(R.id.etPassword)
        cbRememberMe = findViewById(R.id.cbRememberMe)
        btnLogin = findViewById(R.id.btnLogin)
        tvForgotPassword = findViewById(R.id.tvForgotPassword)
        tvRegisterLink = findViewById(R.id.tvRegisterLink)
    }

    private fun loadSavedCredentials() {
        val sp = getSharedPreferences("UserSession", Context.MODE_PRIVATE)
        val remember = sp.getBoolean("remember_me", false)
        cbRememberMe.isChecked = remember
        if (remember) {
            val savedEmail = sp.getString("saved_email", "") ?: ""
            if (savedEmail.isNotEmpty()) {
                etEmail.setText(savedEmail)
            }
        }
    }

    private fun setupTextWatchers() {
        etEmail.doOnTextChanged { _, _, _, _ ->
            tilEmail.error = null
            tilEmail.isErrorEnabled = false
        }

        etPassword.doOnTextChanged { _, _, _, _ ->
            tilPassword.error = null
            tilPassword.isErrorEnabled = false
        }
    }

    private fun setupRegisterFooterSpan() {
        val fullText = getString(R.string.dont_have_account) + getString(R.string.action_register)
        val spannable = SpannableString(fullText)

        val registerWord = getString(R.string.action_register)
        val startIndex = fullText.indexOf(registerWord)
        if (startIndex >= 0) {
            val endIndex = startIndex + registerWord.length

            val clickableSpan = object : ClickableSpan() {
                override fun onClick(widget: View) {
                    navigateToRegister()
                }

                override fun updateDrawState(ds: TextPaint) {
                    super.updateDrawState(ds)
                    ds.isUnderlineText = false
                    ds.color = ContextCompat.getColor(this@LoginActivity, R.color.primary_blue)
                }
            }

            spannable.setSpan(clickableSpan, startIndex, endIndex, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
            spannable.setSpan(StyleSpan(android.graphics.Typeface.BOLD), startIndex, endIndex, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
        }

        tvRegisterLink.text = spannable
        tvRegisterLink.movementMethod = LinkMovementMethod.getInstance()
        tvRegisterLink.highlightColor = Color.TRANSPARENT
    }

    private fun setupListeners() {
        tvForgotPassword.setOnClickListener {
            val intent = Intent(this, ForgotPasswordActivity::class.java)
            startActivity(intent)
        }

        btnLogin.setOnClickListener {
            performLogin()
        }
    }

    private fun performLogin() {
        tilEmail.error = null
        tilEmail.isErrorEnabled = false
        tilPassword.error = null
        tilPassword.isErrorEnabled = false

        val email = etEmail.text?.toString()?.trim().orEmpty()
        val password = etPassword.text?.toString()?.trim().orEmpty()

        var isValid = true

        if (email.isEmpty()) {
            tilEmail.error = "Please enter email"
            isValid = false
        } else if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            tilEmail.error = "Email is not valid"
            isValid = false
        }

        if (password.isEmpty()) {
            tilPassword.error = "Please enter password"
            isValid = false
        }

        if (!isValid) return

        // Set Loading state
        setLoading(true)

        lifecycleScope.launch {
            val result = AuthRepository.login(email, password)
            setLoading(false)

            result.fold(
                onSuccess = { user: UserModel ->
                    // Save User Data (clear old user's leftover data first)
                    val spUser = getSharedPreferences("UserData", Context.MODE_PRIVATE)
                    val editor = spUser.edit()
                    editor.clear()
                    editor.putBoolean("isLoggedIn", true)
                    val isAdmin = user.role.equals("admin", ignoreCase = true)
                    editor.putBoolean("isAdmin", isAdmin)
                    editor.putString("userId", user.uid)
                    if (isAdmin) {
                        editor.putString("adminName", user.fullName)
                        editor.putString("adminEmail", user.email)
                        editor.putString("adminAvatarPath", user.profileImage)
                    } else {
                        editor.putString("userName", user.fullName)
                        editor.putString("userEmail", user.email)
                        editor.putString("userAvatarPath", user.profileImage)
                    }
                    editor.apply()

                    // Save Session
                    val sp = getSharedPreferences("UserSession", Context.MODE_PRIVATE)
                    if (cbRememberMe.isChecked) {
                        sp.edit()
                            .putBoolean("remember_me", true)
                            .putString("saved_email", email)
                            .apply()
                    } else {
                        sp.edit().remove("remember_me").remove("saved_email").apply()
                    }

                    Toast.makeText(this@LoginActivity, "Welcome back, ${user.fullName}!", Toast.LENGTH_SHORT).show()
                    navigateBasedOnRole(user.role)
                },
                onFailure = { error ->
                    val rawMessage = error.localizedMessage ?: "Login failed."
                    val lower = rawMessage.lowercase()
                    when {
                        lower.contains("deactivated") -> {
                            tilEmail.error = rawMessage
                            Toast.makeText(this@LoginActivity, rawMessage, Toast.LENGTH_LONG).show()
                        }
                        lower.contains("user-not-found") || lower.contains("no user record") || lower.contains("not registered") || lower.contains("no account") -> {
                            tilEmail.error = "User is not registered"
                            Toast.makeText(this@LoginActivity, "User is not registered", Toast.LENGTH_SHORT).show()
                        }
                        lower.contains("wrong-password") || lower.contains("invalid-credential") || lower.contains("incorrect password") || lower.contains("password is incorrect") -> {
                            tilPassword.error = "Password is incorrect"
                            Toast.makeText(this@LoginActivity, "Password is incorrect", Toast.LENGTH_SHORT).show()
                        }
                        lower.contains("valid email") -> {
                            tilEmail.error = "Email is not valid"
                            Toast.makeText(this@LoginActivity, "Email is not valid", Toast.LENGTH_SHORT).show()
                        }
                        else -> {
                            tilPassword.error = "Password is incorrect"
                            Toast.makeText(this@LoginActivity, "Password is incorrect", Toast.LENGTH_SHORT).show()
                        }
                    }
                }
            )
        }
    }

    private fun setLoading(loading: Boolean) {
        btnLogin.isEnabled = !loading
        btnLogin.text = if (loading) "Authenticating..." else getString(R.string.btn_login)
    }

    private fun navigateToRegister() {
        val intent = Intent(this, RegisterActivity::class.java)
        startActivity(intent)
    }
}
