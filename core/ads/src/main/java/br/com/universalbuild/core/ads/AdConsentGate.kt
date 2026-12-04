package br.com.universalbuild.core.ads

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

internal data class AdConsentState(val generation: Long = 0L, val allowed: Boolean = false)

/** Main-thread gate. A privacy change invalidates every previous request generation. */
internal class AdConsentGate {
    private val mutableState = MutableStateFlow(AdConsentState())
    val state = mutableState.asStateFlow()

    fun suspendRequests() {
        mutableState.value = AdConsentState(mutableState.value.generation + 1L, false)
    }

    fun resolve(allowed: Boolean) {
        mutableState.value = mutableState.value.copy(allowed = allowed)
    }

    fun isCurrent(generation: Long): Boolean = mutableState.value.generation == generation

    fun allows(): Boolean = mutableState.value.allowed
}
