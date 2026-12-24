/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */

package app.morphe.patches.balatro.misc.gms

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.replaceStrings
import app.morphe.patcher.patch.resourceXml
import app.morphe.patcher.string
import app.morphe.patches.balatro.shared.Constants.COMPATIBILITY_BALATRO
import app.morphe.patches.balatro.shared.Constants.PACKAGE_NAME
import app.morphe.patches.shared.misc.gms.GMS_CORE_VENDOR_GROUP_ID
import com.android.tools.smali.dexlib2.AccessFlags

private const val GMS = "com.google.android.gms"
private const val MORPHE_GMS = "$GMS_CORE_VENDOR_GROUP_ID.android.gms"

private object PlayServicesAvailabilityFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    parameters = listOf("Landroid/content/Context;", "I"),
    returnType = "I",
    filters = listOf(
        string("GooglePlayServicesUtil"),
        string("Google Play services out of date for ")
    )
)

@Suppress("unused")
val cloudSavesPatch = patch(
    name = "Cloud saves with Morphe GmsCore",
    description = "Routes Balatro's Play Games sign-in and saved games through Morphe GmsCore. " +
            "Experimental. Requires working Play Games sign-in. Incompatible with offline and sandbox patches.",
    default = false
) {
    compatibleWith(COMPATIBILITY_BALATRO)

    execute {
        val activity = classDefBy("Lorg/love2d/android/PlatformActivity;")
        if (activity.fields.none { it.name == "_snapshotsClient" }) {
            throw PatchException("Balatro Play Games snapshot client not found")
        }

        resourceXml("AndroidManifest.xml").use { manifest ->
            if (manifest.root.attribute("package") != PACKAGE_NAME ||
                manifest.elements("meta-data").none { it.attribute("android:name") == "$GMS.games.APP_ID" }
            ) throw PatchException("Missing Balatro Play Games configuration")

            val queries = manifest.elements("queries").firstOrNull() ?: manifest.root.appendChild("queries")
            if (queries.elements("package").none { it.attribute("android:name") == MORPHE_GMS }) {
                queries.appendChild("package") { setAttribute("android:name", MORPHE_GMS) }
            }
        }

        // Report SERVICE_MISSING when the Games service is unavailable so the SDK can fail normally.
        PlayServicesAvailabilityFingerprint.method.addInstructions(
            0,
            """
                invoke-virtual/range {p0 .. p0}, Landroid/content/Context;->getPackageManager()Landroid/content/pm/PackageManager;
                move-result-object v0
                new-instance v1, Landroid/content/Intent;
                const-string v2, "$MORPHE_GMS.games.service.START"
                invoke-direct {v1, v2}, Landroid/content/Intent;-><init>(Ljava/lang/String;)V
                const-string v2, "$MORPHE_GMS"
                invoke-virtual {v1, v2}, Landroid/content/Intent;->setPackage(Ljava/lang/String;)Landroid/content/Intent;
                const/4 v2, 0x0
                invoke-virtual {v0, v1, v2}, Landroid/content/pm/PackageManager;->resolveService(Landroid/content/Intent;I)Landroid/content/pm/ResolveInfo;
                move-result-object v0
                if-nez v0, :done
                const/4 v2, 0x1
                :done
                return v2
            """
        )

        // Keep Play Games metadata keys and Binder interface descriptors unchanged.
        val endpoints = listOf(
            GMS,
            "$GMS.chimera",
            "$GMS.games.service.START",
            "$GMS.games.internal.connect.service.START",
            "$GMS.signin.service.START",
            "$GMS.auth.api.signin.service.START",
            "$GMS.auth.service.START"
        )
        replaceStrings(endpoints.map { string(it) to it.replaceFirst(GMS, MORPHE_GMS) })
    }
}
