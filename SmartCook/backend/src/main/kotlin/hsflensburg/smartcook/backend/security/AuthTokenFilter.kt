package hsflensburg.smartcook.backend.security

import jakarta.servlet.FilterChain
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.slf4j.LoggerFactory
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken
import org.springframework.security.core.authority.SimpleGrantedAuthority
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource
import org.springframework.stereotype.Component
import org.springframework.web.filter.OncePerRequestFilter

@Component
class AuthTokenFilter(
    private val jwtUtils: JwtUtils,
    private val userDetailsService: UserDetailsServiceImpl
) : OncePerRequestFilter() {

    private val log = LoggerFactory.getLogger(AuthTokenFilter::class.java)

    override fun doFilterInternal(
        request: HttpServletRequest,
        response: HttpServletResponse,
        filterChain: FilterChain
    ) {
        val path = request.servletPath
        log.debug("▶️ Incoming {} request to {}", request.method, path)

        // Skip JWT auth only for login, register and Swagger/OpenAPI endpoints
        if (path == "/api/auth/login" || path == "/api/auth/register" ||
            path.startsWith("/v3/api-docs") || path.startsWith("/swagger-ui")) {
            log.debug("↪️ Skipping JWT auth for {}", path)
            filterChain.doFilter(request, response)
            return
        }

        val header = request.getHeader("Authorization")
        if (header == null || !header.startsWith("Bearer ")) {
            log.debug("⚠️ No Bearer header found: {}", header)
            filterChain.doFilter(request, response)
            return
        }

        val token = header.substringAfter("Bearer ")
        try {
            if (jwtUtils.validateJwtToken(token)) {
                val username  = jwtUtils.getUserNameFromJwtToken(token)
                val roles     = jwtUtils.getRolesFromJwtToken(token)
                log.debug("🔑 JWT valid for user='{}', roles={}", username, roles)

                val authorities = roles.map { SimpleGrantedAuthority(it) }
                val userDetails  = userDetailsService.loadUserByUsername(username)
                val auth = UsernamePasswordAuthenticationToken(userDetails, null, authorities)
                auth.details = WebAuthenticationDetailsSource().buildDetails(request)

                SecurityContextHolder.getContext().authentication = auth
                log.debug("✅ Authentication set for user '{}'", username)
            } else {
                log.warn(" Invalid JWT token")
            }
        } catch (ex: Exception) {
            log.error(" Error setting user authentication", ex)
        }

        filterChain.doFilter(request, response)
        log.debug("Request processing finished for {}", path)
    }
}
