# Premium Dialogs and Friendly Notifications Implementation Plan

> **For Claude:** REQUIRED SUB-SKILL: Use superpowers:executing-plans to implement this plan task-by-task.

**Goal:** Refine the Note Options UI using a modern Bottom Sheet and custom-styled dialogs, and update notification copywriting to be clear and user-friendly (using note titles instead of database IDs).

**Architecture:** 
1. **Design System & Drawables**: Create rounded background drawables matching the app's palette (Orange `#DA6B00`, Light Gray `#EDEDED`, White background, Rounded corner radius `12dp` - `16dp`).
2. **Bottom Sheet & Dialog UI**: 
   - `dialog_note_options.xml` (Bottom Sheet for Edit/Delete choice).
   - `dialog_edit_note.xml` (Custom dialog for editing note details).
   - `dialog_delete_note.xml` (Custom dialog for note deletion confirmation).
3. **Backend API Realignment**: Update Laravel `checkDuplicate` logic to retrieve and return matching notes' actual names/titles instead of database IDs.
4. **Android Copywriting updates**: Redefine friendly notifications text in `DetailActivity.kt`.

**Tech Stack:** Android SDK (Kotlin), Laravel (PHP), Material Components.

---

### Task 1: Create Custom UI Drawables

**Files:**
- Create: `app/src/main/res/drawable/dialog_bg.xml`
- Create: `app/src/main/res/drawable/btn_orange_bg.xml`
- Create: `app/src/main/res/drawable/btn_red_bg.xml`
- Create: `app/src/main/res/drawable/btn_gray_bg.xml`
- Create: `app/src/main/res/drawable/edittext_border_bg.xml`

**Step 1: Write `dialog_bg.xml` (White Card with 16dp rounded corners)**
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android">
    <solid android:color="#FFFFFF" />
    <corners android:radius="16dp" />
</shape>
```

**Step 2: Write `btn_orange_bg.xml` (Save/Primary Button background)**
```xml
<?xml version="1.0" encoding="utf-8"?>
<ripple xmlns:android="http://schemas.android.com/apk/res/android"
    android:color="#FFB74D">
    <item>
        <shape>
            <solid android:color="#DA6B00" />
            <corners android:radius="10dp" />
        </shape>
    </item>
</ripple>
```

**Step 3: Write `btn_red_bg.xml` (Delete Button background)**
```xml
<?xml version="1.0" encoding="utf-8"?>
<ripple xmlns:android="http://schemas.android.com/apk/res/android"
    android:color="#EF4444">
    <item>
        <shape>
            <solid android:color="#DC2626" />
            <corners android:radius="10dp" />
        </shape>
    </item>
</ripple>
```

**Step 4: Write `btn_gray_bg.xml` (Cancel Button background)**
```xml
<?xml version="1.0" encoding="utf-8"?>
<ripple xmlns:android="http://schemas.android.com/apk/res/android"
    android:color="#E5E7EB">
    <item>
        <shape>
            <solid android:color="#EDEDED" />
            <corners android:radius="10dp" />
        </shape>
    </item>
</ripple>
```

**Step 5: Write `edittext_border_bg.xml` (EditText boundary outline)**
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android">
    <solid android:color="#F9F9F9" />
    <stroke android:width="1dp" android:color="#EDEDED" />
    <corners android:radius="10dp" />
</shape>
```

---

### Task 2: Design Custom Layouts for Dialogs and Bottom Sheet

**Files:**
- Create: `app/src/main/res/layout/dialog_note_options.xml`
- Create: `app/src/main/res/layout/dialog_edit_note.xml`
- Create: `app/src/main/res/layout/dialog_delete_note.xml`

**Step 1: Write `dialog_note_options.xml` (Bottom Sheet Layout)**
```xml
<?xml version="1.0" encoding="utf-8"?>
<LinearLayout xmlns:android="http://schemas.android.com/apk/res/android"
    android:layout_width="match_parent"
    android:layout_height="wrap_content"
    android:orientation="vertical"
    android:background="@drawable/dialog_bg"
    android:padding="20dp">

    <!-- Top drag handle -->
    <View
        android:layout_width="40dp"
        android:layout_height="4dp"
        android:layout_gravity="center_horizontal"
        android:background="#D1D5DB"
        android:layout_marginBottom="16dp" />

    <TextView
        android:id="@+id/tvSheetTitle"
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:text="Pilihan Catatan"
        android:textColor="#111111"
        android:textSize="16sp"
        android:textStyle="bold"
        android:layout_marginBottom="20dp" />

    <!-- Edit Option -->
    <LinearLayout
        android:id="@+id/btnOptEdit"
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:orientation="horizontal"
        android:gravity="center_vertical"
        android:paddingVertical="12dp"
        android:clickable="true"
        android:focusable="true"
        android:background="?attr/selectableItemBackground">

        <TextView
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:text="✏️"
            android:textSize="18sp"
            android:layout_marginEnd="16dp" />

        <TextView
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:text="Edit Judul &amp; Budget"
            android:textColor="#111111"
            android:textSize="14sp" />
    </LinearLayout>

    <!-- Delete Option -->
    <LinearLayout
        android:id="@+id/btnOptDelete"
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:orientation="horizontal"
        android:gravity="center_vertical"
        android:paddingVertical="12dp"
        android:clickable="true"
        android:focusable="true"
        android:background="?attr/selectableItemBackground">

        <TextView
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:text="🗑️"
            android:textSize="18sp"
            android:layout_marginEnd="16dp" />

        <TextView
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:text="Hapus Catatan"
            android:textColor="#DC2626"
            android:textSize="14sp" />
    </LinearLayout>

</LinearLayout>
```

**Step 2: Write `dialog_edit_note.xml` (Edit Dialog Custom View)**
```xml
<?xml version="1.0" encoding="utf-8"?>
<LinearLayout xmlns:android="http://schemas.android.com/apk/res/android"
    android:layout_width="match_parent"
    android:layout_height="wrap_content"
    android:orientation="vertical"
    android:padding="24dp">

    <TextView
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:text="Ubah Catatan"
        android:textColor="#111111"
        android:textSize="18sp"
        android:textStyle="bold"
        android:layout_marginBottom="20dp" />

    <TextView
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:text="Nama Catatan"
        android:textColor="#4B5563"
        android:textSize="12sp"
        android:layout_marginBottom="6dp" />

    <EditText
        android:id="@+id/etEditJudul"
        android:layout_width="match_parent"
        android:layout_height="48dp"
        android:background="@drawable/edittext_border_bg"
        android:paddingHorizontal="14dp"
        android:hint="Nama note"
        android:textColor="#111111"
        android:textSize="14sp"
        android:layout_marginBottom="16dp"
        android:singleLine="true" />

    <TextView
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:text="Budget (Rp)"
        android:textColor="#4B5563"
        android:textSize="12sp"
        android:layout_marginBottom="6dp" />

    <EditText
        android:id="@+id/etEditBudget"
        android:layout_width="match_parent"
        android:layout_height="48dp"
        android:background="@drawable/edittext_border_bg"
        android:paddingHorizontal="14dp"
        android:hint="Budget (Rp)"
        android:textColor="#111111"
        android:textSize="14sp"
        android:inputType="number"
        android:layout_marginBottom="24dp"
        android:singleLine="true" />

    <LinearLayout
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:orientation="horizontal"
        android:gravity="end">

        <Button
            android:id="@+id/btnEditBatal"
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:text="Batal"
            android:textColor="#4B5563"
            android:background="@drawable/btn_gray_bg"
            android:layout_marginEnd="12dp"
            android:textAllCaps="false" />

        <Button
            android:id="@+id/btnEditSimpan"
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:text="Simpan"
            android:textColor="#FFFFFF"
            android:background="@drawable/btn_orange_bg"
            android:textAllCaps="false" />
    </LinearLayout>

</LinearLayout>
```

**Step 3: Write `dialog_delete_note.xml` (Delete Dialog Custom View)**
```xml
<?xml version="1.0" encoding="utf-8"?>
<LinearLayout xmlns:android="http://schemas.android.com/apk/res/android"
    android:layout_width="match_parent"
    android:layout_height="wrap_content"
    android:orientation="vertical"
    android:padding="24dp">

    <TextView
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:text="Hapus Catatan?"
        android:textColor="#111111"
        android:textSize="18sp"
        android:textStyle="bold"
        android:layout_marginBottom="12dp" />

    <TextView
        android:id="@+id/tvDeleteMessage"
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:textColor="#4B5563"
        android:textSize="14sp"
        android:lineSpacingMultiplier="1.2"
        android:layout_marginBottom="24dp" />

    <LinearLayout
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:orientation="horizontal"
        android:gravity="end">

        <Button
            android:id="@+id/btnDeleteBatal"
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:text="Batal"
            android:textColor="#4B5563"
            android:background="@drawable/btn_gray_bg"
            android:layout_marginEnd="12dp"
            android:textAllCaps="false" />

        <Button
            android:id="@+id/btnDeleteHapus"
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:text="Hapus"
            android:textColor="#FFFFFF"
            android:background="@drawable/btn_red_bg"
            android:textAllCaps="false" />
    </LinearLayout>

</LinearLayout>
```

---

### Task 3: Implement Bottom Sheet & Custom Dialog Logic in NoteAdapter

**Files:**
- Modify: `app/src/main/java/com/example/walletnotepsas/adapter/NoteAdapter.kt`

**Step 1: Replace click triggers and dialog builders**
In `NoteAdapter.kt`, replace the `holder.itemView.setOnClickListener` to trigger a `BottomSheetDialog`:
```kotlin
        holder.itemView.setOnClickListener {
            val bottomSheet = com.google.android.material.bottomsheet.BottomSheetDialog(context)
            val sheetView = LayoutInflater.from(context).inflate(R.layout.dialog_note_options, null)
            sheetView.findViewById<TextView>(R.id.tvSheetTitle).text = note.title
            
            sheetView.findViewById<View>(R.id.btnOptEdit).setOnClickListener {
                bottomSheet.dismiss()
                showEditDialog(note, position)
            }
            
            sheetView.findViewById<View>(R.id.btnOptDelete).setOnClickListener {
                bottomSheet.dismiss()
                showDeleteDialog(note, position)
            }
            
            bottomSheet.setContentView(sheetView)
            bottomSheet.show()
        }
```

**Step 2: Update showEditDialog implementation**
Inflate `dialog_edit_note.xml` in an `AlertDialog` using a custom styled view wrapper:
```kotlin
    private fun showEditDialog(note: NoteData, position: Int) {
        val dialogView = LayoutInflater.from(context).inflate(R.layout.dialog_edit_note, null)
        val etNama = dialogView.findViewById<EditText>(R.id.etEditJudul).apply { setText(note.title) }
        val etBudget = dialogView.findViewById<EditText>(R.id.etEditBudget).apply { setText(note.budget.toInt().toString()) }
        
        val dialog = AlertDialog.Builder(context)
            .setView(dialogView)
            .create()
            
        // Make background transparent so dialog rounded corners show correctly
        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)

        dialogView.findViewById<android.widget.Button>(R.id.btnEditBatal).setOnClickListener { dialog.dismiss() }
        dialogView.findViewById<android.widget.Button>(R.id.btnEditSimpan).setOnClickListener {
            val judulBaru = etNama.text.toString().trim()
            val budgetBaru = etBudget.text.toString().toDoubleOrNull() ?: note.budget
            if (judulBaru.isNotEmpty()) {
                (context as? LifecycleOwner)?.lifecycleScope?.launch {
                    try {
                        val api = RetrofitClient.getInstance(context)
                        val response = api.updateNote(
                            note.id,
                            NoteRequest(title = judulBaru, date = note.date ?: "-", budget = budgetBaru)
                        )
                        if (response.isSuccessful) {
                            onDataChanged()
                            Toast.makeText(context, "Note diperbarui", Toast.LENGTH_SHORT).show()
                            dialog.dismiss()
                        } else {
                            Toast.makeText(context, "Gagal: ${response.code()}", Toast.LENGTH_SHORT).show()
                        }
                    } catch (e: Exception) {
                        Toast.makeText(context, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
                    }
                }
            } else {
                Toast.makeText(context, "Judul tidak boleh kosong", Toast.LENGTH_SHORT).show()
            }
        }
        
        dialog.show()
    }
```

**Step 3: Update showDeleteDialog implementation**
Inflate `dialog_delete_note.xml` in an `AlertDialog` with custom style:
```kotlin
    private fun showDeleteDialog(note: NoteData, position: Int) {
        val dialogView = LayoutInflater.from(context).inflate(R.layout.dialog_delete_note, null)
        dialogView.findViewById<TextView>(R.id.tvDeleteMessage).text = 
            "Apakah Anda yakin ingin menghapus catatan '${note.title}'? Semua daftar belanjaan di dalamnya juga akan terhapus."
            
        val dialog = AlertDialog.Builder(context)
            .setView(dialogView)
            .create()
            
        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)

        dialogView.findViewById<android.widget.Button>(R.id.btnDeleteBatal).setOnClickListener { dialog.dismiss() }
        dialogView.findViewById<android.widget.Button>(R.id.btnDeleteHapus).setOnClickListener {
            (context as? LifecycleOwner)?.lifecycleScope?.launch {
                try {
                    val api = RetrofitClient.getInstance(context)
                    val response = api.deleteNote(note.id)
                    if (response.isSuccessful) {
                        noteList.removeAt(position)
                        notifyItemRemoved(position)
                        onDataChanged()
                        Toast.makeText(context, "Note berhasil dihapus", Toast.LENGTH_SHORT).show()
                        dialog.dismiss()
                    }
                } catch (e: Exception) {
                    Toast.makeText(context, "Gagal hapus: ${e.message}", Toast.LENGTH_SHORT).show()
                }
            }
        }
        
        dialog.show()
    }
```

---

### Task 4: Improve Duplicate Checker Backend (Laravel API)

**Files:**
- Modify: `walletnote-api/app/Http/Controllers/ShoppingItemController.php`

**Step 1: Retrieve and return note names instead of IDs**
Modify `checkDuplicate` query to select `notes.title as note_title` and map the names into the response message:
```php
<<<<
        $allItems = \App\Models\ShoppingItem::where('shopping_items.user_id', Auth::id())
            ->where('shopping_items.note_id', '!=', $currentNoteId)
            ->where('shopping_items.nama_item', 'LIKE', $namaItem)
            ->join('notes', 'shopping_items.note_id', '=', 'notes.id')
            ->select('shopping_items.*', 'notes.date as note_date')
            ->get();
            
        $duplicateNotes = [];
        foreach ($allItems as $item) {
            list($m, $y) = $parseMonthYear($item->note_date);
            if ($m === $currentMonth && $y === $currentYear) {
                $duplicateNotes[] = $item->note_id;
            }
        }

        if (!empty($duplicateNotes)) {
            $uniqueDuplicateNotes = array_unique($duplicateNotes);
            $noteList = implode(', ', array_map(function($id) {
                return "note #" . $id;
            }, $uniqueDuplicateNotes));

            return response()->json([
                'is_duplicate' => true,
                'message' => "'{$namaItem}' juga ada di: {$noteList}"
            ]);
        }
====
        $allItems = \App\Models\ShoppingItem::where('shopping_items.user_id', Auth::id())
            ->where('shopping_items.note_id', '!=', $currentNoteId)
            ->where('shopping_items.nama_item', 'LIKE', $namaItem)
            ->join('notes', 'shopping_items.note_id', '=', 'notes.id')
            ->select('shopping_items.*', 'notes.date as note_date', 'notes.title as note_title')
            ->get();
            
        $duplicateNoteTitles = [];
        foreach ($allItems as $item) {
            list($m, $y) = $parseMonthYear($item->note_date);
            if ($m === $currentMonth && $y === $currentYear) {
                $duplicateNoteTitles[] = $item->note_title;
            }
        }

        if (!empty($duplicateNoteTitles)) {
            $uniqueDuplicateTitles = array_unique($duplicateNoteTitles);
            $noteList = implode(', ', array_map(function($title) {
                return '"' . $title . '"';
            }, $uniqueDuplicateTitles));

            return response()->json([
                'is_duplicate' => true,
                'message' => "Item '{$namaItem}' ini sebelumnya sudah kamu catat di catatan: {$noteList}."
            ]);
        }
>>>>
```

---

### Task 5: Refine Notification Layout & Custom Title Text in Android

**Files:**
- Modify: `app/src/main/java/com/example/walletnotepsas/DetailActivity.kt`

**Step 1: Set friendly notification system parameters**
- System / Local title: `"Pembelian Berulang Terdeteksi 🛒"`
- System / Local message: The user-friendly text generated by Laravel (containing actual note titles).

```kotlin
                    if (responseBody != null && responseBody.is_duplicate) {
                        val title = "Pembelian Berulang Terdeteksi 🛒"
                        val message = responseBody.message ?: ""
                        val tanggal = if (noteDate == "-" || noteDate.isBlank()) {
                            java.text.SimpleDateFormat("dd MMM yyyy", java.util.Locale.getDefault()).format(java.util.Date())
                        } else {
                            noteDate
                        }

                        NotificationHelper.showNotification(
                            context = this@DetailActivity,
                            title = title,
                            message = message,
                            tanggal = tanggal,
                            notifId = namaItem.hashCode()
                        )
                    }
```
