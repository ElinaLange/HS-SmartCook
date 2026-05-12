package hsflensburg.smartcook.dto

import kotlinx.serialization.Serializable

@Serializable
data class JwtResponse(val token: String, val username: String, val roles: List<String>)