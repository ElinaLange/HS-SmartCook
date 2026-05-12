package hsflensburg.smartcook.dto

import kotlinx.serialization.Serializable

@Serializable
data class UserDTO(
    val id: String,
    val username: String,
    val email: String,
    val role: String,
    val avatarUrl: String? = null
)