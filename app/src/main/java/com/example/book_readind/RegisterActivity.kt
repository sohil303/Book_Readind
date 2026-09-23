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
import android.widget.ImageView
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.widget.doOnTextChanged
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout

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
    }

    private fun setupTextWatchers() {
        // Clear errors automatically when user types or corrects fields
        etFullName.doOnTextChanged { _, _, _, _ ->
            tilFullName.error = null
            tilFullName.isErrorEnabled = false
        }

        etRegEmail.doOnTextChanged { _, _, _, _ ->
            tilRegEmail.error = null
            tilRegEmail.isErrorEnabled = false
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

        btnRegister.setOnClickListener {
            performRegister()
        }
    }

    private fun performRegister() {
        // Clear previous errors
        tilFullName.error = null
        tilFullName.isErrorEnabled = false
        tilRegEmail.error = null
        tilRegEmail.isErrorEnabled = false
        tilRegPassword.error = null
        tilRegPassword.isErrorEnabled = false
        tilConfirmPassword.error = null
        tilConfirmPassword.isErrorEnabled = false

        val fullName = etFullName.text?.toString()?.trim().orEmpty()
        val email = etRegEmail.text?.toString()?.trim().orEmpty()
        val password = etRegPassword.text?.toString()?.trim().orEmpty()
        val confirmPassword = etConfirmPassword.text?.toString()?.trim().orEmpty()

        var isValid = true

        // Validate Name
        if (fullName.isEmpty()) {
            tilFullName.error = "Name is required"
            isValid = false
        }

        // Validate Email
        if (email.isEmpty()) {
            tilRegEmail.error = "Email is required"
            isValid = false
        } else if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            tilRegEmail.error = "Enter a valid email address"
            isValid = false
        }

        // Validate Password
        if (password.isEmpty()) {
            tilRegPassword.error = "Password is required"
            isValid = false
        }

        // Validate Confirm Password
        if (confirmPassword.isEmpty()) {
            tilConfirmPassword.error = "Confirm password is required"
            isValid = false
        } else if (password != confirmPassword) {
            tilConfirmPassword.error = "Passwords do not match"
            isValid = false
        }

        if (!isValid) {
            return
        }

        // Save User Data in SharedPreferences
        val sharedPreferences = getSharedPreferences("UserData", Context.MODE_PRIVATE)
        sharedPreferences.edit()
            .putString("userName", fullName)
            .putString("userEmail", email)
            .putString("userPassword", password)
            .putBoolean("isLoggedIn", false) // Ensure user is not logged in automatically
            .apply()

        android.widget.Toast.makeText(this, "Registration Successful! Please login.", android.widget.Toast.LENGTH_SHORT).show()

        // Redirect to Login Activity
        val intent = Intent(this, LoginActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
        startActivity(intent)
        finish()
    }

    private fun navigateToLogin() {
        finish()
    }
}
