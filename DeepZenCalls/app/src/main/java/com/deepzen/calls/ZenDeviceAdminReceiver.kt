package com.deepzen.calls

import android.app.admin.DeviceAdminReceiver
import android.content.ComponentName
import android.content.Context

class ZenDeviceAdminReceiver : DeviceAdminReceiver() {
    companion object {
        fun getComponentName(context: Context): ComponentName {
            return ComponentName(context.applicationContext, ZenDeviceAdminReceiver::class.java)
        }
    }
}
