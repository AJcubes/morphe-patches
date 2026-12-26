package app.aj.cubes.patches.macrodroid.pro

import app.aj.cubes.patches.shared.Constants.MACRODROID_COMPATIBILITY
import app.aj.cubes.patches.shared.gms.gmsCorePatch
import app.aj.cubes.patches.shared.installer.spoofInstallSourcePatch
import app.aj.cubes.patches.shared.signature.spoofSignatureVerificationPatch
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch

private fun <T> resolveLogged(label: String, block: () -> T): T? =
    runCatching(block)
        .onSuccess { println("[MacroDroidProPatch] FOUND $label -> $it") }
        .onFailure { println("[MacroDroidProPatch] MISS  $label (${it.javaClass.simpleName}: ${it.message})") }
        .getOrNull()

@Suppress("unused")
val macroDroidProPatch = bytecodePatch(
    name = "Unlock Pro",
    description = "Unlocks Pro for MacroDroid - Device Automation",
) {
    compatibleWith(MACRODROID_COMPATIBILITY)

    dependsOn(
        spoofSignatureVerificationPatch,
        spoofInstallSourcePatch,
        gmsCorePatch,
    )

    execute {
        val addDaysGetter = resolveLogged("AddDaysActivity.t1") { AddDaysHelperGetterFingerprint.method }
        val dashboardGetter = resolveLogged("HomeDashboardFragment.p") { DashboardPremiumGetterFingerprint.method }
        val resolverMethod = resolveLogged("ProStatusResolver") { ProStatusResolverFingerprint.method }
        val tamperMethod = resolveLogged("TamperCheck") { TamperCheckFingerprint.method }
        val homeResumeMethod = resolveLogged("NewHomeScreenActivity.onResume") { HomeScreenOnResumeFingerprint.method }
        val limitFreeUseMethod = resolveLogged("LimitFreeUse") { LimitFreeUseFingerprint.method }
        val freeDaysRangeMethod = resolveLogged("FreeDaysRange") { FreeDaysRangeFingerprint.method }
        val freeDaysExpiredMethod = resolveLogged("FreeDaysExpired") { FreeDaysExpiredFingerprint.method }

        val freeHelperType = addDaysGetter?.returnType
        println(
            "[MacroDroidProPatch] Anchor types: freeHelper=${freeHelperType ?: "NONE"}, " +
                "premiumHandler=${dashboardGetter?.returnType ?: "NONE"}, " +
                "resolverOwner=${resolverMethod?.definingClass ?: "NONE"}->${resolverMethod?.name}:${resolverMethod?.returnType ?: "NONE"}",
        )

        if (resolverMethod != null) {
            val rawReturn = resolverMethod.returnType
            if (rawReturn.startsWith("L") && rawReturn.endsWith(";")) {
                val baseType = rawReturn.dropLast(1)
                val proStateField = "$baseType\$c;->a:$baseType\$c;"
                println("[MacroDroidProPatch] HOOK  ProStatusResolver using $proStateField")
                resolverMethod.addInstructions(
                    0,
                    """
                        sget-object v0, $proStateField
                        return-object v0
                    """.trimIndent(),
                )
            } else {
                println("[MacroDroidProPatch] SKIP  ProStatusResolver (unexpected returnType=$rawReturn)")
            }
        } else {
            println("[MacroDroidProPatch] SKIP  ProStatusResolver (not matched)")
        }

        if (tamperMethod != null) {
            println("[MacroDroidProPatch] HOOK  TamperCheck -> ${tamperMethod.definingClass}->${tamperMethod.name}")
            tamperMethod.addInstructions(
                0,
                """
                    const/4 v0, 0x0
                    return v0
                """.trimIndent(),
            )
        } else {
            println("[MacroDroidProPatch] SKIP  TamperCheck (not matched)")
        }

        if (limitFreeUseMethod != null) {
            println("[MacroDroidProPatch] HOOK  LimitFreeUse -> ${limitFreeUseMethod.definingClass}->${limitFreeUseMethod.name}")
            limitFreeUseMethod.addInstructions(
                0,
                """
                    const/4 v0, 0x1
                    return v0
                """.trimIndent(),
            )
        } else {
            println("[MacroDroidProPatch] SKIP  LimitFreeUse (not matched)")
        }

        if (freeDaysRangeMethod != null) {
            println("[MacroDroidProPatch] HOOK  FreeDaysRange -> ${freeDaysRangeMethod.definingClass}->${freeDaysRangeMethod.name}")
            freeDaysRangeMethod.addInstructions(
                0,
                """
                    const/4 v0, 0x0
                    return v0
                """.trimIndent(),
            )
        } else {
            println("[MacroDroidProPatch] SKIP  FreeDaysRange (not matched)")
        }

        if (freeDaysExpiredMethod != null && freeHelperType != null && freeDaysExpiredMethod.definingClass == freeHelperType) {
            println("[MacroDroidProPatch] HOOK  FreeDaysExpired -> ${freeDaysExpiredMethod.definingClass}->${freeDaysExpiredMethod.name}")
            freeDaysExpiredMethod.addInstructions(
                0,
                """
                    const/4 v0, 0x0
                    return v0
                """.trimIndent(),
            )
        } else {
            println(
                "[MacroDroidProPatch] SKIP  FreeDaysExpired " +
                    "(matched=${freeDaysExpiredMethod?.definingClass ?: "NONE"}, expected=$freeHelperType)",
            )
        }

        if (homeResumeMethod != null) {
            println("[MacroDroidProPatch] HOOK  NewHomeScreenActivity.onResume (clear svw)")
            homeResumeMethod.addInstructions(
                0,
                """
                    invoke-static {p0}, Landroid/preference/PreferenceManager;->getDefaultSharedPreferences(Landroid/content/Context;)Landroid/content/SharedPreferences;
                    move-result-object v0
                    invoke-interface {v0}, Landroid/content/SharedPreferences;->edit()Landroid/content/SharedPreferences${'$'}Editor;
                    move-result-object v0
                    const-string v1, "svw"
                    const/4 v2, 0x0
                    invoke-interface {v0, v1, v2}, Landroid/content/SharedPreferences${'$'}Editor;->putBoolean(Ljava/lang/String;Z)Landroid/content/SharedPreferences${'$'}Editor;
                    invoke-interface {v0}, Landroid/content/SharedPreferences${'$'}Editor;->apply()V
                """.trimIndent(),
            )
        } else {
            println("[MacroDroidProPatch] SKIP  NewHomeScreenActivity.onResume (not matched)")
        }
    }
}
