package com.lithika.lexevistaresort

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import android.util.Log
import android.widget.Toast

class RoomDatabaseHelp(context: Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_NAME = "RoomDatabase.db"
        private const val DATABASE_VERSION = 1

        private const val TABLE_ROOMS = "rooms"
        private const val COLUMN_ID = "_id"
        private const val COLUMN_NAME = "name"
        private const val COLUMN_TYPE = "type"
        private const val COLUMN_DESCRIPTION = "description"
        private const val COLUMN_PRICE = "price"
        private const val COLUMN_IS_BOOKED = "isBooked"
        private const val COLUMN_BOOKED_BY = "bookedBy"
    }

    // Use context directly instead of appContext
    private val appContext = context

    override fun onCreate(db: SQLiteDatabase) {
        val createTable = ("CREATE TABLE $TABLE_ROOMS (" +
                "$COLUMN_ID INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "$COLUMN_NAME TEXT, " +
                "$COLUMN_TYPE TEXT, " +
                "$COLUMN_DESCRIPTION TEXT, " +
                "$COLUMN_PRICE REAL, " +
                "$COLUMN_IS_BOOKED INTEGER DEFAULT 0, " +
                "$COLUMN_BOOKED_BY TEXT)")

        db.execSQL(createTable)

        // Insert sample rooms (You may want to add other types or handle this in your app differently)
        for (i in 1..10) {
            insertRoom(db, "Ocean View Suite $i", "Ocean View Suite", "Luxury suite with ocean view", 250.0)
            insertRoom(db, "Deluxe Room $i", "Deluxe Room", "Comfortable deluxe room", 150.0)
        }
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_ROOMS")
        onCreate(db)
    }

    private fun insertRoom(db: SQLiteDatabase, name: String, type: String, description: String, price: Double) {
        val values = ContentValues().apply {
            put(COLUMN_NAME, name)
            put(COLUMN_TYPE, type)
            put(COLUMN_DESCRIPTION, description)
            put(COLUMN_PRICE, price)
            put(COLUMN_IS_BOOKED, 0) // Initially not booked
            put(COLUMN_BOOKED_BY, "") // No user has booked it yet
        }
        db.insert(TABLE_ROOMS, null, values)
    }

    // Fetch available rooms (not booked)
    fun getAvailableRooms(type: String? = null): List<RoomModel> {
        val roomList = mutableListOf<RoomModel>()
        val db = readableDatabase
        val selection = if (type == null || type == "All") "isBooked = 0" else "type = ? AND isBooked = 0"
        val args = if (type == null || type == "All") null else arrayOf(type)
        val cursor = db.query(TABLE_ROOMS, null, selection, args, null, null, null)

        if (cursor.moveToFirst()) {
            do {
                val bookedBy = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_BOOKED_BY))
                // Handle the case where "bookedBy" is empty or null, assigning a default value
                val room = RoomModel(
                    id = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID)),
                    name = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_NAME)),
                    type = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TYPE)),
                    description = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DESCRIPTION)),
                    price = cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_PRICE)),
                    isBooked = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_IS_BOOKED)) == 1,
                    bookedBy = if (bookedBy.isNotEmpty()) bookedBy else "Not Booked" // Safely handle empty bookedBy field
                )
                roomList.add(room)
            } while (cursor.moveToNext())
        }
        cursor.close()
        return roomList
    }


    // Book a room for a user
    fun bookRoom(roomId: Int, username: String) {
        val db = writableDatabase

        // Make sure the room is marked as booked
        val values = ContentValues().apply {
            put(COLUMN_IS_BOOKED, 1) // Mark room as booked
            put(COLUMN_BOOKED_BY, username) // Store the username of the person who booked it
        }

        // Update the room's booking information
        db.update(TABLE_ROOMS, values, "$COLUMN_ID = ?", arrayOf(roomId.toString()))
    }



    // Fetch rooms booked by a specific user
    fun getUserBookedRooms(username: String): List<RoomModel> {
        val roomList = mutableListOf<RoomModel>()
        val db = readableDatabase
        val cursor = db.query(
            TABLE_ROOMS,
            null,
            "$COLUMN_BOOKED_BY = ?",  // Ensure we filter by bookedBy username
            arrayOf(username), // Pass the username parameter
            null,
            null,
            null
        )

        if (cursor.moveToFirst()) {
            do {
                val bookedBy = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_BOOKED_BY))
                val room = RoomModel(
                    id = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID)),
                    name = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_NAME)),
                    type = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TYPE)),
                    description = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DESCRIPTION)),
                    price = cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_PRICE)),
                    isBooked = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_IS_BOOKED)) == 1,
                    bookedBy = if (bookedBy.isNotEmpty()) bookedBy else "Not Booked"
                )
                roomList.add(room)
            } while (cursor.moveToNext())
        }
        cursor.close()
        return roomList
    }

    // Cancel a user's booking
    fun cancelBooking(roomId: Int, username: String) {
        val db = writableDatabase

        // Query the room to check if the current user booked it
        val cursor = db.query(
            TABLE_ROOMS,
            arrayOf(COLUMN_BOOKED_BY), // Only need the bookedBy field
            "$COLUMN_ID = ?",
            arrayOf(roomId.toString()),
            null,
            null,
            null
        )

        if (cursor.moveToFirst()) {
            val bookedBy = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_BOOKED_BY))

            // Check if the current user is the one who booked the room
            if (bookedBy == username) {
                // If the current user booked the room, allow cancellation
                val values = ContentValues().apply {
                    put(COLUMN_IS_BOOKED, 0) // Mark as not booked
                    put(COLUMN_BOOKED_BY, "") // Clear the bookedBy field
                }
                db.update(TABLE_ROOMS, values, "$COLUMN_ID=?", arrayOf(roomId.toString()))
                Toast.makeText(appContext, "Booking Cancelled Successfully!", Toast.LENGTH_SHORT).show()
            } else {
                // If the current user did not book the room, show an error message
                Toast.makeText(appContext, "You cannot cancel another user's booking.", Toast.LENGTH_SHORT).show()
            }
        }

        cursor.close()
    }

}



data class RoomModel(
    val id: Int,
    val name: String,
    val type: String,
    val description: String,
    val price: Double,
    val isBooked: Boolean,
    val bookedBy: String // Representing the user who booked the room
)


