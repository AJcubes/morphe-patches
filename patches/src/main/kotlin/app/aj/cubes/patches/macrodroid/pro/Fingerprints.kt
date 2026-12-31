package app.aj.cubes.patches.macrodroid.pro

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall
import com.android.tools.smali.dexlib2.AccessFlags

object HomeScreenOnResumeFingerprint : Fingerprint(
    definingClass = "Lcom/arlosoft/macrodroid/homescreen/NewHomeScreenActivity;",
    name = "onResume",
    returnType = "V",
    parameters = emptyList(),
)

internal object LimitFreeUseFingerprint : Fingerprint(
    returnType = "Z",
    parameters = emptyList(),
    strings = listOf("limited_free_use", "limitFreeUseEnabled"),
)

internal object MacroLimitToastFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "V",
    filters = listOf(
        methodCall(
            definingClass = "Landroid/widget/Toast;",
            name = "setGravity",
        ),
        methodCall(
            definingClass = "Landroid/widget/Toast;",
            name = "show",
        ),
    ),
)
