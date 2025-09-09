package com.lithika.lexevistaresort

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.*
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class booking_room : AppCompatActivity() {

    private lateinit var dbHelper: RoomDatabaseHelp
    private lateinit var listView: ListView
    private lateinit var spinner: Spinner
    private lateinit var username: String
    private lateinit var adapter: ArrayAdapter<String>

    private var roomList = listOf<RoomModel>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.booking_room)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        dbHelper = RoomDatabaseHelp(this)
        listView = findViewById(R.id.availableRoomsListView)
        spinner = findViewById(R.id.roomTypeSpinner)

        // Fetch username from login (passed via Intent)
        username = intent.getStringExtra("username") ?: "Guest"

        // Setup spinner for filtering
        val types = arrayOf("All", "Ocean View Suite", "Deluxe Room")
        spinner.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, types)

        spinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                loadRooms()
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }

        listView.setOnItemClickListener { _, _, position, _ ->
            val selectedRoom = roomList[position]
            dbHelper.bookRoom(selectedRoom.id, username)
            Toast.makeText(this, "Room Booked Successfully!", Toast.LENGTH_SHORT).show()
            loadRooms()
        }

        loadRooms()
    }

    override fun onBackPressed() {
        super.onBackPressed()
        // Navigate back to the Home activity, passing the username
        val intent = Intent(this, home::class.java)
        intent.putExtra("username", username)
        startActivity(intent)
        finish() // Finish cancel_room activity to remove it from the back stack
    }

    private fun loadRooms() {
        val selectedType = spinner.selectedItem.toString()
        roomList = dbHelper.getAvailableRooms(if (selectedType == "All") null else selectedType)

        val roomNames = roomList.map { room ->
            "${room.name}\n${room.description}\nPrice: \$${room.price}"
        }

        adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, roomNames)
        listView.adapter = adapter
    }
}

