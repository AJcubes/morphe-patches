package app.template.patches.lockmeout.location

import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.stringOption
import app.morphe.patcher.util.getFreeRegisterProvider
import app.morphe.patcher.util.smali.ExternalLabel
import app.template.patches.shared.Constants.LOCKMEOUT_COMPATIBILITY

@Suppress("unused")
val injectLocationsPatch = bytecodePatch(
    name = "Inject Location Presets",
    description = "Adds preset lat/lng/radius locations into saved location lists for repatch-based setup.",
    default = false,
) {
    compatibleWith(LOCKMEOUT_COMPATIBILITY)

    val presetsOption by stringOption(
        key = "locationPresets",
        title = "Location presets",
        description = "Format: Name:lat,lng,radius;... (use | between lists)",
        default = "",
    )

    execute {
        val raw = presetsOption?.trim().orEmpty()
        if (raw.isEmpty()) return@execute

        validatePresetsSyntax(raw)
        val escapedRaw = escapeSmaliString(raw)

        val method = ChooseLocationsOnCreateDialogFingerprint.method
        val freeRegs = method.getFreeRegisterProvider(0, 2)
        val ctxReg = freeRegs.getFreeRegister4Bit()
        val presetsReg = freeRegs.getFreeRegister4Bit()

        // p0 = `this` (ChooseLocationsDialog), p1 = `bundle`
        method.addInstructionsWithLabels(
            0,
            """
            invoke-virtual {p0}, Landroidx/fragment/app/Fragment;->l()Landroidx/fragment/app/AbstractActivityC0246j;
            move-result-object v$ctxReg
            if-eqz v$ctxReg, :skip_presets
            const-string v$presetsReg, "$escapedRaw"
            invoke-static {v$ctxReg, v$presetsReg}, Lapp/template/extension/lockmeout/LocationPresetHelper;->applyPresets(Landroid/content/Context;Ljava/lang/String;)V
            """,
            ExternalLabel("skip_presets", method.getInstruction(0)),
        )
    }
}

private fun escapeSmaliString(value: String): String =
    value.replace("\\", "\\\\").replace("\"", "\\\"")

private fun validatePresetsSyntax(raw: String) {
    for (chunk in raw.split("|")) {
        val trimmed = chunk.trim()
        if (trimmed.isEmpty()) continue
        val colonIndex = trimmed.indexOf(':')
        require(colonIndex > 0) { "Invalid preset format '$trimmed' (expected Name:lat,lng,radius)" }
        val name = trimmed.substring(0, colonIndex).trim()
        val points = trimmed.substring(colonIndex + 1).trim()
        require(name.isNotEmpty() && points.isNotEmpty()) { "Missing name or coordinates in '$trimmed'" }

        for (point in points.split(";")) {
            val p = point.trim()
            if (p.isEmpty()) continue
            val parts = p.split(",")
            require(parts.size == 3) { "Expected lat,lng,radius in '$p'" }
            val lat = parts[0].trim().toDouble()
            val lng = parts[1].trim().toDouble()
            val radius = parts[2].trim().toFloat()
            require(lat in -90.0..90.0) { "Latitude out of range: $lat" }
            require(lng in -180.0..180.0) { "Longitude out of range: $lng" }
            require(radius > 0f) { "Radius must be > 0: $radius" }
        }
    }
}
