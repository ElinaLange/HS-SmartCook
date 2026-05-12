package hsflensburg.smartcook.dto

import kotlinx.serialization.Serializable

@Serializable
data class LoginResponse(
    val token: String,
    val username: String,
    val roles: List<String>
)
