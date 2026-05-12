package hsflensburg.smartcook.backend.security

import hsflensburg.smartcook.backend.user.UserRepository
import org.springframework.security.core.authority.SimpleGrantedAuthority
import org.springframework.security.core.userdetails.UserDetails
import org.springframework.security.core.userdetails.UserDetailsService
import org.springframework.security.core.userdetails.UsernameNotFoundException
import org.springframework.stereotype.Service

@Service
class UserDetailsServiceImpl(
    private val userRepository: UserRepository
): UserDetailsService {
    override fun loadUserByUsername(username: String): UserDetails {
        val user = userRepository.findByUsername(username)
            ?: throw UsernameNotFoundException("User $username nicht gefunden")
        val auths = listOf(SimpleGrantedAuthority("ROLE_${user.role}"))
        return UserDetailsImpl(user, auths)
    }
}
