package hsflensburg.smartcook.backend.recipe

import hsflensburg.smartcook.dto.CreateRecipeRequest
import hsflensburg.smartcook.backend.user.UserRepository
import hsflensburg.smartcook.dto.UpdateRecipeRequest
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.util.*
import kotlin.NoSuchElementException

@Service
class RecipeService(
    private val recipeRepository: RecipeRepository,
    private val tagRepository: TagRepository,
    private val userRepository: UserRepository
) {

    fun createRecipe(dto: CreateRecipeRequest): Recipe {
        val authorUuid = UUID.fromString(dto.authorId)
        val author = userRepository.findById(authorUuid)
            .orElseThrow { NoSuchElementException("User ${dto.authorId} not found") }

        // DTO → Entity
        val recipe = Recipe(
            title          = dto.title,
            description    = dto.description,
            imageUrl       = dto.imageUrl,
            author         = author,
            instructionsText = dto.instructionsText,
            instructionsUrl  = dto.instructionsUrl,
            ingredients    = dto.ingredients.map {
                RecipeIngredient(it.name, it.quantity, it.unit)
            }.toMutableList(),
            stepActions = dto.stepActions.map {
                RecipeStepAction(
                    instruction = it.instruction,
                    action = it.action,
                    ingredient = it.ingredient,
                    quantity = it.quantity,
                    unit = it.unit,
                    timeMinSec = it.timeMinSec,
                    timeMaxSec = it.timeMaxSec,
                    temperatureC = it.temperatureC,
                    needsTimer = it.needsTimer
                )
            }.toMutableList()

        )

        dto.tags.forEach { tagName ->
            val tag = tagRepository.findByName(tagName) ?: tagRepository.save(Tag(name = tagName))
            recipe.tags.add(tag)
        }

        return recipeRepository.save(recipe)
    }

    fun updateRecipe(id: UUID, dto: UpdateRecipeRequest): Recipe? {
        val existing = recipeRepository.findById(id).orElse(null) ?: return null

        existing.apply {
            title            = dto.title
            description      = dto.description
            imageUrl         = dto.imageUrl
            tags             = dto.tags.map { name ->
                tagRepository.findByName(name) ?: tagRepository.save(Tag(name = name))
            }.toMutableSet()
            instructionsText = dto.instructionsText
            instructionsUrl  = dto.instructionsUrl
            ingredients      = dto.ingredients.map { ing ->
                RecipeIngredient(name = ing.name, quantity = ing.quantity ?: 0.0, unit = ing.unit)
            }.toMutableList()
            val old = existing.stepActions
            val newList = dto.stepActions.mapIndexed { idx, req ->
                val keepKey = req.id?.let(UUID::fromString) ?: old.getOrNull(idx)?.key ?: UUID.randomUUID()
                RecipeStepAction(
                    key = keepKey,
                    instruction = req.instruction,
                    action = req.action,
                    ingredient = req.ingredient,
                    quantity = req.quantity,
                    unit = req.unit,
                    timeMinSec   = req.timeMinSec,
                    timeMaxSec   = req.timeMaxSec,
                    temperatureC = req.temperatureC,
                    needsTimer   = req.needsTimer
                )
            }
            existing.stepActions = newList.toMutableList()

        }
        return recipeRepository.save(existing)
    }

    @Transactional
    fun updateRecipeImage(id: UUID, imageUrl: String) {
        val recipe = recipeRepository.findById(id)
            .orElseThrow { NoSuchElementException("Recipe $id not found") }
        recipe.imageUrl = imageUrl
        recipeRepository.save(recipe)
    }
}
