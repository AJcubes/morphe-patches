package app.aj.cubes.patches.macrodroid.pro

import app.aj.cubes.patches.shared.Constants.MACRODROID_COMPATIBILITY
import app.aj.cubes.patches.shared.gms.gmsCorePatch
import app.aj.cubes.patches.shared.installer.spoofInstallSourcePatch
import app.aj.cubes.patches.shared.signature.spoofSignatureVerificationPatch
import app.morphe.patcher.StringComparisonType
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.bytecodePatch

private fun <T> resolveQuiet(block: () -> T): T? = runCatching(block).getOrNull()

private fun isCandidateStateReturnType(returnType: String): Boolean {
    if (!returnType.startsWith("L") || !returnType.endsWith(";")) return false
    val blockedPrefixes = listOf(
        "Ljava/lang/Object;",
        "Ljava/",
        "Landroid/",
        "Lkotlin/",
        "Lkotlinx/",
        "Lj$/",
    )
    return blockedPrefixes.none { prefix ->
        if (prefix.endsWith(";")) returnType == prefix else returnType.startsWith(prefix)
    }
}

private fun BytecodePatchContext.resolveProStatusMethod() = run {
    val stringMatches = resolveQuiet {
        classDefByStrings("proValveEnabled", StringComparisonType.EQUALS)
    }.orEmpty()

    val candidateClasses = if (stringMatches.isNotEmpty()) {
        stringMatches
    } else {
        val fallbackMethod = resolveQuiet { ProStatusResolverFingerprint.method }
        if (fallbackMethod != null) {
            listOfNotNull(classDefByOrNull(fallbackMethod.definingClass))
        } else {
            emptyList()
        }
    }

    val candidates = candidateClasses.asSequence()
        .distinctBy { it.type }
        .flatMap { classDef ->
            classDef.methods.asSequence()
                .filter { method ->
                    method.parameterTypes.isEmpty() &&
                        isCandidateStateReturnType(method.returnType)
                }
                .map { method -> classDef to method }
        }
        .toList()

    val verified = candidates.firstOrNull { (_, method) ->
        val baseType = method.returnType.dropLast(1)
        val stateClassType = "$baseType\$c;"
        mutableClassDefByOrNull(stateClassType) != null || classDefByOrNull(stateClassType) != null
    }

    (verified ?: candidates.firstOrNull())?.let { (classDef, method) ->
        mutableClassDefByOrNull(classDef.type)?.methods?.firstOrNull {
            it.name == method.name &&
                it.returnType == method.returnType &&
                it.parameterTypes == method.parameterTypes
        }
    }
}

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
        val resolverMethod = resolveProStatusMethod()
        if (resolverMethod != null) {
            val rawReturn = resolverMethod.returnType
            val baseType = rawReturn.dropLast(1)
            val proStateField = "$baseType\$c;->a:$baseType\$c;"
            println(
                "[MacroDroidProPatch] ProStatusResolver -> " +
                    "${resolverMethod.definingClass}.${resolverMethod.name} (field=$proStateField)",
            )
            resolverMethod.addInstructions(
                0,
                """
                    sget-object v0, $proStateField
                    return-object v0
                """.trimIndent(),
            )
        } else {
            println("[MacroDroidProPatch] FAIL ProStatusResolver")
        }

        val tamperMethod = resolveQuiet { TamperCheckFingerprint.method }
        if (tamperMethod != null) {
            tamperMethod.addInstructions(
                0,
                """
                    const/4 v0, 0x0
                    return v0
                """.trimIndent(),
            )
        } else {
            println("[MacroDroidProPatch] FAIL TamperCheck")
        }

        val tamperFlagMethod = resolveQuiet { TamperFlagFingerprint.method }
        if (tamperFlagMethod != null) {
            tamperFlagMethod.addInstructions(
                0,
                """
                    const/4 v0, 0x1
                    return v0
                """.trimIndent(),
            )
        } else {
            println("[MacroDroidProPatch] FAIL TamperFlag")
        }

        val limitFreeUseMethod = resolveQuiet { LimitFreeUseFingerprint.method }
        if (limitFreeUseMethod != null) {
            limitFreeUseMethod.addInstructions(
                0,
                """
                    const/4 v0, 0x1
                    return v0
                """.trimIndent(),
            )
        } else {
            println("[MacroDroidProPatch] FAIL LimitFreeUse")
        }

        val homeResumeMethod = resolveQuiet { HomeScreenOnResumeFingerprint.method }
        if (homeResumeMethod != null) {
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
            println("[MacroDroidProPatch] FAIL NewHomeScreenActivity.onResume")
        }
    }
}
