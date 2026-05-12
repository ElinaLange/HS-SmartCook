package hsflensburg.smartcook

import androidx.compose.runtime.Composable

@Composable
expect fun FilePicker(onPicked: (String?) -> Unit)

expect val IS_ANDROID: Boolean