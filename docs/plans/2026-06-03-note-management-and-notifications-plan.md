# Note Management and Duplicate Notification Flow Implementation Plan

> **For Claude:** REQUIRED SUB-SKILL: Use superpowers:executing-plans to implement this plan task-by-task.

**Goal:** Enable editing/deleting notes on click in HomeActivity, and resolve duplicate item system and local notifications.

**Architecture:** Update layout, modify adapter click listeners, re-align Retrofit response model, fix SQLite parameter ordering in helper, clean up reflection parsing in detail screen, and hide blank notification subtitles.

**Tech Stack:** Android SDK, Kotlin, SQLite, Retrofit.

---

### Task 1: Update Note Item Layout

**Files:**
- Modify: `d:\Walletnote\app\src\main\res\layout\item_note.xml`

**Step 1: Write changes**
Add `android:id="@+id/tvBuka"` to the "Buka →" `TextView`.

```xml
            <TextView
                android:id="@+id/tvBuka"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:text="Buka →"
                android:textColor="#DA6B00"
                android:textSize="12sp" />
```

**Step 2: Commit**
```bash
git add app/src/main/res/layout/item_note.xml
git commit -m "layout: add tvBuka id to note item layout"
```

---

### Task 2: Implement Click & Dialog Logic in NoteAdapter

**Files:**
- Modify: `d:\Walletnote\app\src\main\java\com\example\walletnotepsas\adapter\NoteAdapter.kt`

**Step 1: Bind tvBuka in ViewHolder**
In `NoteViewHolder`, bind `tvBuka`:
```kotlin
val tvBuka: TextView = itemView.findViewById(R.id.tvBuka)
```

**Step 2: Update Click Listeners**
Replace the duplicate click listeners in `onBindViewHolder` with:
- Click on `holder.tvBuka` triggers navigation to `DetailActivity` (with all extra parameters: ID, Title, Budget, Date).
- Click on `holder.itemView` shows a dialog with Edit and Delete options.

```kotlin
        holder.tvBuka.setOnClickListener {
            val intent = Intent(context, DetailActivity::class.java)
            intent.putExtra("NOTE_ID", note.id)
            intent.putExtra("NOTE_TITLE", note.title)
            intent.putExtra("NOTE_BUDGET", note.budget)
            intent.putExtra("NOTE_DATE", note.date)
            context.startActivity(intent)
        }

        holder.itemView.setOnClickListener {
            val options = arrayOf("Edit Note", "Hapus Note")
            AlertDialog.Builder(context)
                .setTitle("Pilih Aksi")
                .setItems(options) { _, which ->
                    when (which) {
                        0 -> showEditDialog(note, position)
                        1 -> showDeleteDialog(note, position)
                    }
                }
                .show()
        }
```

**Step 3: Commit**
```bash
git add app/src/main/java/com/example/walletnotepsas/adapter/NoteAdapter.kt
git commit -m "feat: implement separate edit/delete dialog and open detail clicks in NoteAdapter"
```

---

### Task 3: Align Duplicate Response Model

**Files:**
- Modify: `d:\Walletnote\app\src\main\java\com\example\walletnotepsas\network\model\CheckDuplicateRequest.kt`

**Step 1: Redefine DuplicateResponse**
Replace the `DuplicateResponse` model class definition with properties that match Laravel's API output:
```kotlin
data class DuplicateResponse(
    val is_duplicate: Boolean,
    val message: String?
)
```

**Step 2: Commit**
```bash
git add app/src/main/java/com/example/walletnotepsas/network/model/CheckDuplicateRequest.kt
git commit -m "network: align DuplicateResponse properties with Laravel response keys"
```

---

### Task 4: Fix SQLite Parameter Ordering in NotificationHelper

**Files:**
- Modify: `d:\Walletnote\app\src\main\java\com\example\walletnotepsas\NotificationHelper.kt`

**Step 1: Update showNotification signature and SQLite call**
- Change `showNotification` signature to accept `tanggal: String`.
- Inside `showNotification`, update the `db.insertNotification` call to pass arguments in the correct order: `(title, message, tanggal, userEmail)`.

```kotlin
    fun showNotification(context: Context, title: String, message: String, tanggal: String, notifId: Int) {
        ...
        try {
            val db = DatabaseHelper(context)
            val userEmail = TokenManager.getUserEmail(context)
            db.insertNotification(title, message, tanggal, userEmail)
        } catch (e: Exception) {
            e.printStackTrace()
        }
        ...
```

**Step 2: Commit**
```bash
git add app/src/main/java/com/example/walletnotepsas/NotificationHelper.kt
git commit -m "fix: correct SQLite parameter order in NotificationHelper"
```

---

### Task 5: Clean Up Duplicate Checks in DetailActivity

**Files:**
- Modify: `d:\Walletnote\app\src\main\java\com\example\walletnotepsas\DetailActivity.kt`

**Step 1: Refactor cekDanKirimNotifikasi**
Remove the reflection logic. Cleanly check `responseBody.is_duplicate`, set the title to `"Kamu sudah membeli $namaItem bulan ini!"`, pass the note date and detail message:
```kotlin
    private fun cekDanKirimNotifikasi(namaItem: String) {
        lifecycleScope.launch {
            try {
                val api = RetrofitClient.getInstance(this@DetailActivity)
                val response = api.checkDuplicate(CheckDuplicateRequest(nama_item = namaItem, note_id = noteId))

                if (response.isSuccessful) {
                    val responseBody = response.body()
                    if (responseBody != null && responseBody.is_duplicate) {
                        val title = "Kamu sudah membeli $namaItem bulan ini!"
                        val message = responseBody.message ?: ""
                        
                        NotificationHelper.showNotification(
                            context = this@DetailActivity,
                            title = title,
                            message = message,
                            tanggal = noteDate.ifEmpty { SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date()) },
                            notifId = namaItem.hashCode()
                        )
                    }
                }
            } catch (_: Exception) {}
        }
    }
```

**Step 2: Commit**
```bash
git add app/src/main/java/com/example/walletnotepsas/DetailActivity.kt
git commit -m "feat: simplify duplicate notification generation and remove reflection code"
```

---

### Task 6: Hide Empty Subtitles in Notification List Adapter

**Files:**
- Modify: `d:\Walletnote\app\src\main\java\com\example\walletnotepsas\adapter\NotificationAdapter.kt`

**Step 1: Update onBindViewHolder**
Set `tvMessage` visibility to `GONE` if the message is blank or null.

```kotlin
        if (item.message.isNullOrBlank()) {
            holder.tvMessage.visibility = View.GONE
        } else {
            holder.tvMessage.visibility = View.VISIBLE
            holder.tvMessage.text = item.message
        }
```

**Step 2: Commit**
```bash
git add app/src/main/java/com/example/walletnotepsas/adapter/NotificationAdapter.kt
git commit -m "ui: hide empty message subtitles in NotificationAdapter list"
```
