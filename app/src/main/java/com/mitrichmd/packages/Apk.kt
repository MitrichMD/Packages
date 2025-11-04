package com.mitrichmd.packages

import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.graphics.drawable.Drawable
import java.io.FileInputStream
import java.security.MessageDigest

data class Apk(
    val appLabel: String,
    val packageName: String,
    val versionName: String?,
    val filePath: String?,
    val sha256Hex: String? = null,
    val launchIntent: Intent? = null,
    val icon: Drawable? = null
)

fun mapToApkList(apps: List<ApplicationInfo>, packageManager: PackageManager): List<Apk> {
    return apps.map { app ->
        val packageInfo = try {
            packageManager.getPackageInfo(app.packageName, 0)
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
        Apk(
            appLabel = app.loadLabel(packageManager).toString(),
            packageName = app.packageName,
            versionName = packageInfo?.versionName,
            filePath = app.sourceDir,
            launchIntent = packageManager.getLaunchIntentForPackage(app.packageName),
            icon = app.loadIcon(packageManager)
        )
    }
}

fun calculateFileSha256(filePath: String): String {
    val digest = MessageDigest.getInstance("SHA-256")
    val inputStream = FileInputStream(filePath)
    val buffer = ByteArray(8192)

    var bytesRead = inputStream.read(buffer)
    while (bytesRead != -1) {
        digest.update(buffer, 0, bytesRead)
        bytesRead = inputStream.read(buffer)
    }
    inputStream.close()

    val hashBytes = digest.digest()
    return hashBytes.joinToString("") { "%02x".format(it) }
}