package app.aj.cubes.patches.macrodroid.pro

import app.morphe.patcher.Fingerprint
import com.android.tools.smali.dexlib2.AccessFlags

object HomeScreenOnResumeFingerprint : Fingerprint(
    definingClass = "Lcom/arlosoft/macrodroid/homescreen/NewHomeScreenActivity;",
    name = "onResume",
    returnType = "V",
    parameters = emptyList(),
)

internal object LimitFreeUseFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "Z",
    parameters = emptyList(),
    strings = listOf("limited_free_use", "limitFreeUseEnabled"),
)

internal object MacroLimitGetterFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "I",
    parameters = listOf("Landroid/content/Context;"),
    strings = listOf("preferences:last_event_code"),
)

internal object AdvertGateFingerprint : Fingerprint(
    definingClass = "Lcom/arlosoft/macrodroid/advert/AdvertActivity;",
    returnType = "Z",
    parameters = emptyList(),
    strings = listOf("canShowAdverts"),
)

internal object AdvertFallbackLauncherFingerprint : Fingerprint(
    definingClass = "Lcom/arlosoft/macrodroid/advert/AdvertActivity;",
    returnType = "V",
    parameters = listOf("Z"),
    strings = listOf("has_replaced_real_advert"),
)

internal object AdvertCompanionEntryFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "V",
    strings = listOf("canShowAdverts"),
)
