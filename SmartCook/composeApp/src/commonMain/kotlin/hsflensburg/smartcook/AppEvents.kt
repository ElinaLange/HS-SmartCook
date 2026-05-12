package hsflensburg.smartcook

import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow

object AppEvents {
    private val _events = MutableSharedFlow<UiEvent>(extraBufferCapacity = 64)
    val events = _events.asSharedFlow()

    fun emit(ev: UiEvent) {
        _events.tryEmit(ev)
    }

    private val lastShown = mutableMapOf<String, Long>()
    private const val DEFAULT_THROTTLE_MS = 6000L

    fun serverUnreachable(throttleMs: Long = DEFAULT_THROTTLE_MS) {
        emitThrottled("server-down", throttleMs) {
            UiEvent.ShowSnackbar("Server is currently unreachable. Please try again later.")
        }
    }

    private inline fun emitThrottled(
        key: String,
        throttleMs: Long,
        build: () -> UiEvent
    ) {
        val now = System.currentTimeMillis()
        val last = lastShown[key] ?: 0L
        if (now - last >= throttleMs) {
            lastShown[key] = now
            _events.tryEmit(build())
        }
    }
}