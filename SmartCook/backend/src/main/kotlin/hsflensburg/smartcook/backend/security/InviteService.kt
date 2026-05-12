package hsflensburg.smartcook.backend.security

import org.springframework.stereotype.Service

@Service
class InviteService(
    private val repo: InviteTokenRepository,
    private val jwtUtils: JwtUtils
) {
    /** Erzeugt ein neues Invite-Token und speichert es */
    fun createInvite(): String {
        val token = jwtUtils.generateInviteToken()
        repo.save(InviteToken(token = token))
        return token
    }

    /** Validiert, ob Token existiert, nicht benutzt wurde und JWT gültig ist */
    fun isValid(token: String): Boolean {
        val entity = repo.findByToken(token) ?: return false
        if (entity.used) return false
        if (!jwtUtils.validateInviteToken(token)) return false
        return true
    }

    /** Markiert ein Token als verbraucht */
    fun markUsed(token: String) {
        repo.findByToken(token)?.let {
            it.used = true
            repo.save(it)
        }
    }
}
