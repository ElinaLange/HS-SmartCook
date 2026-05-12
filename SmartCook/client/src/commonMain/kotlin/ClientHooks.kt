package hsflensburg.smartcook.client

/**
 * UI-agnostische Callbacks, die vom App-Layer (composeApp) gesetzt werden.
 * Default = no-op → der client bleibt unabhängig.
 */
object ClientHooks {
    /** Snackbar-/Toast-Text anzeigen */
    var showSnackbar: (String) -> Unit = {}

    /** Session abgelaufen → App kann zur Login-Seite navigieren */
    var onSessionExpired: () -> Unit = {}
}
