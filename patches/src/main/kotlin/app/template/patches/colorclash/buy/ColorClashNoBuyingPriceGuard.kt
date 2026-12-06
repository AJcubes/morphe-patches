package app.template.patches.colorclash.buy

import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.rawResourcePatch
import app.template.patches.shared.Constants.COLORCLASH_COMPATIBILITY

@OptIn(ExperimentalStdlibApi::class)
val replaceArm64BytesPatch = rawResourcePatch(
    name = "Unlimited Buying in Color Clash",
    description = "Buy anything without worrying about negatives in Color Clash (always up to date with latest version!)"
) {
    compatibleWith(COLORCLASH_COMPATIBILITY)

    execute {
        val libFile = get("lib/arm64-v8a/libil2cpp.so")
        if (!libFile.exists()) {
            throw PatchException("libil2cpp.so not found in arm64-v8a")
        }

        val data = libFile.readBytes()
        val searchBytes = "f803002a80040036".hexToByteArray()
        val replaceBytes = "380080521f2003d5".hexToByteArray()

        val index = data.indices.firstOrNull { i ->
            i <= data.size - searchBytes.size &&
                searchBytes.indices.all { j -> data[i + j] == searchBytes[j] }
        } ?: throw PatchException("Target byte pattern not found in libil2cpp.so")

        replaceBytes.copyInto(data, destinationOffset = index)
        libFile.writeBytes(data)
    }
}
