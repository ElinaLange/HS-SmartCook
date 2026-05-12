package hsflensburg.smartcook.backend.security

import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.Id
import java.util.Date

@Entity
data class InviteToken(
    @Id @GeneratedValue
    val id: Long = 0,
    val token: String,
    val createdAt: Date = Date(),
    var used: Boolean = false
)