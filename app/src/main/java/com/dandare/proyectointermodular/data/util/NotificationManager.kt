package com.dandare.proyectointermodular.data.util

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import com.dandare.proyectointermodular.MainActivity
import com.dandare.proyectointermodular.R
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Gestor de notificaciones locales de la aplicación.
 *
 * Crea el canal de notificaciones requerido por Android 8.0+ y proporciona
 * un método simplificado para mostrar notificaciones estándar al usuario.
 * Las notificaciones al pulsarse abren la [MainActivity].
 *
 * @param context Contexto de aplicación.
 *
 * @author Daniel González Molina
 */
@Singleton
class AppNotificationManager @Inject constructor(
    private val context: Context
) {
    private val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
    private val channelId = "gamevault_notifications"

    init {
        createNotificationChannel()
    }

    /**
     * Crea el canal de notificaciones de GameVault en dispositivos Android O (API 26) o superior.
     * En versiones anteriores no es necesario y la llamada no tiene efecto.
     */
    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val name = "GameVault Notifications"
            val descriptionText = "Notifications for invitations and friend requests"
            val importance = NotificationManager.IMPORTANCE_DEFAULT
            val channel = NotificationChannel(channelId, name, importance).apply {
                description = descriptionText
            }
            notificationManager.createNotificationChannel(channel)
        }
    }

    /**
     * Muestra una notificación estándar en la barra de estado del dispositivo.
     *
     * @param title Título de la notificación.
     * @param message Cuerpo del mensaje de la notificación.
     */
    fun showNotification(title: String, message: String) {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val pendingIntent = PendingIntent.getActivity(
            context, 0, intent,
            PendingIntent.FLAG_IMMUTABLE
        )

        val builder = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(android.R.drawable.ic_dialog_info) // Fallback icon
            .setContentTitle(title)
            .setContentText(message)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)

        notificationManager.notify(System.currentTimeMillis().toInt(), builder.build())
    }
}
