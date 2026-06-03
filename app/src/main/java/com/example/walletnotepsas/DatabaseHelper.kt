package com.example.walletnotepsas

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.example.walletnotepsas.model.Note
import com.example.walletnotepsas.model.ItemBelanja
import com.example.walletnotepsas.model.NotifikasiItem

class DatabaseHelper(context: Context) : SQLiteOpenHelper(context, "walletDB", null, 2) {

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL("""
            CREATE TABLE notes (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                title TEXT,
                date TEXT,
                budget REAL
            )
        """)
        db.execSQL("""
            CREATE TABLE items (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                note_id INTEGER,
                nama TEXT,
                qty INTEGER,
                harga REAL,
                FOREIGN KEY(note_id) REFERENCES notes(id)
            )
        """)
        db.execSQL("""
            CREATE TABLE notifications (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                title TEXT,
                message TEXT,
                tanggal TEXT,
                is_read INTEGER DEFAULT 0,
                user_email TEXT
            )
        """)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS notes")
        db.execSQL("DROP TABLE IF EXISTS items")
        db.execSQL("DROP TABLE IF EXISTS notifications")
        onCreate(db)
    }

    fun insertNote(title: String, date: String, budget: Double): Long {
        val db = writableDatabase
        val values = ContentValues().apply {
            put("title", title)
            put("date", date)
            put("budget", budget)
        }
        return db.insert("notes", null, values)
    }

    fun getAllNotes(): ArrayList<Note> {
        val list = ArrayList<Note>()
        val db = readableDatabase
        val cursor = db.rawQuery("SELECT * FROM notes ORDER BY id DESC", null)
        while (cursor.moveToNext()) {
            list.add(Note(
                id = cursor.getInt(0),
                title = cursor.getString(1),
                date = cursor.getString(2),
                budget = cursor.getDouble(3)
            ))
        }
        cursor.close()
        return list
    }

    fun getNoteById(id: Int): Note? {
        val db = readableDatabase
        val cursor = db.rawQuery("SELECT * FROM notes WHERE id=?", arrayOf(id.toString()))
        return if (cursor.moveToFirst()) {
            val note = Note(
                id = cursor.getInt(0),
                title = cursor.getString(1),
                date = cursor.getString(2),
                budget = cursor.getDouble(3)
            )
            cursor.close()
            note
        } else {
            cursor.close()
            null
        }
    }

    fun updateNote(id: Int, title: String, budget: Double) {
        val db = writableDatabase
        val values = ContentValues().apply {
            put("title", title)
            put("budget", budget)
        }
        db.update("notes", values, "id=?", arrayOf(id.toString()))
    }

    fun deleteNote(id: Int) {
        val db = writableDatabase
        db.delete("items", "note_id=?", arrayOf(id.toString()))
        db.delete("notes", "id=?", arrayOf(id.toString()))
    }

    fun insertItem(noteId: Int, nama: String, qty: Int, harga: Double) {
        val db = writableDatabase
        val values = ContentValues().apply {
            put("note_id", noteId)
            put("nama", nama)
            put("qty", qty)
            put("harga", harga)
        }
        db.insert("items", null, values)
    }

    fun getItemsByNote(noteId: Int): ArrayList<ItemBelanja> {
        val list = ArrayList<ItemBelanja>()
        val db = readableDatabase
        val cursor = db.rawQuery("SELECT * FROM items WHERE note_id=?", arrayOf(noteId.toString()))
        while (cursor.moveToNext()) {
            list.add(ItemBelanja(
                id = cursor.getInt(0),
                noteId = cursor.getInt(1),
                nama = cursor.getString(2),
                qty = cursor.getInt(3),
                harga = cursor.getDouble(4)
            ))
        }
        cursor.close()
        return list
    }

    fun getTotalByNote(noteId: Int): Double {
        val db = readableDatabase
        val cursor = db.rawQuery(
            "SELECT SUM(qty * harga) FROM items WHERE note_id=?",
            arrayOf(noteId.toString())
        )
        val total = if (cursor.moveToFirst()) cursor.getDouble(0) else 0.0
        cursor.close()
        return total
    }

    fun updateItem(id: Int, nama: String, qty: Int, harga: Double) {
        val db = writableDatabase
        val values = ContentValues().apply {
            put("nama", nama)
            put("qty", qty)
            put("harga", harga)
        }
        db.update("items", values, "id=?", arrayOf(id.toString()))
    }

    fun deleteItem(id: Int) {
        val db = writableDatabase
        db.delete("items", "id=?", arrayOf(id.toString()))
    }

    fun checkItemBerulang(namaItem: String, noteIdSekarang: Int): List<String> {
        val db = readableDatabase
        val hasilNote = mutableListOf<String>()

        val cursorNote = db.rawQuery(
            "SELECT date FROM notes WHERE id=?",
            arrayOf(noteIdSekarang.toString())
        )

        var bulanTahunSekarang = ""
        if (cursorNote.moveToFirst()) {
            val dateStr = cursorNote.getString(0)
            val parts = dateStr.split(" ")
            if (parts.size >= 3) {
                bulanTahunSekarang = "${parts[1]} ${parts[2]}"
            }
        }
        cursorNote.close()

        if (bulanTahunSekarang.isEmpty()) return hasilNote

        val cursorNotes = db.rawQuery(
            "SELECT id, title, date FROM notes WHERE id != ?",
            arrayOf(noteIdSekarang.toString())
        )

        while (cursorNotes.moveToNext()) {
            val otherId = cursorNotes.getInt(0)
            val otherTitle = cursorNotes.getString(1)
            val otherDate = cursorNotes.getString(2)

            val parts = otherDate.split(" ")
            if (parts.size >= 3) {
                val bulanTahunLain = "${parts[1]} ${parts[2]}"
                if (bulanTahunLain == bulanTahunSekarang) {
                    val cursorItem = db.rawQuery(
                        "SELECT COUNT(*) FROM items WHERE note_id=? AND LOWER(nama)=LOWER(?)",
                        arrayOf(otherId.toString(), namaItem)
                    )
                    if (cursorItem.moveToFirst() && cursorItem.getInt(0) > 0) {
                        hasilNote.add(otherTitle)
                    }
                    cursorItem.close()
                }
            }
        }
        cursorNotes.close()

        return hasilNote
    }

    fun insertNotification(title: String, message: String, tanggal: String, userEmail: String) {
        val db = writableDatabase
        val values = ContentValues().apply {
            put("title", title)
            put("message", message)
            put("tanggal", tanggal)
            put("is_read", 0)
            put("user_email", userEmail)
        }
        db.insert("notifications", null, values)
    }

    fun getAllNotifications(userEmail: String): ArrayList<NotifikasiItem> {
        val list = ArrayList<NotifikasiItem>()
        val db = readableDatabase
        val cursor = db.rawQuery(
            "SELECT * FROM notifications WHERE user_email=? ORDER BY id DESC",
            arrayOf(userEmail)
        )
        while (cursor.moveToNext()) {
            list.add(NotifikasiItem(
                id = cursor.getInt(0),
                title = cursor.getString(1),
                message = cursor.getString(2),
                tanggal = cursor.getString(3),
                isRead = cursor.getInt(4) == 1
            ))
        }
        cursor.close()
        return list
    }

    fun markAllAsRead(userEmail: String) {
        val db = writableDatabase
        val values = ContentValues().apply { put("is_read", 1) }
        db.update("notifications", values, "user_email=?", arrayOf(userEmail))
    }

    fun deleteAllNotifications(userEmail: String) {
        writableDatabase.delete("notifications", "user_email=?", arrayOf(userEmail))
    }
}