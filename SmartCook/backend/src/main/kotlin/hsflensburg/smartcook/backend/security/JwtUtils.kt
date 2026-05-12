package hsflensburg.smartcook.backend.security

import io.jsonwebtoken.*
import io.jsonwebtoken.io.Decoders
import io.jsonwebtoken.security.Keys
import org.springframework.beans.factory.annotation.Value
import org.springframework.context.annotation.PropertySource
import org.springframework.security.core.Authentication
import org.springframework.security.core.userdetails.UserDetails
import org.springframework.stereotype.Component
import java.util.*

@Component
class JwtUtils(
    @Value("\${app.jwtSecret}") private val jwtSecret: String,
    @Value("\${app.jwtExpirationMs}") private val jwtExpirationMs: Long,
    @Value("\${app.inviteJwtExpirationMs}") private val inviteExpirationMs: Long

) {
    private val key = Keys.hmacShaKeyFor(Decoders.BASE64.decode(jwtSecret))

    fun generateJwtToken(authentication: Authentication): String {
        val userPrincipal = authentication.principal as UserDetails
        return Jwts.builder()
            .setSubject(userPrincipal.username)
            .claim("roles", userPrincipal.authorities.map { it.authority })
            .setIssuedAt(Date())
            .setExpiration(Date(System.currentTimeMillis() + jwtExpirationMs))
            .signWith(key, SignatureAlgorithm.HS512)
            .compact()
    }

    fun generateInviteToken(): String {
        return Jwts.builder()
            .setSubject("invite")
            .claim("type", "registration")
            .setIssuedAt(Date())
            .setExpiration(Date(System.currentTimeMillis() + inviteExpirationMs))
            .signWith(key, SignatureAlgorithm.HS512)
            .compact()
    }

    fun validateInviteToken(token: String): Boolean =
        try {
            val claims = Jwts.parserBuilder()
                .setSigningKey(key)
                .build()
                .parseClaimsJws(token)
                .body
            // Claim-Typ prüfen und nicht abgelaufen
            claims.get("type", String::class.java) == "registration"
        } catch (e: JwtException) {
            false
        }

    fun getUserNameFromJwtToken(token: String): String =
        Jwts.parserBuilder()
            .setSigningKey(key)
            .build()
            .parseClaimsJws(token)
            .body
            .subject

    fun getRolesFromJwtToken(token: String): List<String> =
        Jwts.parserBuilder()
            .setSigningKey(key)
            .build()
            .parseClaimsJws(token)
            .body
            .get("roles", List::class.java)
            .filterIsInstance<String>()

    fun validateJwtToken(token: String): Boolean =
        try {
            Jwts.parserBuilder()
                .setSigningKey(key)
                .build()
                .parseClaimsJws(token)
            true
        } catch (e: JwtException) {
            false
        }
}

