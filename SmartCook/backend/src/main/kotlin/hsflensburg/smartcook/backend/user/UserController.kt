package hsflensburg.smartcook.backend.user

import hsflensburg.smartcook.backend.recipe.RecipeRepository
import hsflensburg.smartcook.backend.recipe.mapper.toDto
import hsflensburg.smartcook.backend.user.mapper.toDto
import hsflensburg.smartcook.backend.user.stepnotes.*
import hsflensburg.smartcook.dto.*
import org.springframework.http.HttpStatus
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.security.core.userdetails.UserDetails
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.transaction.annotation.Transactional
import org.springframework.web.bind.annotation.*
import org.springframework.web.server.ResponseStatusException
import java.util.*

@RestController
@RequestMapping("/api/users")
class UserController(
    private val userRepository: UserRepository,
    private val recipeRepository: RecipeRepository,
    private val passwordEncoder: PasswordEncoder,
    private val stepNoteService: StepNoteService
) {

    data class StepNoteUpsertBody(val note: String)

    @GetMapping
    fun findAll(): List<UserDTO> =
        userRepository.findAll().map { it.toDto() }

    @GetMapping("/{id}")
    fun findById(@PathVariable id: UUID): UserDTO {
        val userEntity = userRepository.findById(id)
            .orElseThrow { ResponseStatusException(HttpStatus.NOT_FOUND, "User $id not found") }
        return userEntity.toDto()
    }

    @GetMapping("/{id}/username")
    fun getUsername(@PathVariable id: UUID): UsernameResponse {
        val user = userRepository.findById(id)
            .orElseThrow {
                ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "User $id not found."
                )
            }
        return UsernameResponse(username = user.username)
    }

    @GetMapping("/me")
    fun getCurrentUser(
        @AuthenticationPrincipal principal: UserDetails
    ): UserDTO {
        val userEntity = userRepository.findByUsername(principal.username)
            ?: throw ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "User ${principal.username} not found"
            )

        return userEntity.toDto()
    }

    @PutMapping("/{id}")
    fun update(
        @PathVariable id: UUID,
        @RequestBody dto: UpdateUserRequest,
        @AuthenticationPrincipal principal: UserDetails
    ): UserDTO {
        val me = userRepository.findByUsername(principal.username)
            ?: throw ResponseStatusException(HttpStatus.NOT_FOUND, "Current user not found")

        if (me.role != "ADMIN" && me.id != id) {
            throw ResponseStatusException(HttpStatus.FORBIDDEN, "You may only update your own profile")
        }

        val user = userRepository.findById(id)
            .orElseThrow { ResponseStatusException(HttpStatus.NOT_FOUND, "User $id not found") }

        dto.username?.let { newName ->
            if (newName.isNotBlank()) user.username = newName
        }

        dto.email?.let { newMail ->
            if (newMail.isNotBlank()) user.email = newMail
        }
        if (dto.avatarUrl != null) {
            user.avatarUrl = if (dto.avatarUrl!!.isBlank()) null else dto.avatarUrl
        }

        return userRepository.save(user).toDto()
    }


//    @PutMapping("/{id}")
//    fun update(@PathVariable id: UUID, @RequestBody updatedDTO: UpdateUserRequest): UserDTO {
//        val existing = userRepository.findById(id)
//            .orElseThrow { ResponseStatusException(HttpStatus.NOT_FOUND, "User $id not found") }
//        existing.username = updatedDTO.username.toString()
//        existing.email = updatedDTO.email.toString()
//        val saved = userRepository.save(existing)
//        return saved.toDto()
//    }

    @PatchMapping("/{id}/password")
    fun changePassword(@PathVariable id: UUID, @RequestBody dto: ChangePasswordRequest) {
        val user = userRepository.findById(id)
            .orElseThrow { ResponseStatusException(HttpStatus.NOT_FOUND, "User $id not found") }
        if (!passwordEncoder.matches(dto.oldPassword, user.password)) {
            throw ResponseStatusException(HttpStatus.FORBIDDEN, "Old password is not correct")
        }
        user.password = passwordEncoder.encode(dto.newPassword)
        userRepository.save(user)
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    fun delete(@PathVariable id: UUID, @AuthenticationPrincipal principal: UserDetails) {
        val current = userRepository.findByUsername(principal.username)
        if (!userRepository.existsById(id))
            throw ResponseStatusException(HttpStatus.NOT_FOUND, "User $id not found")
        if (current != null) {
            if (current.role != "ADMIN" && current.id != id) {
                throw ResponseStatusException(HttpStatus.FORBIDDEN, "You may only delete your own account")
            }
        }
        userRepository.deleteById(id)
    }

    /** Favoriten-Management */
    @GetMapping("/{userId}/favorites")
    @Transactional(readOnly = true)
    fun getFavorites(
        @PathVariable userId: UUID
    ): List<RecipeDTO> {
        val user = userRepository.findById(userId)
            .orElseThrow { ResponseStatusException(HttpStatus.NOT_FOUND, "User $userId not found") }
        return user.favoriteRecipes.map { it.toDto() }
    }

    @Transactional
    @PostMapping("/{userId}/favorites/{recipeId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    fun addFavorite(
        @PathVariable userId: UUID,
        @PathVariable recipeId: UUID
    ) {
        val user = userRepository.findById(userId)
            .orElseThrow { ResponseStatusException(HttpStatus.NOT_FOUND, "User $userId not found") }
        val recipe = recipeRepository.findById(recipeId)
            .orElseThrow { ResponseStatusException(HttpStatus.NOT_FOUND, "Recipe $recipeId not found") }
        user.favoriteRecipes.add(recipe)
        userRepository.save(user)
    }

    @Transactional
    @DeleteMapping("/{userId}/favorites/{recipeId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    fun removeFavorite(
        @PathVariable userId: UUID,
        @PathVariable recipeId: UUID
    ) {
        val user = userRepository.findById(userId)
            .orElseThrow { ResponseStatusException(HttpStatus.NOT_FOUND, "User $userId not found") }
        user.favoriteRecipes.removeIf { it.id == recipeId }
        userRepository.save(user)
    }

    @GetMapping("/me/recipes/{recipeId}/notes")
    fun getMyNotesForRecipe(
        @PathVariable recipeId: UUID,
        @AuthenticationPrincipal principal: UserDetails
    ): List<StepNoteResponse> {
        val me = userRepository.findByUsername(principal.username)
            ?: throw ResponseStatusException(HttpStatus.NOT_FOUND, "User not found")
        return stepNoteService.getNotesForRecipe(me.id!!, recipeId)
    }


    @PutMapping("/me/recipes/{recipeId}/notes/{stepIndex}")
    fun upsertMyNote(
        @PathVariable recipeId: UUID,
        @PathVariable stepIndex: UUID,
        @RequestBody body: StepNoteUpsertBody,
        @AuthenticationPrincipal principal: UserDetails
    ): StepNoteResponse {
        require(body.note.length <= 10_000) { "note too long" }

        val me = userRepository.findByUsername(principal.username)
            ?: throw ResponseStatusException(HttpStatus.NOT_FOUND, "User not found")

        return stepNoteService.saveOrUpdateNote(
            userId = me.id!!,
            recipeId = recipeId,
            stepIndex = stepIndex,
            note = body.note
        )
    }

    @GetMapping("/me/recipes/{recipeId}/notes/{stepIndex}")
    fun getMyNoteForStep(
        @PathVariable recipeId: UUID,
        @PathVariable stepIndex: UUID,
        @AuthenticationPrincipal principal: UserDetails
    ): StepNoteResponse {
        val me = userRepository.findByUsername(principal.username)
            ?: throw ResponseStatusException(HttpStatus.NOT_FOUND, "User not found")
        return stepNoteService.getNote(me.id!!, recipeId, stepIndex)
            ?: throw ResponseStatusException(HttpStatus.NOT_FOUND, "Note not found")
    }



    @DeleteMapping("/me/recipes/{recipeId}/notes/{stepIndex}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    fun deleteMyNote(
        @PathVariable recipeId: UUID,
        @PathVariable stepIndex: UUID,
        @AuthenticationPrincipal principal: UserDetails
    ) {
        val me = userRepository.findByUsername(principal.username)
            ?: throw ResponseStatusException(HttpStatus.NOT_FOUND, "User not found")
        val ok = stepNoteService.delete(me.id!!, recipeId, stepIndex)
        if (!ok) throw ResponseStatusException(HttpStatus.NOT_FOUND, "Note not found")
    }
}