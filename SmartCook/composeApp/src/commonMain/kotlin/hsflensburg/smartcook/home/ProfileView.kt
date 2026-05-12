package hsflensburg.smartcook.home

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.animation.AnimatedContent
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.WifiOff
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import getContext
import getToken
import hsflensburg.smartcook.*
import hsflensburg.smartcook.viewmodel.UserViewModel
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.painterResource
import smartcook.composeapp.generated.resources.Res
import smartcook.composeapp.generated.resources.avatar_placeholder

@Composable
fun ProfileView(
    navController: NavController,
    userViewModel: UserViewModel,
    onBack: () -> Unit,
    onLogout: () -> Unit
) {

    val context = getContext()
    val scope = rememberCoroutineScope()

    val userInfo by userViewModel.userInfo.collectAsState()
    val pwChangeSuccess by userViewModel.passwordChangeSuccess.collectAsState()
    val errorMsg by userViewModel.error.collectAsState()
    val isOffline = errorMsg?.contains("internet", ignoreCase = true) == true

    var editMode by remember { mutableStateOf(false) }
    var newUsername by remember { mutableStateOf("") }
    var newEmail by remember { mutableStateOf("") }

    var showPwChange by remember { mutableStateOf(false) }
    var oldPw by remember { mutableStateOf("") }
    var newPw by remember { mutableStateOf("") }
    var confirmPw by remember { mutableStateOf("") }

    val focus = LocalFocusManager.current

    var expanded by remember { mutableStateOf(showPwChange) }

    var showOldPw by rememberSaveable { mutableStateOf(false) }
    var showNewPw by rememberSaveable { mutableStateOf(false) }
    var showConfirmPw by rememberSaveable { mutableStateOf(false)}

    var showDeleteDialog by remember { mutableStateOf(false) }
    var deleteMsg        by remember { mutableStateOf<String?>(null) }

    var pickerRequested by remember { mutableStateOf(false) }
    var isAvatarBusy by remember { mutableStateOf(false) }

    var isSavingProfile by rememberSaveable { mutableStateOf(false) }
    var isChangingPw    by rememberSaveable { mutableStateOf(false) }


    LaunchedEffect(showPwChange) { expanded = showPwChange }

    LaunchedEffect(Unit) {
        userViewModel.setUserInfo(context)
    }

    LaunchedEffect(pwChangeSuccess) {
        pwChangeSuccess?.let { success ->
            isChangingPw = false
            if (success) {
                AppEvents.emit(UiEvent.ShowSnackbar("Password changed!"))
                oldPw = ""; newPw = ""; confirmPw = ""
                expanded = false
            } else {
                AppEvents.emit(UiEvent.ShowSnackbar(errorMsg ?: "Error when changing"))
            }
            userViewModel.clearPasswordChangeState()
        }
    }

    fun clearPwFormAndClose() {
        oldPw = ""; newPw = ""; confirmPw = ""
        showOldPw = false; showNewPw = false; showConfirmPw = false
        isChangingPw = false
        userViewModel.clearPasswordChangeState()
        focus.clearFocus()
        expanded = false
    }

    // --- Layout root ---
    val scroll = rememberScrollState()

    Scaffold { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .verticalScroll(scroll)
                .padding(
                    start = padding.calculateStartPadding(LocalLayoutDirection.current),
                    end   = padding.calculateEndPadding(LocalLayoutDirection.current),
                    bottom= padding.calculateBottomPadding(),
                    top = (padding.calculateTopPadding() - 16.dp).coerceAtLeast(0.dp)
                )
        ) {
            // ========= Header (Green) =========
            Surface(
                color = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                tonalElevation = 0.dp,
                shadowElevation = 0.dp,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(
                            start = 16.dp, end = 16.dp,
                            top = 12.dp,  bottom = 10.dp
                        ),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    ProfileAvatarWithEditor(
                        avatarUrl = userInfo?.avatarUrl,
                        modifier = Modifier.align(Alignment.CenterHorizontally),
                        onPickNew = {
                            if (isOffline) {
                                AppEvents.emit(UiEvent.ShowSnackbar(errorMsg ?: "No internet connection."))
                                return@ProfileAvatarWithEditor
                            }
                            pickerRequested = true
                        },
                        onRemove = {
                            if (isOffline) {
                                AppEvents.emit(UiEvent.ShowSnackbar(errorMsg ?: "No internet connection."))
                                return@ProfileAvatarWithEditor
                            }
                            val user = userInfo ?: return@ProfileAvatarWithEditor
                            isAvatarBusy = true
                            scope.launch {
                                userViewModel.removeAvatar(
                                    context = context,
                                    userId = user.id
                                ) { ok, _ ->
                                    isAvatarBusy = false
                                    if (ok) userViewModel.setUserInfo(context)
                                }
                            }
                        }
                    )

                    if (isAvatarBusy) {
                        Spacer(Modifier.height(8.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp, color = MaterialTheme.colorScheme.onPrimary)
                            Spacer(Modifier.width(8.dp))
                            Text("Updating picture…", color = MaterialTheme.colorScheme.onPrimary)
                        }
                    }


                    if (pickerRequested) {
                        FilePicker { path ->
                            if (isOffline) {
                                AppEvents.emit(UiEvent.ShowSnackbar(errorMsg ?: "No internet connection."))
                                return@FilePicker
                            }
                            pickerRequested = false
                            val user = userInfo ?: return@FilePicker

                            if (IS_ANDROID && path != null &&
                                !path.startsWith("content://") &&
                                !path.startsWith("file://")
                            ) {
                                AppEvents.emit(UiEvent.ShowSnackbar(
                                        "Please select the image from the gallery/photos – not from 'Files/Recents'."
                                    ))
                                return@FilePicker
                            }

                            if (!path.isNullOrBlank()) {
                                isAvatarBusy = true
                                scope.launch {
                                    userViewModel.changeAvatar(
                                        context = context,
                                        userId = user.id,
                                        pickedPath = path
                                    ) { ok, _ ->
                                        isAvatarBusy = false
                                        if (ok) userViewModel.setUserInfo(context)
                                    }
                                }
                            }
                        }
                    }


                    Spacer(Modifier.height(12.dp))

                    Text(
                        text = userInfo?.username ?: "Guest",
                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.SemiBold)
                    )
                    Text(
                        text = userInfo?.email ?: "",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onPrimary.copy(alpha = .8f)
                    )

                    if (userInfo != null) {
                        Spacer(Modifier.height(12.dp))
                        OutlinedButton(
                            onClick = {
                                if (!editMode) {
                                    newUsername = userInfo?.username.orEmpty()
                                    newEmail = userInfo?.email.orEmpty()
                                }
                                editMode = true
                            },
                            enabled = userInfo != null && !isOffline,
                            border = ButtonDefaults.outlinedButtonBorder.copy(
                                brush = ButtonDefaults.outlinedButtonBorder.brush
                            ),
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = MaterialTheme.colorScheme.onPrimary
                            )
                        ) {
                            Icon(Icons.Outlined.Edit, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text("Edit profile")
                        }
                    }
                }
            }

            Spacer(Modifier.height(8.dp))

            if (isOffline) {
                Spacer(Modifier.height(6.dp))
                AssistChip(
                    onClick = { userViewModel.setUserInfo(context) },
                    label = { Text("Offline – tap to retry") },
                    leadingIcon = { Icon(Icons.Outlined.WifiOff, null) },
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                )
            }

            // ========= Account Card =========
            SectionCard(title = "Account") {
                if (userInfo == null) {
                    Text("Not logged in.")
                } else if (!editMode) {
                    // Read-only
                    KeyValueRow("Username", userInfo!!.username)
                    KeyValueRow("E-Mail", userInfo!!.email)
                } else {
                    OutlinedTextField(
                        value = newUsername,
                        onValueChange = { newUsername = it },
                        label = { Text("Username") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(10.dp))
                    OutlinedTextField(
                        value = newEmail,
                        onValueChange = { newEmail = it },
                        label = { Text("E-Mail") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(Modifier.height(12.dp))

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            enabled = !isSavingProfile && !isOffline,
                            onClick = {
                                if (isOffline) {
                                    AppEvents.emit(UiEvent.ShowSnackbar(errorMsg ?: "No internet connection."))
                                    return@Button
                                }
                                val user = userInfo ?: return@Button
                                isSavingProfile = true
                                scope.launch {
                                    userViewModel.updateUser(
                                        userId = user.id,
                                        newUsername = newUsername.ifBlank { null },
                                        newEmail = newEmail.ifBlank { null },
                                        avatarUrl = null,
                                        context = context
                                    ) { ok, _ ->
                                        isSavingProfile = false
                                        if (ok) {
                                            editMode = false
                                            AppEvents.emit(UiEvent.ShowSnackbar("Profile updated"))
                                        } else {
                                            AppEvents.emit(UiEvent.ShowSnackbar(userViewModel.error.value ?: "Update failed"))
                                        }
                                    }
                                }
                            },
                            shape = MaterialTheme.shapes.large
                        ) {
                            AnimatedContent(targetState = isSavingProfile, label = "profile-saving") { loading: Boolean ->
                                if (loading) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                        CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp)
                                        Text("Saving…")
                                    }
                                } else {
                                    Text("Save")
                                }
                            }
                        }

                        OutlinedButton(
                            onClick = { editMode = false },
                            shape = MaterialTheme.shapes.large
                        ) { Text("Cancel") }
                    }
                }

                Spacer(Modifier.height(12.dp))

//                // ========= Password Card (collapsible) =========
                OutlinedCard(
                    enabled = !isOffline,
                    onClick = {
                        if (isOffline) {
                            AppEvents.emit(UiEvent.ShowSnackbar(errorMsg ?: "No internet connection."))
                            return@OutlinedCard
                        }
                        expanded = !expanded
                    },
                    shape = RoundedCornerShape(14.dp),
                    border = CardDefaults.outlinedCardBorder(),
                    colors = CardDefaults.outlinedCardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 0.dp)
                ) {
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "Change password",
                            style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier.weight(1f)
                        )
                        TextButton(
                            enabled = !isChangingPw && !isOffline,
                            onClick = {
                                if (expanded) clearPwFormAndClose() else expanded = true
                            }
                        ) { Text(if (expanded) "Close" else "Open") }

                    }

                    if (expanded) {
                        Column(Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                            OutlinedTextField(
                                value = oldPw, onValueChange = { oldPw = it },
                                label = { Text("Old password") },
                                singleLine = true, modifier = Modifier.fillMaxWidth(),
                                visualTransformation = if (showOldPw) VisualTransformation.None else PasswordVisualTransformation(),
                                trailingIcon = {
                                    IconButton(onClick = { showOldPw = !showOldPw }) {
                                        Icon(
                                            if (showOldPw) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                                            contentDescription = null
                                        )
                                    }
                                }
                            )
                            Spacer(Modifier.height(8.dp))
                            OutlinedTextField(
                                value = newPw, onValueChange = { newPw = it },
                                label = { Text("New password") },
                                singleLine = true, modifier = Modifier.fillMaxWidth(),
                                visualTransformation = if (showNewPw) VisualTransformation.None else PasswordVisualTransformation(),
                                trailingIcon = {
                                    IconButton(onClick = { showNewPw = !showNewPw }) {
                                        Icon(
                                            if (showNewPw) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                                            contentDescription = null
                                        )
                                    }
                                }
                            )
                            Spacer(Modifier.height(8.dp))
                            OutlinedTextField(
                                value = confirmPw, onValueChange = { confirmPw = it },
                                label = { Text("Confirm new password") },
                                singleLine = true, modifier = Modifier.fillMaxWidth(),
                                visualTransformation = if (showConfirmPw) VisualTransformation.None else PasswordVisualTransformation(),
                                trailingIcon = {
                                    IconButton(onClick = { showConfirmPw = !showConfirmPw }) {
                                        Icon(
                                            if (showConfirmPw) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                                            contentDescription = null
                                        )
                                    }
                                }
                            )
                            Spacer(Modifier.height(10.dp))

                            Row(
                                Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Button(
                                    enabled = !isChangingPw && !isOffline,
                                    onClick = {
                                        if (isOffline) {
                                            AppEvents.emit(UiEvent.ShowSnackbar(errorMsg ?: "No internet connection."))
                                            return@Button
                                        }
                                        if (newPw != confirmPw) {
                                            AppEvents.emit(UiEvent.ShowSnackbar("Passwords do not match"))
                                            return@Button
                                        }
                                        val u = userInfo ?: return@Button
                                        isChangingPw = true
                                        userViewModel.changePassword(u.id, oldPw, newPw, context)
                                    },
                                    shape = MaterialTheme.shapes.large
                                ) {
                                    AnimatedContent(targetState = isChangingPw, label = "pw-changing") { loading: Boolean ->
                                        if (loading) {
                                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                                CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp)
                                                Text("Changing…")
                                            }
                                        } else {
                                            Text("Change")
                                        }
                                    }
                                }

                                OutlinedButton(
                                    enabled = !isChangingPw,
                                    onClick = { clearPwFormAndClose() },
                                    shape = MaterialTheme.shapes.large
                                ) { Text("Cancel") }
                            }
                        }
                    }
                }

                // ========= Admin tools (wenn Rolle ADMIN) =========
                val isAdmin = userInfo?.role == "ADMIN"
                if (isAdmin) {
                    AdminInviteSection(
                        userViewModel = userViewModel,
                        context = context,
                        isOffline = isOffline,
                        onShowMessage = { msg -> AppEvents.emit(UiEvent.ShowSnackbar(msg)) }
                        )
                }

                // ========= Logout & Delete =========
                Spacer(Modifier.height(8.dp))
                Button(
                    onClick = onLogout,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    shape = MaterialTheme.shapes.extraLarge,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    )
                ) { Text("Sign out") }

                Spacer(Modifier.height(12.dp))

                OutlinedButton(
                    enabled = !isOffline,
                    onClick = {
                        if (isOffline) {
                            AppEvents.emit(UiEvent.ShowSnackbar(errorMsg ?: "No internet connection."))
                            return@OutlinedButton
                        }
                        showDeleteDialog = true
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    shape = MaterialTheme.shapes.extraLarge,
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = MaterialTheme.colorScheme.error
                    )
                ) {
                    Icon(Icons.Outlined.Delete, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Delete account")
                }

                Spacer(Modifier.height(24.dp))
            }
        }
    }

    // ========= Delete dialog =========
    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Delete account") },
            text = { Text("Are you sure you want to permanently delete your account?") },
            confirmButton = {
                TextButton(
                    onClick = {
                    showDeleteDialog = false
                    val u = userInfo ?: return@TextButton
                    val token = getToken(context).orEmpty()
                    scope.launch {
                        userViewModel.deleteUser(token, u.id) { ok, msg ->
                            if (ok) onLogout() else deleteMsg = msg
                        }
                    }
                }) { Text("Delete", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun SectionCard(
    title: String,
    trailing: (@Composable () -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp,
        shadowElevation = 0.dp,
        modifier = Modifier
            .fillMaxWidth()
    ) {
        Column(Modifier.padding(14.dp)) {
            Row(
                Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    title,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )
                trailing?.invoke()
            }
            Spacer(Modifier.height(8.dp))
            content()
        }
    }
}

@Composable
private fun KeyValueRow(label: String, value: String) {
    Column(Modifier.fillMaxWidth()) {
        Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.bodyLarge)
    }
    Spacer(Modifier.height(10.dp))
}

@Composable
fun ProfileAvatar(
    avatarUrl: String?,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(96.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.surfaceVariant)
    ) {
        if (avatarUrl.isNullOrBlank()) {
            Image(
                painter = painterResource(Res.drawable.avatar_placeholder),
                contentDescription = "Profile picture",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            RemoteImage(
                imageUrl = avatarUrl,
                contentDescription = "Profile picture",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}


@Composable
private fun AdminInviteSection(userViewModel: UserViewModel, context: Any, isOffline: Boolean, onShowMessage: (String) -> Unit) {
    val inviteToken by userViewModel.inviteToken.collectAsState()
    val clipboard = LocalClipboardManager.current
    var copied by remember { mutableStateOf(false) }

    LaunchedEffect(inviteToken) { if (inviteToken.isNullOrBlank()) copied = false }

    SectionCard(title = "Admin tools") {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                enabled = !isOffline,
                onClick = {
                    if (isOffline) {
                        onShowMessage("No internet connection.")
                        return@Button
                    }
                    userViewModel.createInvite(context) { _, _ -> copied = false }
                },
                modifier = Modifier.weight(1f),
                shape = MaterialTheme.shapes.large
            ) { Text("Create invite token") }

            OutlinedButton(
                enabled = !isOffline && inviteToken != null,
                onClick = { userViewModel.clearInviteToken(); copied = false },
                modifier = Modifier.width(100.dp),
                shape = MaterialTheme.shapes.large
            ) { Text("Clear") }
        }
        Spacer(Modifier.height(12.dp))
        OutlinedTextField(
            value = inviteToken ?: "",
            onValueChange = {},
            readOnly = true,
            singleLine = true,
            label = { Text("Invite token") },
            trailingIcon = {
                IconButton(
                    enabled = !inviteToken.isNullOrBlank(),
                    onClick = {
                        clipboard.setText(AnnotatedString(inviteToken ?: ""))
                        copied = true
                    }
                ) { Icon(Icons.Filled.Email, contentDescription = "Copy") }
            },
            modifier = Modifier.fillMaxWidth()
        )
        if (copied) {
            Spacer(Modifier.height(6.dp))
            Text("Copied to clipboard.", color = MaterialTheme.colorScheme.primary)
        }
    }
}

@Composable
fun ProfileAvatarWithEditor(
    avatarUrl: String?,
    onPickNew: () -> Unit,
    onRemove: () -> Unit,
    modifier: Modifier = Modifier
) {
    var menuOpen by remember { mutableStateOf(false) }

    Box(
        modifier = modifier.size(96.dp)
    ) {
        ProfileAvatar(
            avatarUrl = avatarUrl,
            modifier = Modifier
                .matchParentSize()
                .clip(CircleShape)
        )

        FilledTonalIconButton(
            onClick = { menuOpen = true },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .offset(2.dp, 2.dp)
                .size(28.dp),
            shape = CircleShape
        ) {
            Icon(Icons.Outlined.Edit, contentDescription = "Change profile image", modifier = Modifier.size(16.dp))
        }

        DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
            DropdownMenuItem(
                text = { Text("Choose new image") },
                onClick = { menuOpen = false; onPickNew() }
            )
            if (!avatarUrl.isNullOrBlank()) {
                DropdownMenuItem(
                    text = { Text("Remove image") },
                    onClick = { menuOpen = false; onRemove() }
                )
            }
        }
    }
}

