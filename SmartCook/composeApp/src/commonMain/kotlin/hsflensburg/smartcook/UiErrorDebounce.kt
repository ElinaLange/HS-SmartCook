package hsflensburg.smartcook

object UiErrorDebounce {
    private var lastAt = 0L
    private var lastMsg: String? = null

    fun show(msg: String, windowMs: Long = 10_000) {
        val now = System.currentTimeMillis()
        if (lastMsg == msg && now - lastAt < windowMs) return
        lastAt = now
        lastMsg = msg
        AppEvents.emit(UiEvent.ShowSnackbar(msg))
    }
}
