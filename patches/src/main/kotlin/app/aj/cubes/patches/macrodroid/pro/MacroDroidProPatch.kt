package app.aj.cubes.patches.macrodroid.pro

import app.aj.cubes.patches.shared.Constants.MACRODROID_COMPATIBILITY
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch

@Suppress("unused")
val macroDroidProPatch = bytecodePatch(
    name = "MacroDroid Pro",
    description = "Enables Pro status, suppresses free-days expiry warnings, and self-heals svw loops on upgrade.",
) {
    compatibleWith(MACRODROID_COMPATIBILITY)

    execute {
        // Keep your existing std.a() and na9.c() hooks here so r1().a() / p().a()
        // still resolve to jtd.c across NewHomeScreenActivity and HomeDashboardFragment.

        // 1. Stop HomeDashboardFragment.n() from instantiating y69 (expired free days bar)
        FreeDaysExpiredCheckFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x0
                return v0
            """,
        )

        // 2. Treat free-use limits as inactive in kd7.m() (alarms/notifications)
        LimitFreeUseCheckFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x1
                return v0
            """,
        )

        // 3. Defense-in-depth for kd7.k(ld7)
        FreeDaysExpiredRangeFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x0
                return v0
            """,
        )

        // 4. Prevent ch4.a(Context) from triggering C1("Wrong Key") -> svw = true
        WrongKeyCheckFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x0
                return v0
            """,
        )

        // 5. Self-heal existing 6.3.6 -> 6.4.2 installs that already persisted svw = true
        HomeScreenOnResumeFingerprint.method.addInstructions(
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
            """,
        )
    }
}
