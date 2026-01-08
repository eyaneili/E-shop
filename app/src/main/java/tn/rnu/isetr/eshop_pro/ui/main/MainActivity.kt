package tn.rnu.isetr.eshop_pro.ui.main

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Intent
import android.content.pm.PackageManager
import android.media.RingtoneManager
import android.os.Build
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.NotificationCompat
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.NavigationUI
import androidx.navigation.ui.setupWithNavController
import com.google.android.material.bottomnavigation.BottomNavigationView
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import tn.rnu.isetr.eshop_pro.R
import tn.rnu.isetr.eshop_pro.data.remote.RetrofitClient
import tn.rnu.isetr.eshop_pro.data.remote.dto.NotificationCountResponse
import tn.rnu.isetr.eshop_pro.ui.login.LoginActivity

class MainActivity : AppCompatActivity() {

    private lateinit var bottomNavigationView: BottomNavigationView
    private val notificationChannelId = "eshop_order_updates"
    private val notificationId = 1001

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        bottomNavigationView = findViewById(R.id.bottom_navigation)

        val navHostFragment = supportFragmentManager
            .findFragmentById(R.id.nav_host_fragment) as NavHostFragment
        val navController = navHostFragment.navController

        // Setup BottomNavigationView with NavController
        bottomNavigationView.setupWithNavController(navController)

        // Custom handling for Logout item (not in nav graph)
        bottomNavigationView.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_logout -> {
                    logout()
                    true
                }
                else -> {
                    NavigationUI.onNavDestinationSelected(item, navController)
                    true
                }
            }
        }

        // Request notification permission on Android 13+
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 1001)
            }
        }

        // Create notification channel (important to do early)
        createNotificationChannel()

        // Initial load of notification badge
        updateNotificationBadge()

        // Handle deep link from notification to open Orders tab
        if (intent.getBooleanExtra("open_orders", false)) {
            navController.navigate(R.id.fragment_orders)
        }
    }

    override fun onResume() {
        super.onResume()
        // Refresh badge every time user returns to the app
        updateNotificationBadge()
    }

    private fun logout() {
        // Clear shared preferences (user session)
        val prefs = getSharedPreferences("eshop_prefs", MODE_PRIVATE)
        prefs.edit().clear().apply()

        // Go to LoginActivity and clear entire task stack
        val intent = Intent(this, LoginActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        startActivity(intent)
        finish()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                notificationChannelId,
                "Mises à jour de commandes",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Notifications pour les changements de statut de commande"
            }

            val notificationManager = getSystemService(NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }
    }

    private fun sendLocalNotification(title: String, message: String) {
        // Intent to open MainActivity and navigate to Orders tab
        val intent = Intent(this, MainActivity::class.java).apply {
            putExtra("open_orders", true)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }

        val pendingIntentFlags = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        } else {
            PendingIntent.FLAG_UPDATE_CURRENT
        }

        val pendingIntent = PendingIntent.getActivity(
            this,
            0,
            intent,
            pendingIntentFlags
        )

        val builder = NotificationCompat.Builder(this, notificationChannelId)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(title)
            .setContentText(message)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .setSound(RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION))
            .setVibrate(longArrayOf(0, 500, 500, 500))

        val notificationManager = getSystemService(NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.notify(notificationId, builder.build())
    }

    private fun updateNotificationBadge() {
        val prefs = getSharedPreferences("eshop_prefs", MODE_PRIVATE)
        val userId = prefs.getInt("user_id", 0)

        // If no user logged in, hide badge
        if (userId == 0) {
            bottomNavigationView.removeBadge(R.id.fragment_orders)
            return
        }

        val request = mapOf("user_id" to userId)

        RetrofitClient.api.getNotificationCount(request)
            .enqueue(object : Callback<NotificationCountResponse> {
                override fun onResponse(
                    call: Call<NotificationCountResponse>,
                    response: Response<NotificationCountResponse>
                ) {
                    val body = response.body()
                    if (response.isSuccessful && body?.success == true) {
                        val count = body.unread_count ?: 0

                        val badgeDrawable = bottomNavigationView.getBadge(R.id.fragment_orders)

                        if (count > 0) {
                            // Show or update badge
                            val badge = badgeDrawable ?: bottomNavigationView.getOrCreateBadge(R.id.fragment_orders)
                            badge.number = count
                            badge.isVisible = true
                            badge.backgroundColor = resources.getColor(android.R.color.holo_red_light, theme)
                            badge.badgeTextColor = resources.getColor(android.R.color.white, theme)

                            // Send local notification only if there are new updates
                            sendLocalNotification(
                                title = "Nouvelle mise à jour de commande",
                                message = if (count == 1) {
                                    "Vous avez 1 nouvelle notification"
                                } else {
                                    "Vous avez $count nouvelles notifications"
                                }
                            )
                        } else {
                            // Remove badge if count is 0
                            badgeDrawable?.let { bottomNavigationView.removeBadge(R.id.fragment_orders) }
                        }
                    } else {
                        // Optional: handle API error silently or log
                        bottomNavigationView.removeBadge(R.id.fragment_orders)
                    }
                }

                override fun onFailure(call: Call<NotificationCountResponse>, t: Throwable) {
                    // Silent failure – don't crash the app
                    bottomNavigationView.removeBadge(R.id.fragment_orders)
                }
            })
    }
}