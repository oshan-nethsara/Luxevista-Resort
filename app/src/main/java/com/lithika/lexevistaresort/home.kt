package com.lithika.lexevistaresort

import android.annotation.SuppressLint
import android.content.Intent
import android.database.sqlite.SQLiteDatabase
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView

class home : AppCompatActivity() {

    private lateinit var databaseHelper: DatabaseHelper
    private lateinit var db: SQLiteDatabase

    private lateinit var usernameTextView: TextView
    private lateinit var emailTextView: TextView
    private lateinit var bookRoomButton: Button
    private lateinit var cancelBookingButton: Button
    private lateinit var homebackbutton: Button
    private lateinit var spa: Button
    private lateinit var contact: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_home)

        usernameTextView = findViewById(R.id.usernameTextView)
        emailTextView = findViewById(R.id.emailTextView)
        bookRoomButton = findViewById(R.id.bookRoomButton)
        cancelBookingButton = findViewById(R.id.cancelBookingButton)
        homebackbutton = findViewById(R.id.homeback)
        spa = findViewById(R.id.spadetails)
        contact = findViewById(R.id.getintouch)

        databaseHelper = DatabaseHelper(this)
        db = databaseHelper.readableDatabase

        val username = intent.getStringExtra("username") // coming from loginpage

        if (username != null) {
            val cursor = db.query(
                "users",
                arrayOf("username", "email"),
                "username = ?",
                arrayOf(username),
                null,
                null,
                null
            )

            if (cursor.moveToFirst()) {
                val fetchedUsername = cursor.getString(cursor.getColumnIndexOrThrow("username"))
                val fetchedEmail = cursor.getString(cursor.getColumnIndexOrThrow("email"))

                usernameTextView.text = "Welcome, $fetchedUsername!"
                emailTextView.text = "Email: $fetchedEmail"
            }
            cursor.close()
        }

        // Book Room Button
        bookRoomButton.setOnClickListener {
            val intent = Intent(this, booking_room::class.java)
            intent.putExtra("username", username) // Pass username
            startActivity(intent)
        }

        cancelBookingButton.setOnClickListener {
            val intent = Intent(this, cancel_room::class.java)
            intent.putExtra("username", username) // Pass username
            startActivity(intent)
        }


        homebackbutton.setOnClickListener {
            val intent = Intent(this, loginpage::class.java)
            startActivity(intent)
        }

        spa.setOnClickListener {
            val intent = Intent(this, spadetails::class.java)
            intent.putExtra("username", username) // Pass username
            startActivity(intent)
        }

        contact.setOnClickListener {
            val intent = Intent(this, contactus::class.java)
            intent.putExtra("username", username) // Pass username
            startActivity(intent)
        }

    }
}

