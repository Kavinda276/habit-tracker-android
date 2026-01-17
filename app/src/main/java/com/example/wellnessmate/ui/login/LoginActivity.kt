package com.example.wellnessmate.ui.login

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import com.example.wellnessmate.R
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import com.google.android.material.button.MaterialButton
import com.google.android.material.snackbar.Snackbar
import com.example.wellnessmate.MainActivity
import android.view.View
import android.widget.TextView

class LoginActivity : ComponentActivity() {

    private lateinit var inputNameLayout: TextInputLayout
    private lateinit var inputEmailLayout: TextInputLayout
    private lateinit var inputPasswordLayout: TextInputLayout
    private lateinit var editName: TextInputEditText
    private lateinit var editEmail: TextInputEditText
    private lateinit var editPassword: TextInputEditText
    private lateinit var buttonPrimary: MaterialButton
    private lateinit var textSwitchMode: TextView

    private var isRegisterMode: Boolean = true

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        inputNameLayout = findViewById(R.id.inputNameLayout)
        inputEmailLayout = findViewById(R.id.inputEmailLayout)
        inputPasswordLayout = findViewById(R.id.inputPasswordLayout)
        editName = findViewById(R.id.editName)
        editEmail = findViewById(R.id.editEmail)
        editPassword = findViewById(R.id.editPassword)
        buttonPrimary = findViewById(R.id.buttonPrimary)
        textSwitchMode = findViewById(R.id.textSwitchMode)

        updateUiForMode()

        buttonPrimary.setOnClickListener { onPrimaryClick(it) }
        textSwitchMode.setOnClickListener {
            isRegisterMode = !isRegisterMode
            updateUiForMode()
        }
    }

    private fun updateUiForMode() {
        if (isRegisterMode) {
            inputNameLayout.visibility = View.VISIBLE
            buttonPrimary.text = getString(R.string.login_register)
            textSwitchMode.text = getString(R.string.login_switch_to_login)
        } else {
            inputNameLayout.visibility = View.GONE
            buttonPrimary.text = getString(R.string.login_sign_in)
            textSwitchMode.text = getString(R.string.login_switch_to_register)
        }
    }

    private fun onPrimaryClick(anchor: View) {
        val prefs = getSharedPreferences("wellness_prefs", MODE_PRIVATE)
        val name = editName.text?.toString()?.trim().orEmpty()
        val email = editEmail.text?.toString()?.trim().orEmpty()
        val password = editPassword.text?.toString()?.trim().orEmpty()

        if (isRegisterMode) {
            if (name.isEmpty() || email.isEmpty() || password.isEmpty()) {
                Snackbar.make(anchor, R.string.login_error_fill_all, Snackbar.LENGTH_SHORT).show()
                return
            }
            prefs.edit()
                .putString("user_name", name)
                .putString("user_email", email)
                .putString("user_password", password)
                .putBoolean("logged_in", true)
                .apply()
            goToMain()
        } else {
            val savedEmail = prefs.getString("user_email", null)
            val savedPassword = prefs.getString("user_password", null)
            if (email == savedEmail && password == savedPassword) {
                prefs.edit().putBoolean("logged_in", true).apply()
                goToMain()
            } else {
                Snackbar.make(anchor, R.string.login_error_invalid, Snackbar.LENGTH_SHORT).show()
            }
        }
    }

    private fun goToMain() {
        startActivity(Intent(this, MainActivity::class.java))
        finish()
    }
}



