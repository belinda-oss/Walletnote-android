package com.example.walletnotepsas

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.example.walletnotepsas.network.TokenManager

object NotificationHelper {

    private const val CHANNEL_ID = "walletnote_channel"
    private const val CHANNEL_NAME = "WalletNote Notifikasi"

    fun createChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                CHANNEL_NAME,
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Notifikasi pembelian item berulang"
            }
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE)
                    as NotificationManager
            manager.createNotificationChannel(channel)
        }
    }

    fun showNotification(context: Context, title: String, message: String, tanggal: String, notifId: Int) {
        // Cek permission Android 13+
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (context.checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS)
                != android.content.pm.PackageManager.PERMISSION_GRANTED) {
                return
            }
        }

        // ====================================================================
        // PROSES OTOMATIS: Simpan notifikasi ke SQLite lokal saat pop-up muncul
        // ====================================================================
        try {
            val db = DatabaseHelper(context)
            val userEmail = TokenManager.getUserEmail(context)

            db.insertNotification(title, message, tanggal, userEmail)
        } catch (e: Exception) {
            e.printStackTrace()
        }
        // ====================================================================

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(title)
            .setContentText(message)
            .setStyle(NotificationCompat.BigTextStyle().bigText(message))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .build()

        NotificationManagerCompat.from(context).notify(notifId, notification)
    }
}