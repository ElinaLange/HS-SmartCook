package hsflensburg.smartcook.backend.config

import hsflensburg.smartcook.backend.user.User
import hsflensburg.smartcook.backend.user.UserRepository
import org.springframework.boot.ApplicationArguments
import org.springframework.boot.ApplicationRunner
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.stereotype.Component

@Component
class DataLoader(
    private val userRepository: UserRepository,
    private val passwordEncoder: PasswordEncoder
) : ApplicationRunner {

    override fun run(args: ApplicationArguments) {
        if (!userRepository.existsByUsername("admin")) {
            val admin = User(
                username = "admin",
                email    = "admin@smartcook",
                password = passwordEncoder.encode("ChangeMe!"),
                role     = "ADMIN"
            )
            userRepository.save(admin)
            println("»admin« user created with default password ‘ChangeMe!’ - please change immediately.")
        }
    }
}
