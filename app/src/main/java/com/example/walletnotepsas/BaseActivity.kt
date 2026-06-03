package com.example.walletnotepsas

import android.content.SharedPreferences
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.PorterDuff
import android.graphics.PorterDuffXfermode
import android.graphics.RectF
import android.net.Uri
import android.provider.MediaStore
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

open class BaseActivity : AppCompatActivity() {

    fun applyBottomNavInset(bottomNavId: Int) {
        val bottomNav = findViewById<CardView>(bottomNavId)
        if (bottomNav != null) {
            ViewCompat.setOnApplyWindowInsetsListener(bottomNav) { view, insets ->
                val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
                view.setPadding(0, 0, 0, systemBars.bottom)
                insets
            }
        }
    }

    fun loadProfilTop(prefs: SharedPreferences) {
        val email = com.example.walletnotepsas.network.TokenManager.getUserEmail(this)
        val nama = prefs.getString("nama_" + email, prefs.getString("nama", "L")) ?: "L"
        val fotoUriStr = prefs.getString("foto_uri_" + email, prefs.getString("foto_uri", null))

        val ivTop = findViewById<ImageView>(R.id.ivProfileTop) ?: findViewById<ImageView>(R.id.ivProfileIcon)
        val tvInisialTop = findViewById<TextView>(R.id.tvInisialTop)

        if (tvInisialTop != null) {
            tvInisialTop.text = nama.firstOrNull()?.uppercaseChar()?.toString() ?: "L"
        }

        if (ivTop != null) {
            if (fotoUriStr != null) {
                try {
                    val uri = Uri.parse(fotoUriStr)
                    val bitmap = if (uri.scheme == "file") {
                        BitmapFactory.decodeFile(uri.path)
                    } else {
                        MediaStore.Images.Media.getBitmap(contentResolver, uri)
                    }
                    if (bitmap != null) {
                        val size = bitmap.width.coerceAtMost(bitmap.height)
                        val x = (bitmap.width - size) / 2
                        val y = (bitmap.height - size) / 2
                        val cropped = Bitmap.createBitmap(bitmap, x, y, size, size)
                        val output = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
                        val canvas = Canvas(output)
                        val paint = Paint().apply {
                            isAntiAlias = true
                        }
                        val rect = RectF(0f, 0f, size.toFloat(), size.toFloat())
                        canvas.drawOval(rect, paint)
                        paint.xfermode = PorterDuffXfermode(PorterDuff.Mode.SRC_IN)
                        canvas.drawBitmap(cropped, 0f, 0f, paint)

                        ivTop.setImageBitmap(output)
                        ivTop.visibility = View.VISIBLE
                        tvInisialTop?.visibility = View.GONE
                    } else {
                        ivTop.visibility = View.GONE
                        tvInisialTop?.visibility = View.VISIBLE
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                    ivTop.visibility = View.GONE
                    tvInisialTop?.visibility = View.VISIBLE
                }
            } else {
                ivTop.visibility = View.GONE
                tvInisialTop?.visibility = View.VISIBLE
            }
        }
    }
}