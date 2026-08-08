package com.kwas.sysinfo.ui

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast

object ExpertActions {

    fun launchRadioInfo(context: Context) {
        try {
            val intent = Intent(Intent.ACTION_MAIN)
            intent.setClassName("com.android.settings", "com.android.settings.RadioInfo")
            context.startActivity(intent)
        } catch (e: Exception) {
            try {
                // Fallback for some devices
                val intent = Intent("android.intent.action.MAIN")
                intent.setClassName("com.android.settings", "com.android.settings.Settings\$RadioInfoActivity")
                context.startActivity(intent)
            } catch (e2: Exception) {
                Toast.makeText(context, "Hidden Radio menu not accessible on this device.", Toast.LENGTH_SHORT).show()
            }
        }
    }

    fun launchDevOptions(context: Context) {
        try {
            context.startActivity(Intent(android.provider.Settings.ACTION_APPLICATION_DEVELOPMENT_SETTINGS))
        } catch (e: Exception) {
            Toast.makeText(context, "Developer options not found.", Toast.LENGTH_SHORT).show()
        }
    }

    fun launchUsageStats(context: Context) {
        try {
            val intent = Intent(android.provider.Settings.ACTION_USAGE_ACCESS_SETTINGS)
            context.startActivity(intent)
        } catch (e: Exception) {
            Toast.makeText(context, "Usage stats menu not accessible.", Toast.LENGTH_SHORT).show()
        }
    }
}
