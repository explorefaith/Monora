package com.monora.library

import android.content.Context

object CoverFallback {

    private var names: List<String> = emptyList()

    fun initialize(context: Context) {
        if (names.isNotEmpty()) return
        names = runCatching {
            context.assets.list("covers")
                ?.filter { it.endsWith(".jpg") }
                ?.sorted()
                ?: emptyList()
        }.getOrDefault(emptyList())
    }

    fun uriFor(seed: String): String? {
        if (names.isEmpty()) return null
        val index = Integer.remainderUnsigned(seed.hashCode(), names.size)
        return "file:///android_asset/covers/${names[index]}"
    }
}
