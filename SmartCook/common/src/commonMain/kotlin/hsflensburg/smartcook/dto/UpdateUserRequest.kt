package hsflensburg.smartcook.dto

import kotlinx.serialization.Serializable

@Serializable
data class UpdateUserRequest(
    val username: String?,
    val email: String?,
    val avatarUrl: String? = null
)