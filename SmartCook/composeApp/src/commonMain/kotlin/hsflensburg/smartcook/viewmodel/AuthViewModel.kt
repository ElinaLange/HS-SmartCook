package hsflensburg.smartcook

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import clearToken
import getRoleFromToken
import getToken
import hsflensburg.smartcook.client.AuthClient
import hsflensburg.smartcook.viewmodel.ErrorMapper
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import saveToken


class AuthViewModel : ViewModel() {
    private val client = AuthClient(baseUrl)

    private val _isLoggedIn = MutableStateFlow(false)
    val isLoggedIn = _isLoggedIn.asStateFlow()

    private val _error = MutableStateFlow<Throwable?>(null)
    val error = _error.asStateFlow()

    private val _userRole = MutableStateFlow<String?>(null)
    val userRole = _userRole.asStateFlow()

    private val _token = MutableStateFlow<String?>(null)
    val token = _token.asStateFlow()

    private val _loading = MutableStateFlow(false)
    val loading = _loading.asStateFlow()


    fun login(username: String, password: String, context: Any, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _loading.value = true
            try {
                val token = client.login(username, password)
                saveToken(context, token)

                _token.value = token
                _isLoggedIn.value = !JwtCommon.isExpired(token)
                _error.value = null
                _userRole.value = getRoleFromToken(context) ?: ""
                _error.value = null

                AppEvents.emit(UiEvent.ShowSnackbar("Login successful"))
                onSuccess()
            } catch (t: Throwable) {
                val msg = ErrorMapper.toUserMessage(t)
                _error.value = Exception(msg)
                //AppEvents.emit(UiEvent.ShowSnackbar(msg))
            } finally {
                _loading.value = false
            }
        }
    }

    fun register(username: String, email: String ,password: String, role: String? = null, inviteToken: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _loading.value = true
            try {
                val success = client.register(username, email , password, role, inviteToken)
                if (success) {
                    _error.value = null
                    println("Registration successful")
                    AppEvents.emit(UiEvent.ShowSnackbar("Registration successful"))
                    onSuccess()
                } else {
                    _error.value = Exception("Registration error")
                }
            } catch (t: Throwable) {
                _error.value = t
                //AppEvents.emit(UiEvent.ShowSnackbar("Registration error"))
            } finally {
                _loading.value = false
            }
        }
    }

    fun logout(context: Any, onSuccess: () -> Unit) {
        clearToken(context)
        println("Logout successful")
        _token.value = null
        _isLoggedIn.value = false
        _userRole.value = null
        _error.value = null
        AppEvents.emit(UiEvent.ShowSnackbar("Logged out successfully"))
        onSuccess()
    }

    fun checkLoginStatus(context: Any) {
        val t = getToken(context)?.takeIf { it.isNotBlank() }
        _token.value = t
        if (t == null) {
            _isLoggedIn.value = false
            _userRole.value = null
            return
        }

        if (JwtCommon.isExpired(t)) {
            clearToken(context)
            _token.value = null
            _isLoggedIn.value = false
            _userRole.value = null
        } else {
            _isLoggedIn.value = true
            _userRole.value = getRoleFromToken(context) ?: null
        }
    }

    fun checkUsernameExists(username: String, callback: (Boolean) -> Unit) {
        viewModelScope.launch {
            try {
                val exists = client.checkUsername(username)
                callback(exists)
            } catch (t: Throwable) {
                _error.value = Exception("Error when checking the user name")
                //AppEvents.emit(UiEvent.ShowSnackbar("Error when checking the username"))
                callback(false)
            }
        }
    }

    fun clearError() {
        _error.value = null
    }
}
