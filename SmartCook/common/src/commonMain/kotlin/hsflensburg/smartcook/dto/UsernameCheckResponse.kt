package hsflensburg.smartcook.dto

import kotlinx.serialization.Serializable

@Serializable
data class UsernameCheckResponse(
    val exists: Boolean
)