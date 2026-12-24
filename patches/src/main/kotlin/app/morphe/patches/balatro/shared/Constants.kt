package app.morphe.patches.balatro.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

internal object Constants {
    const val PACKAGE_NAME = "com.playstack.balatro.android"

    val COMPATIBILITY_BALATRO = Compatibility(
        name = "Balatro",
        packageName = PACKAGE_NAME,
        apkFileType = ApkFileType.APK,
        appIconColor = 0xC0392B,
        targets = listOf(
            AppTarget(version = "1.9", isExperimental = true),
            AppTarget(version = "1.8", isExperimental = true)
        )
    )
}
