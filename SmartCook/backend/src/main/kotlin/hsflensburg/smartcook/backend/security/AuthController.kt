package hsflensburg.smartcook.backend.user

import hsflensburg.smartcook.backend.security.InviteService
import hsflensburg.smartcook.backend.security.JwtUtils
import hsflensburg.smartcook.dto.JwtResponse
import hsflensburg.smartcook.dto.LoginRequest
import hsflensburg.smartcook.dto.RegisterRequest
import org.springframework.http.HttpStatus
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.security.authentication.AuthenticationManager
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.web.bind.annotation.*
import org.springframework.web.server.ResponseStatusException

@RestController
@RequestMapping("/api/auth")
class AuthController(
    private val authManager: AuthenticationManager,
    private val userRepository: UserRepository,
    private val passwordEncoder: PasswordEncoder,
    private val jwtUtils: JwtUtils,
    private val inviteService: InviteService
) {

    @PostMapping("/invite")
    @PreAuthorize("hasRole('ADMIN')")
    fun createInvite(): Map<String, String> {
        val token = inviteService.createInvite()
        return mapOf("inviteToken" to token)
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    fun register(@RequestBody dto: RegisterRequest): String {
        if (!inviteService.isValid(dto.inviteToken)) {
            throw ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid or already used invite token.")
        }
        if (userRepository.existsByUsername(dto.username)) {
            throw ResponseStatusException(HttpStatus.BAD_REQUEST, "Username already exists")
        }
        val user = User(
            username = dto.username,
            email    = dto.email,
            password = passwordEncoder.encode(dto.password),
            role     = dto.role ?: "USER"
        )
        userRepository.save(user)
        inviteService.markUsed(dto.inviteToken)

        return "User registered successfully."
    }

    @PostMapping("/login")
    fun login(@RequestBody req: LoginRequest): JwtResponse {
        val authentication = authManager.authenticate(
            UsernamePasswordAuthenticationToken(req.username, req.password)
        )
        val jwt = jwtUtils.generateJwtToken(authentication)
        val roles = authentication.authorities.map { it.authority }

        return JwtResponse(
            token    = jwt,
            username = req.username,
            roles    = roles
        )
    }

    @GetMapping("/check-username")
    fun checkUsername(@RequestParam username: String?): Map<String, Boolean> {
        if (username.isNullOrBlank()) {
            throw ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "The query parameter 'username' is missing or empty."
            )
        }
        return try {
            val exists = userRepository.existsByUsername(username)
            mapOf("exists" to exists)
        } catch (e: Exception) {
            throw ResponseStatusException(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "Error checking username: ${e.message}"
            )
        }
    }
}
