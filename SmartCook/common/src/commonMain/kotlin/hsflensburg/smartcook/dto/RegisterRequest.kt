package hsflensburg.smartcook.dto
import kotlinx.serialization.Serializable
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

@OptIn(ExperimentalUuidApi::class)
@Serializable
data class RegisterRequest constructor (
    val id: String = Uuid.random().toString(),
    val username: String,
    val email: String,
    val password: String,
    val role: String? = "USER",
    val inviteToken: String
    )
