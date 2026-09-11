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
import com.google.android.material.button.MaterialButton
import com.google.android.material.checkbox.MaterialCheckBox
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout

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

        // Check if user is already logged in
        val sharedPreferences = getSharedPreferences("UserData", Context.MODE_PRIVATE)
        val isLoggedIn = sharedPreferences.getBoolean("isLoggedIn", false)
        if (isLoggedIn) {
            val intent = Intent(this, DashboardActivity::class.java)
            startActivity(intent)
            finish()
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

    private fun setupTextWatchers() {
        // Clear errors automatically when user types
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
            Toast.makeText(this, getString(R.string.toast_forgot_password), Toast.LENGTH_SHORT).show()
        }

        btnLogin.setOnClickListener {
            performLogin()
        }
    }

    private fun performLogin() {
        // Clear previous errors
        tilEmail.error = null
        tilEmail.isErrorEnabled = false
        tilPassword.error = null
        tilPassword.isErrorEnabled = false

        val email = etEmail.text?.toString()?.trim().orEmpty()
        val password = etPassword.text?.toString()?.trim().orEmpty()

        var isValid = true

        // Individual field validations
        if (email.isEmpty()) {
            tilEmail.error = "Email is required"
            isValid = false
        } else if (!email.equals("admin", ignoreCase = true) && !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            tilEmail.error = "Enter a valid email address"
            isValid = false
        }

        if (password.isEmpty()) {
            tilPassword.error = "Password is required"
            isValid = false
        }

        if (!isValid) {
            return
        }

        // Check for Admin Credentials
        val isAdmin = (email.equals("admin", ignoreCase = true) ||
                       email.equals("admin@book.com", ignoreCase = true) ||
                       email.equals("admin@gmail.com", ignoreCase = true) ||
                       email.equals("admin@admin.com", ignoreCase = true) ||
                       email.contains("admin", ignoreCase = true)) &&
                      (password == "admin" || password == "admin123" || password == "123456")

        if (isAdmin) {
            val intent = Intent(this, AdminDashboardActivity::class.java)
            startActivity(intent)
            Toast.makeText(this, "Welcome to BookAdmin Dashboard!", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        // Credentials matching from SharedPreferences
        val sharedPreferences = getSharedPreferences("UserData", Context.MODE_PRIVATE)
        val storedEmail = sharedPreferences.getString("userEmail", "")?.trim().orEmpty()
        val storedPassword = sharedPreferences.getString("userPassword", "")?.trim().orEmpty()

        if (storedEmail.isEmpty()) {
            tilEmail.error = "Email is not registered"
            return
        }

        if (!email.equals(storedEmail, ignoreCase = true)) {
            tilEmail.error = "Email does not match"
            return
        }

        if (password != storedPassword) {
            tilPassword.error = "Password does not match"
            return
        }

        // Save login status
        sharedPreferences.edit()
            .putBoolean("isLoggedIn", true)
            .apply()

        // Redirect to DashboardActivity
        val intent = Intent(this, DashboardActivity::class.java)
        startActivity(intent)
        finish()
    }

    private fun navigateToRegister() {
        val intent = Intent(this, RegisterActivity::class.java)
        startActivity(intent)
    }
}
