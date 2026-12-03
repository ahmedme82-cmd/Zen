package com.deepzen.calls

import android.app.admin.DevicePolicyManager
import android.content.Context
import android.os.Build
import android.os.UserManager

object LockManager {

    fun isDeviceOwner(context: Context): Boolean {
        val dpm = context.getSystemService(Context.DEVICE_POLICY_SERVICE) as DevicePolicyManager
        return dpm.isDeviceOwnerApp(context.packageName)
    }

    fun applyLockPolicies(context: Context) {
        if (!isDeviceOwner(context)) return
        val dpm = context.getSystemService(Context.DEVICE_POLICY_SERVICE) as DevicePolicyManager
        val admin = ZenDeviceAdminReceiver.getComponentName(context)

        val allowedPackages = DialerHelper.getAllowedLockTaskPackages(context)
        dpm.setLockTaskPackages(admin, allowedPackages)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            dpm.setLockTaskFeatures(admin, DevicePolicyManager.LOCK_TASK_FEATURE_NONE)
        }

        dpm.addUserRestriction(admin, UserManager.DISALLOW_CONFIG_DATE_TIME)
        dpm.addUserRestriction(admin, UserManager.DISALLOW_SAFE_BOOT)
        dpm.setUninstallBlocked(admin, context.packageName, true)
    }

    fun clearLockPolicies(context: Context) {
        ZenPrefs.clearSession(context)
        if (!isDeviceOwner(context)) return
        val dpm = context.getSystemService(Context.DEVICE_POLICY_SERVICE) as DevicePolicyManager
        val admin = ZenDeviceAdminReceiver.getComponentName(context)

        dpm.clearUserRestriction(admin, UserManager.DISALLOW_CONFIG_DATE_TIME)
        dpm.clearUserRestriction(admin, UserManager.DISALLOW_SAFE_BOOT)
        dpm.setUninstallBlocked(admin, context.packageName, false)
    }
}
