package hsflensburg.smartcook.dto

import kotlinx.serialization.Serializable
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

@OptIn(ExperimentalUuidApi::class)
@Serializable
data class RecipeDTO(
    val id: String,
    val title: String,
    val description: String,
    val imageUrl: String? = null,
    val tags: Set<String> = emptySet(),
    val authorId: String,
    val instructionsText: String? = null,
    val instructionsUrl: String? = null,
    val ingredients: List<RecipeIngredientRequest> = emptyList(),
    val stepActions: List<StepActionRequest> = emptyList()
){
    constructor(
        title: String,
        description: String,
        imageUrl: String? = null,
        tags: Set<String> = emptySet(),
        authorId: String,
        instructionsText: String? = null,
        instructionsUrl: String? = null,
        ingredients: List<RecipeIngredientRequest> = emptyList(),
        stepActions: List<StepActionRequest> = emptyList()
    ) : this(
        Uuid.random().toString(),
        title,
        description,
        imageUrl,
        tags,
        authorId,
        instructionsText,
        instructionsUrl,
        ingredients,
        stepActions
    )

    fun toCreateRecipeRequest(): CreateRecipeRequest {
        return CreateRecipeRequest(
            title = this.title,
            description = this.description,
            authorId = this.authorId,
            imageUrl = this.imageUrl,
            tags = this.tags,
            instructionsText = this.instructionsText,
            instructionsUrl = this.instructionsUrl,
            ingredients = this.ingredients,
            stepActions = this.stepActions
        )
    }

}
