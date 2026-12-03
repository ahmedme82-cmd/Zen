package com.deepzen.calls

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.telecom.TelecomManager
import android.widget.Toast

object DialerHelper {

    private val CANDIDATE_DIALER_PACKAGES = listOf(
        "com.google.android.dialer",
        "com.oplus.dialer",
        "com.coloros.dialer",
        "com.android.dialer",
        "com.android.incallui",
        "com.android.server.telecom",
        "com.android.phone"
    )

    fun getAllowedLockTaskPackages(context: Context): Array<String> {
        val pm = context.packageManager
        val telecom = context.getSystemService(Context.TELECOM_SERVICE) as? TelecomManager
        val allowed = linkedSetOf<String>()

        allowed.add(context.packageName)

        telecom?.defaultDialerPackage?.let { defaultPkg ->
            if (isPackageInstalled(pm, defaultPkg)) {
                allowed.add(defaultPkg)
            }
        }

        for (pkg in CANDIDATE_DIALER_PACKAGES) {
            if (isPackageInstalled(pm, pkg)) {
                allowed.add(pkg)
            }
        }

        return allowed.toTypedArray()
    }

    fun openDialer(context: Context) {
        val pm = context.packageManager
        val telecom = context.getSystemService(Context.TELECOM_SERVICE) as? TelecomManager
        val defaultPkg = telecom?.defaultDialerPackage

        val launchIntent = defaultPkg?.let { pm.getLaunchIntentForPackage(it) }
            ?: Intent(Intent.ACTION_DIAL)

        launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        try {
            context.startActivity(launchIntent)
        } catch (e: Exception) {
            try {
                val fallback = Intent(Intent.ACTION_DIAL).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(fallback)
            } catch (_: Exception) {
                Toast.makeText(context, "Unable to open Phone app", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun isPackageInstalled(pm: PackageManager, packageName: String): Boolean {
        return try {
            pm.getPackageInfo(packageName, 0)
            true
        } catch (_: PackageManager.NameNotFoundException) {
            false
        }
    }
}
