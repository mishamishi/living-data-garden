package com.example.livingdatagarden.ui

import android.Manifest
import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.LocalContext
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.livingdatagarden.model.FlowerStage
import com.example.livingdatagarden.model.StageChange

private const val CHANNEL_ID = "garden_stage_changes"

object GardenNotifications {

    // Android 8+ needs a channel before showing any notification
    fun createChannel(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val channel = NotificationChannel(
            CHANNEL_ID,
            "Garden updates",
            NotificationManager.IMPORTANCE_HIGH
        ).apply { description = "Tells you when a flower changes stage" }
        context.getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
    }

    fun hasPermission(context: Context): Boolean =
        Build.VERSION.SDK_INT < 33 ||
                ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
                PackageManager.PERMISSION_GRANTED

    // One notification per change. The id is per flower, so a new change replaces the old one
    @SuppressLint("MissingPermission")   // the permission is checked right below
    fun show(context: Context, change: StageChange) {
        if (!hasPermission(context)) return

        val flower = change.flower   // "air", "water" or "energy"
        val topic = when (flower) {
            "air" -> "Air quality"
            "water" -> "Water use"
            "energy" -> "Energy use"
            else -> flower
        }
        val (title, text) = when (change.to) {
            FlowerStage.BLOOM ->
                "The $flower flower bloomed again" to "$topic is back to healthy levels."
            FlowerStage.STRESSED ->
                if (change.worsened) ("The $flower flower is stressed" to "$topic is getting worse.")
                else ("The $flower flower is recovering" to "$topic is improving.")
            FlowerStage.WILTED ->
                "The $flower flower wilted" to "$topic reached a critical level."
        }

        // Tapping it opens the app
        val openApp = context.packageManager.getLaunchIntentForPackage(context.packageName)
        val pending = openApp?.let {
            PendingIntent.getActivity(context, 0, it, PendingIntent.FLAG_IMMUTABLE)
        }

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_info)   // swap for your own white icon later
            .setContentTitle(title)
            .setContentText(text)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(pending)
            .setAutoCancel(true)
            .build()

        NotificationManagerCompat.from(context).notify(flower.hashCode(), notification)
    }
}

/**
 * Put this once, next to where the GardenViewModel is created.
 * It creates the channel, asks for permission (Android 13+) and shows a notification
 * every time the ViewModel reports that a flower changed stage.
 */
@Composable
fun StageChangeNotifications(vm: GardenViewModel) {
    val context = LocalContext.current
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { /* if denied, show() just does nothing */ }

    LaunchedEffect(Unit) {
        GardenNotifications.createChannel(context)
        if (!GardenNotifications.hasPermission(context)) {
            permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
        vm.stageChanges.collect { change -> GardenNotifications.show(context, change) }
    }
}