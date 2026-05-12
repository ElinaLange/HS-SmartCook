package hsflensburg.smartcook.backend.user


import org.springframework.data.jpa.repository.JpaRepository
import java.util.*

interface UserRepository : JpaRepository<User, UUID> {
    fun existsByUsername(username: String): Boolean
    fun findByUsername(username: String): User?
}
