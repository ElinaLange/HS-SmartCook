package hsflensburg.smartcook.backend.recipe

import hsflensburg.smartcook.backend.user.UserRepository
import hsflensburg.smartcook.backend.recipe.mapper.toDto
import hsflensburg.smartcook.dto.CreateRecipeRequest
import hsflensburg.smartcook.dto.RecipeDTO
import hsflensburg.smartcook.dto.UpdateRecipeRequest
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*
import org.springframework.web.server.ResponseStatusException
import java.util.*

@RestController
@RequestMapping("/api/recipes")
class RecipeController(
    private val recipeRepository: RecipeRepository,
    private val tagRepository: TagRepository,
    private val userRepository: UserRepository,
    private val recipeService: RecipeService
) {

    @GetMapping
    fun findAll(): List<RecipeDTO> =
        recipeRepository.findAll()
            .map { it.toDto() }

    @GetMapping("/{id}")
    fun findById(@PathVariable id: UUID): RecipeDTO  =
        recipeRepository.findById(id)
            .map { it.toDto() }
            .orElseThrow { ResponseStatusException(HttpStatus.NOT_FOUND, "Recipe $id not found") }

    @PostMapping
    fun create(@RequestBody @Valid dto: CreateRecipeRequest): ResponseEntity<RecipeDTO> {
        val savedEntity = recipeService.createRecipe(dto)
        return ResponseEntity
            .status(HttpStatus.CREATED)
            .body(savedEntity.toDto())
    }

    @PutMapping("/{id}")
    fun update(@PathVariable id: UUID, @RequestBody updated: UpdateRecipeRequest): RecipeDTO {
        val updatedEntity = recipeService.updateRecipe(id, updated)
            ?: throw ResponseStatusException(HttpStatus.NOT_FOUND, "Recipe $id not found")
        return updatedEntity.toDto()
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    fun delete(@PathVariable id: UUID) {
        if (!recipeRepository.existsById(id))
            throw ResponseStatusException(HttpStatus.NOT_FOUND, "Recipe $id not found")
        recipeRepository.deleteById(id)
    }
}
