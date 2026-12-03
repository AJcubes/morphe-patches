package app.template.patches.lockmeout.location

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags

object ChooseLocationsOnCreateDialogFingerprint : Fingerprint(
    definingClass = "Lcom/teqtic/lockmeout/ui/dialogs/ChooseLocationsDialog;",
    returnType = "Landroid/app/Dialog;",
    accessFlags = listOf(AccessFlags.PROTECTED),
    parameters = listOf("Landroid/os/Bundle;"),
    filters = listOf(
        string("LockMeOut.ChooseLocationsDialog"),
        string("jsonListLocationLists"),
        string("locationDialogMapType"),
    ),
)
