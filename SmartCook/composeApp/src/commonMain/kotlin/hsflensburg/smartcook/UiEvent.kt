package hsflensburg.smartcook


sealed class UiEvent {
    data class ShowSnackbar(val message: String) : UiEvent()
    data class Navigate(val destination: Any, val clearBackStack: Boolean = false) : UiEvent()
}

