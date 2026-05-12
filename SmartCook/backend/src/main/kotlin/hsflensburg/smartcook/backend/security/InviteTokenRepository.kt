package hsflensburg.smartcook.backend.security

import org.springframework.data.jpa.repository.JpaRepository


interface InviteTokenRepository: JpaRepository<InviteToken, Long> {
    fun findByToken(token: String): InviteToken?
}
