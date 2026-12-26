package app.aj.cubes.patches.macrodroid.pro

import app.morphe.patcher.Fingerprint

internal object FreeDaysExpiredCheckFingerprint : Fingerprint(
    returnType = "Z",
    parameters = emptyList(),
    custom = { method, classDef ->
        classDef.type == "Lkd7;" && method.name == "i"
    },
)

internal object LimitFreeUseCheckFingerprint : Fingerprint(
    returnType = "Z",
    parameters = emptyList(),
    custom = { method, classDef ->
        classDef.type == "Lkd7;" && method.name == "m"
    },
)

internal object FreeDaysExpiredRangeFingerprint : Fingerprint(
    returnType = "Z",
    parameters = listOf("Lld7;"),
    custom = { method, classDef ->
        classDef.type == "Lkd7;" && method.name == "k"
    },
)

internal object WrongKeyCheckFingerprint : Fingerprint(
    returnType = "Z",
    parameters = listOf("Landroid/content/Context;"),
    custom = { method, classDef ->
        classDef.type == "Lch4;" && method.name == "a"
    },
)

internal object HomeScreenOnResumeFingerprint : Fingerprint(
    returnType = "V",
    parameters = emptyList(),
    custom = { method, classDef ->
        classDef.type == "Lcom/arlosoft/macrodroid/homescreen/NewHomeScreenActivity;" &&
            method.name == "onResume"
    },
)
