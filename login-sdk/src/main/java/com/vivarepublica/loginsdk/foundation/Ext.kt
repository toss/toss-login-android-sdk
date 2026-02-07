package com.vivarepublica.loginsdk.foundation

import android.content.Context
import android.content.pm.PackageManager
import android.os.Build

internal fun packageName(context: Context): String = context.packageName

internal fun appVersion(context: Context): String {
    val packageManager = context.packageManager
    return runCatching {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            packageManager.getPackageInfo(packageName(context), PackageManager.PackageInfoFlags.of(0)).versionName.orEmpty()
        } else {
            @Suppress("DEPRECATION")
            packageManager.getPackageInfo(packageName(context), 0).versionName.orEmpty()
        }
    }.getOrDefault("")
}

internal fun isTossInstalled(context: Context): Boolean {
    val packageManager = context.packageManager
    return try {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            packageManager.getPackageInfo(Constants.TOSS_PACKAGE_NAME, PackageManager.PackageInfoFlags.of(0))
        } else {
            @Suppress("DEPRECATION")
            packageManager.getPackageInfo(Constants.TOSS_PACKAGE_NAME, 0)
        }
        true
    } catch (_: PackageManager.NameNotFoundException) {
        false
    }
}
