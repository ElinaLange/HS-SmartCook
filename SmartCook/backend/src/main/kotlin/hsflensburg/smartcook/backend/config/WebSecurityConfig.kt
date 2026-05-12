package hsflensburg.smartcook.backend.config

import hsflensburg.smartcook.backend.security.AuthTokenFilter
import hsflensburg.smartcook.backend.security.UserDetailsServiceImpl
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.http.HttpMethod
import org.springframework.security.authentication.AuthenticationManager
import org.springframework.security.authentication.dao.DaoAuthenticationProvider
import org.springframework.security.config.Customizer
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration
import org.springframework.security.config.annotation.web.builders.HttpSecurity
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity
import org.springframework.security.config.http.SessionCreationPolicy
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.security.web.SecurityFilterChain
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter
import org.springframework.web.cors.CorsConfiguration
import org.springframework.web.cors.CorsConfigurationSource
import org.springframework.web.cors.UrlBasedCorsConfigurationSource

@Configuration
@EnableWebSecurity
class WebSecurityConfig(
    private val userDetailsService: UserDetailsServiceImpl,
    private val authTokenFilter: AuthTokenFilter
) {
    private companion object {
        const val ROLE_USER = "USER"
        const val ROLE_ADMIN = "ADMIN"
    }

    @Bean
    fun passwordEncoder(): PasswordEncoder = BCryptPasswordEncoder()

    @Bean
    fun authenticationProvider(): DaoAuthenticationProvider =
        DaoAuthenticationProvider().apply {
            setUserDetailsService(userDetailsService)
            setPasswordEncoder(passwordEncoder())
        }

    @Bean
    fun authenticationManager(authConfig: AuthenticationConfiguration): AuthenticationManager =
        authConfig.authenticationManager

    @Bean
    fun securityFilterChain(http: HttpSecurity): SecurityFilterChain {
        http
            // Da wir nur JWT nutzen, CSRF ausschalten
            .csrf { it.disable() }
            // Stateless: kein Http-Session-Cookie
            .sessionManagement {
                it.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
            }
            // Zugriffsregeln
            .authorizeHttpRequests { auth ->
                // Preflight für alle
                auth.requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()

                // --- Public (ohne JWT) ---
                auth.requestMatchers("/api/auth/register", "/api/auth/login").permitAll()
                auth.requestMatchers("/api/test").permitAll()

                auth.requestMatchers("/error").permitAll()

                // Swagger/OpenAPI
                auth.requestMatchers(
                    "/v3/api-docs/**",
                    "/swagger-ui.html",
                    "/swagger-ui/index.html",
                    "/swagger-ui/**",
                    "/webjars/**"
                ).permitAll()

                // --- Invite-Tokens nur für Admins ---
                auth.requestMatchers("/api/auth/invite").hasRole(ROLE_ADMIN)

                // --- User-Endpoints ---
                // einen bestimmten User lesen/update: USER oder ADMIN
                auth.requestMatchers(HttpMethod.GET, "/api/users/*")
                    .hasAnyRole(ROLE_USER, ROLE_ADMIN)
                auth.requestMatchers(HttpMethod.PUT, "/api/users/*")
                    .hasAnyRole(ROLE_USER, ROLE_ADMIN)
                // Password-Change: angemeldet
                auth.requestMatchers(HttpMethod.PATCH, "/api/users/*/password")
                    .authenticated()
                // Delete-User
                auth.requestMatchers(HttpMethod.DELETE, "/api/users/*")
                    .hasAnyRole(ROLE_USER, ROLE_ADMIN)

                // Favorites
                auth.requestMatchers(HttpMethod.GET, "/api/users/*/favorites")
                    .hasAnyRole(ROLE_USER, ROLE_ADMIN)
                auth.requestMatchers(HttpMethod.POST, "/api/users/*/favorites/**")
                    .hasAnyRole(ROLE_USER, ROLE_ADMIN)
                auth.requestMatchers(HttpMethod.DELETE, "/api/users/*/favorites/**")
                    .hasAnyRole(ROLE_USER, ROLE_ADMIN)

                // --- Tag-Controller ---
                // Tags lesen: öffentlich
                auth.requestMatchers(HttpMethod.GET, "/api/tags/**").permitAll()
                // Tags anlegen/updaten/löschen: Admin
                auth.requestMatchers("/api/tags/**").hasRole(ROLE_ADMIN)

                // --- Recipe-Controller ---
                // Rezepte lesen: öffentlich
                auth.requestMatchers(HttpMethod.GET, "/api/recipes/**").permitAll()
                // Rezepte erstellen/updaten/löschen: angemeldet
                auth.requestMatchers(HttpMethod.POST, "/api/recipes").authenticated()
                auth.requestMatchers(HttpMethod.PUT, "/api/recipes/**").authenticated()
                auth.requestMatchers(HttpMethod.DELETE, "/api/recipes/**").authenticated()

                // --- OpenAI-Controller ---
                auth.requestMatchers("/api/openai/**").authenticated()

                // --- Image-Controller ---
                auth.requestMatchers(HttpMethod.GET, "/api/images/**").permitAll()

                // Alle anderen Endpunkte: angemeldet
                auth.anyRequest().authenticated()
            }
            // Custom AuthProvider und JWT-Filter
            .authenticationProvider(authenticationProvider())
            .addFilterBefore(authTokenFilter, UsernamePasswordAuthenticationFilter::class.java)

        return http.build()
    }
}
