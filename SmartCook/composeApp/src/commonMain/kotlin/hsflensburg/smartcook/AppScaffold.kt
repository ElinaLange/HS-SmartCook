//package hsflensburg.smartcook
//
//
//import androidx.compose.foundation.layout.PaddingValues
//import androidx.compose.material3.*
//import androidx.compose.runtime.*
//import kotlinx.coroutines.flow.SharedFlow
//import kotlinx.coroutines.flow.collectLatest
//
//@Composable
//fun AppScaffold(
//    events: SharedFlow<UiEvent>,
//    topBar: @Composable () -> Unit = {},
//    bottomBar: @Composable () -> Unit = {},
//    content: @Composable (PaddingValues) -> Unit
//) {
//    val snackbarHostState = remember { SnackbarHostState() }
//
//    LaunchedEffect(events) {
//        events.collectLatest { ev ->
//            when (ev) {
//                is UiEvent.ShowSnackbar -> snackbarHostState.showSnackbar(ev.message)
//            }
//        }
//    }
//
//    Scaffold(
//        topBar = topBar,
//        bottomBar = bottomBar,
//        snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
//    ) { padding -> content(padding) }
//}