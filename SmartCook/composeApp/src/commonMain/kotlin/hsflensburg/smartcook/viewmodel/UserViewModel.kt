package hsflensburg.smartcook.viewmodel


import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import getToken
import hsflensburg.smartcook.AppEvents
import hsflensburg.smartcook.UiEvent
import hsflensburg.smartcook.baseUrl
import hsflensburg.smartcook.client.UserClient
import hsflensburg.smartcook.dto.RecipeDTO
import hsflensburg.smartcook.dto.UserDTO
import io.ktor.client.plugins.ClientRequestException
import io.ktor.client.plugins.ServerResponseException
import io.ktor.client.statement.*
import io.ktor.http.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

class UserViewModel : ViewModel() {
    private val client = UserClient(baseUrl)

    private val _users = MutableStateFlow<List<UserDTO>>(emptyList())
    val users = _users.asStateFlow()

    private val _favorites = MutableStateFlow<List<RecipeDTO>>(emptyList())
    val favorites = _favorites.asStateFlow()

    private val _userInfo = MutableStateFlow<UserDTO?>(null)
    val userInfo = _userInfo.asStateFlow()

    private val _passwordChangeSuccess = MutableStateFlow<Boolean?>(null)
    val passwordChangeSuccess = _passwordChangeSuccess.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error = _error.asStateFlow()

    private val _notes = MutableStateFlow<Map<String, String>>(emptyMap())
    val notes = _notes.asStateFlow()

    private val _inviteToken = MutableStateFlow<String?>(null)
    val inviteToken = _inviteToken.asStateFlow()


    fun createInvite(context: Any, onResult: (Boolean, String) -> Unit = { _, _ -> }) {
        println("🔵 UserViewModel: createInvite() called")
        val jwt = getToken(context)
        if (jwt.isNullOrBlank()) {
            _error.value = "No authentication token"
            onResult(false, "Not authenticated")
            return
        }

        viewModelScope.launch {
            try {
                val token = client.getInviteToken(jwt)
                _inviteToken.value = token
                _error.value = null
                onResult(true, token)
                println("🔵 UserViewModel: Invite token created: $token")
            } catch (e: ClientRequestException) {
                when (e.response.status.value) {
                    401 -> {
                        _error.value = "Unauthorized (401)"
                        onResult(false, "Not signed in or session expired.")
                        //ClientHooks.onSessionExpired?.invoke()
                    }
                    403 -> {
                        _error.value = "Forbidden (403) – admin role required"
                        onResult(false, "Admin permission required.")
                    }
                    else -> {
                        _error.value = "Client error: ${e.response.status}"
                        onResult(false, "Client error: ${e.response.status}")
                    }
                }
            } catch (e: ServerResponseException) {
                _error.value = "Server error: ${e.response.status}"
                onResult(false, "Server error: ${e.response.status}. Please try again later.")
            } catch (e: Throwable) {
                _error.value = "Unexpected error: ${e.message}"
                onResult(false, "Unexpected error: ${e.message ?: "unknown"}.")
            }
        }
    }

    fun clearInviteToken() {
        _inviteToken.value = null
        println("🔵 UserViewModel: Invite token cleared")
        AppEvents.emit(UiEvent.ShowSnackbar("Invite token cleared"))
    }

    fun loadUsers(token: String) {
        viewModelScope.launch {
            try {
                _users.value = client.getAllUsers(token)
                _error.value = null
            } catch (e: Exception) {
                _error.value = "The users could not be loaded: ${e.message}"
             //AppEvents.emit(UiEvent.ShowSnackbar("The users could not be loaded: ${e.message}"))
            }
        }
    }

    fun updateUser(userId: String, newUsername: String?, newEmail: String?, avatarUrl: String?, context: Any, onResult: (Boolean, String) -> Unit) {
        viewModelScope.launch {
            try {
                val token = getToken(context)
                if (token != null) {
                    val updated: UserDTO = client.updateUser(token, userId, newUsername, newEmail, avatarUrl)
                    _userInfo.value = updated
                    onResult(true, "Profile successfully updated")
                }
            } catch (e: Exception) {
                _error.value = e.toString()
                onResult( false, "Error when updating the profile")
                //AppEvents.emit(UiEvent.ShowSnackbar("Error when updating the profile: ${e.message}"))
            }
        }
    }

    fun setUserInfo(context: Any) {
        viewModelScope.launch {
            try {
                val token = getToken(context)
                if (token.isNullOrBlank()) {
                    _userInfo.value = null
                    _error.value = "Not authenticated."
                    return@launch
                }
                _userInfo.value = client.getUserInfo(token)
                _error.value = null
            } catch (t: Throwable) {
                _error.value = ErrorMapper.toUserMessage(t)
            }
        }
    }

//    fun setUserInfo(context: Any) {
//        viewModelScope.launch {
//            try {
//                val token = getToken(context)
//                if (token != null) {
//                    val userInfo = client.getUserInfo(token)
//                    _userInfo.value = userInfo
//                    _error.value = null
//                } else {
//                    _userInfo.value = null
//                    _error.value = Exception("No token found.").toString()
//                }
//            } catch (e: Exception) {
//                _error.value = e.toString()
//                //AppEvents.emit(UiEvent.ShowSnackbar("The user info could not be loaded: ${e.message}"))
//            }
//        }
//    }

    fun getUserInfo(): UserDTO? {
        return _userInfo.value
    }

    fun changePassword(userId: String, oldPw: String, newPw: String, context: Any) {
        val token = getToken(context)
        if (token.isNullOrEmpty()) {
            _error.value = "No authentication token"
            _passwordChangeSuccess.value = false
            return
        }
        viewModelScope.launch {
            try {
                val resp = client.changePassword(id = userId, oldPassword = oldPw, newPassword = newPw, token = token)
                if (resp.status == HttpStatusCode.OK) {
                    _passwordChangeSuccess.value = true
                    _error.value = null
                } else {
                    _passwordChangeSuccess.value = false
                    _error.value = when (resp.status) {
                        HttpStatusCode.Forbidden -> {
                            val body = runCatching { resp.bodyAsText() }.getOrNull()
                            val msg = runCatching { Json.decodeFromString<ProblemJson>(body ?: "") }.getOrNull()?.detail
                            msg ?: "Old password is not correct."
                        }
                        HttpStatusCode.Unauthorized -> "Not authorized."
                        else -> "Password change failed (HTTP ${resp.status.value})."
                    }
                }
            } catch (e: Exception) {
                _passwordChangeSuccess.value = false
                _error.value = "Network error: ${e.message ?: "unknown"}"
            }
        }
    }

    fun deleteUser(token: String, userId: String, onResult: (Boolean, String) -> Unit) {
        viewModelScope.launch {
            try {
                println("Attempting to delete user with UUID: $userId")
                val success = client.deleteUser(userId, token)
                if (success) {
                    loadUsers(token)
                    onResult(success, "User successfully deleted!")
                    AppEvents.emit(UiEvent.ShowSnackbar("User deleted successfully"))
                } else {
                    _error.value = "The user could not be deleted: Unknown error"
                }
            } catch (e: Exception) {
                println("Error during user deletion: ${e.message}")
                onResult(false, "The user could not be deleted: ${e.message}")
                _error.value = "The user could not be deleted: ${e.message}"
                //AppEvents.emit(UiEvent.ShowSnackbar("The user could not be deleted: ${e.message}"))
            }
        }
    }

    fun loadFavorites(userId: String, context: Any) {
        val token = getToken(context).orEmpty()
        if (token.isBlank()) return
        viewModelScope.launch {
            try {
                _favorites.value = client.getFavorites(userId, token)
                println("✅ UserViewModel: got ${_favorites.value.size} favorites")
            } catch (e: Exception) {
                _error.value = "The favorites could not be loaded: ${e.message}"
                //AppEvents.emit(UiEvent.ShowSnackbar("The favorites could not be loaded: ${e.message}"))
            }
        }
    }

    fun addFavorite(userId: String, recipeId: String, context: Any) {
        val token = getToken(context).orEmpty()
        if (token.isBlank()) return
        viewModelScope.launch {
            try {
                val success = client.addFavorite(userId, recipeId, token)
                if (success){
                    loadFavorites(userId, context)
                } else {
                    println("UserViewModel: addFavorite returned false")
                }

            } catch (e: Exception) {
                _error.value = "The recipe could not be added to your favorites: ${e.message}"
                //AppEvents.emit(UiEvent.ShowSnackbar("The recipe could not be added to your favorites: ${e.message}"))
            }
        }
    }

    fun removeFavorite(userId: String, recipeId: String, context: Any) {
        val token = getToken(context).orEmpty()
        if (token.isBlank()) return
        viewModelScope.launch {
            try {
                val success = client.removeFavorite(userId, recipeId, token)
                if (success) {
                    _favorites.value = _favorites.value.filterNot { it.id == recipeId }
                    //loadFavorites(userId, context)
                } else {
                    println("UserViewModel: removeFavorite returned false")
                }
            } catch (e: Exception) {
                _error.value = "The recipe could not be deleted from your favorites: ${e.message}"
                //AppEvents.emit(UiEvent.ShowSnackbar("The recipe could not be deleted from your favorites: ${e.message}"))
            }
        }
    }

    private fun noteKey(recipeId: String, stepId: String) = "$recipeId#$stepId"

    private fun updateNote(recipeId: String, stepId: String, note: String?) {
        val k = "$recipeId#$stepId"
        _notes.value = _notes.value.toMutableMap().apply {
            if (note == null) remove(k) else put(k, note)
        }
    }

//    fun loadNote(context: Any, recipeId: String, stepId: String) = viewModelScope.launch {
//        val token = getToken(context) ?: return@launch
//        val res = client.getMyStepNote(recipeId, stepId, token)
//        updateNote(recipeId, stepId, res?.note)
//    }
fun loadNote(context: Any, recipeId: String, stepId: String) = viewModelScope.launch {
    val token = getToken(context) ?: return@launch
    try {
        val res = client.getMyStepNote(recipeId, stepId, token)
        updateNote(recipeId, stepId, res?.note)
    } catch (e: Exception) {
        _error.value = "Failed to load note: ${e.message}"
    }
}


    fun saveNote(context: Any, recipeId: String, stepId: String, note: String, onDone: (Boolean) -> Unit = {}) =
        viewModelScope.launch {
            val token = getToken(context)
            if (token.isNullOrBlank()) {
                _error.value = "Not authenticated"
                _error.value = null
                onDone(false)
                return@launch
            }
            try {
                val res = client.upsertMyStepNote(recipeId, stepId, note, token)
                updateNote(recipeId, stepId, res.note)
                onDone(true)
            } catch (t: Throwable) {
                val msg = ErrorMapper.toUserMessage(t)
                _error.value = msg
                //AppEvents.emit(UiEvent.ShowSnackbar("Failed to save note: ${e.message}"))
                onDone(false)
            }
        }

    fun deleteNote(context: Any, recipeId: String, stepId: String, onDone: (Boolean) -> Unit = {}) =
        viewModelScope.launch {
            val token = getToken(context)
            if (token.isNullOrBlank()) {
                _error.value = "Not authenticated"
                onDone(false)
                return@launch
            }
            try {
                val ok = client.deleteMyStepNote(recipeId, stepId, token)
                if (ok) {
                    updateNote(recipeId, stepId, null)
                    _error.value = null
                }
                onDone(ok)
            } catch (t: Throwable) {
                val msg = ErrorMapper.toUserMessage(t)
                _error.value = msg
                onDone(false)
            }
        }


//    fun deleteNote(context: Any, recipeId: String, stepId: String, onDone: (Boolean)->Unit = {}) =
//        viewModelScope.launch {
//            val token = getToken(context) ?: return@launch
//            val ok = client.deleteMyStepNote(recipeId, stepId, token)
//            if (ok) updateNote(recipeId, stepId, null)
//            onDone(ok)
//        }

    fun clearPasswordChangeState() {
        _passwordChangeSuccess.value = null
        _error.value = null
    }

    fun changeAvatar(
        context: Any,
        userId: String,
        pickedPath: String,
        onResult: (Boolean, String) -> Unit
    ) {
        viewModelScope.launch {
            try {
                val token = getToken(context) ?: return@launch onResult(false, "Not authenticated")
                val (bytes, fileName) = hsflensburg.smartcook.readFileData(pickedPath, context)

                val resp = client.uploadUserAvatar(token, bytes, fileName, userId)

                _userInfo.value = client.getUserInfo(token)
                onResult(true, "Avatar updated")
            } catch (e: Exception) {
                _error.value = "Avatar update failed: ${e.message}"
                //AppEvents.emit(UiEvent.ShowSnackbar("Avatar update failed: ${e.message}"))
                onResult(false, "Avatar update failed")
            }
        }
    }

    fun removeAvatar(
        context: Any,
        userId: String,
        onResult: (Boolean, String) -> Unit
    ) {
        val cached = _userInfo.value

        if (cached != null && cached.id == userId) {
            updateUser(
                userId      = userId,
                newUsername = cached.username,
                newEmail    = cached.email,
                avatarUrl   = "",
                context     = context,
                onResult    = onResult
            )
            return
        }

        viewModelScope.launch {
            val token = getToken(context) ?: return@launch onResult(false, "Not authenticated")
            try {
                val me = client.getUserInfo(token)
                _userInfo.value = me
                updateUser(
                    userId      = userId,
                    newUsername = me.username,
                    newEmail    = me.email,
                    avatarUrl   = "",
                    context     = context,
                    onResult    = onResult
                )
            } catch (e: Exception) {
                _error.value = e.message
                onResult(false, "Failed to fetch user info: ${e.message}")
            }
        }
    }
}

@Serializable
data class ProblemJson(
    val type: String? = null,
    val title: String? = null,
    val status: Int? = null,
    val detail: String? = null
)
