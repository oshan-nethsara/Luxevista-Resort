package com.lithika.lexevistaresort

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.*
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class cancel_room : AppCompatActivity() {

    private lateinit var dbHelper: RoomDatabaseHelp
    private lateinit var listView: ListView
    private lateinit var username: String
    private lateinit var adapter: ArrayAdapter<String>

    private var bookedRoomList = listOf<RoomModel>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.cancel_room)

        // Retrieve username from Intent
        username = intent.getStringExtra("username") ?: "Guest"  // Default to "Guest" if no username is passed
        Log.d("cancel_room", "Received username: $username")

        dbHelper = RoomDatabaseHelp(this)
        listView = findViewById(R.id.bookedRoomsListView)

        // Handle item click to cancel booking
        listView.setOnItemClickListener { _, _, position, _ ->
            val selectedRoom = bookedRoomList[position]
            // Check if the current user is the one who booked this room
            if (selectedRoom.bookedBy == username) {
                dbHelper.cancelBooking(selectedRoom.id, username)
                Toast.makeText(this, "Booking Cancelled Successfully!", Toast.LENGTH_SHORT).show()
                loadBookedRooms() // Refresh the list after cancellation
            } else {
                Toast.makeText(this, "You can only cancel your own booking.", Toast.LENGTH_SHORT).show()
            }
        }

        loadBookedRooms()  // Load rooms for the user
    }

    override fun onBackPressed() {
        super.onBackPressed()
        // Navigate back to the Home activity, passing the username
        val intent = Intent(this, home::class.java)
        intent.putExtra("username", username) // Pass username to home activity
        startActivity(intent)
        finish() // Finish cancel_room activity to remove it from the back stack
    }

    private fun loadBookedRooms() {
        // Fetch the rooms booked by the current user
        bookedRoomList = dbHelper.getUserBookedRooms(username)

        // Log the rooms to see if they're fetched correctly
        Log.d("cancel_room", "Fetched booked rooms: ${bookedRoomList.size}")

        if (bookedRoomList.isEmpty()) {
            Toast.makeText(this, "No rooms found", Toast.LENGTH_SHORT).show()
        }

        // Map the rooms into a list of room details to show in the ListView
        val roomNames = bookedRoomList.map { room ->
            "${room.name}\n${room.description}\nPrice: \$${room.price}"
        }

        // Set the adapter to display the rooms
        adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, roomNames)
        listView.adapter = adapter
    }
}



