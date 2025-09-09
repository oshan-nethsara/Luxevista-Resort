package com.lithika.lexevistaresort

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import androidx.appcompat.app.AppCompatActivity

class SignUp : AppCompatActivity() {

    private lateinit var username: EditText
    private lateinit var email: EditText
    private lateinit var password: EditText
    private lateinit var signupButton: Button
    private lateinit var goBackButton: Button
    private lateinit var myDB: DatabaseHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_sign_up)

        // Connect XML to Kotlin code
        username = findViewById(R.id.username)
        email = findViewById(R.id.email)
        password = findViewById(R.id.password)
        signupButton = findViewById(R.id.signupButton)  // Main SignUp button
        goBackButton = findViewById(R.id.signupButton2) // "Go Back" button

        // Initialize database helper
        myDB = DatabaseHelper(this)

        signupButton.setOnClickListener {
            val user = username.text.toString().trim()
            val mail = email.text.toString().trim()
            val pass = password.text.toString().trim()

            // Save user data into database
            myDB.addUser(user, mail, pass)

            // Clear fields after saving
            username.text.clear()
            email.text.clear()
            password.text.clear()
        }

        goBackButton.setOnClickListener {
            val intent = Intent(this, MainActivity::class.java)
            startActivity(intent)
            finish()
        }
    }
}
