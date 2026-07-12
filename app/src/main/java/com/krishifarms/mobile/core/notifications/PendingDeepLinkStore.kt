package com.krishifarms.mobile.core.notifications

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

data class PendingDeepLink(
    val type: String,
    val id: String? = null,
    val farmerId: String? = null,
    val status: String? = null,
)

@Singleton
class PendingDeepLinkStore @Inject constructor() {
    private val _pending = MutableStateFlow<PendingDeepLink?>(null)
    val pending: StateFlow<PendingDeepLink?> = _pending.asStateFlow()

    fun set(deepLink: PendingDeepLink) {
        _pending.value = deepLink
    }

    fun consume(): PendingDeepLink? {
        val current = _pending.value
        _pending.value = null
        return current
    }
}
