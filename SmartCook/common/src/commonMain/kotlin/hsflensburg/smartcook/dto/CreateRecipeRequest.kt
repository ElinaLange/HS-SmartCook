package hsflensburg.smartcook.dto

import kotlinx.serialization.Serializable

@Serializable
data class CreateRecipeRequest(
    val title: String,
    val description: String,
    val imageUrl: String? = null,
    val tags: Set<String> = emptySet(),
    val authorId: String,
    val instructionsText: String? = null,
    val instructionsUrl: String? = null,
    val ingredients: List<RecipeIngredientRequest> = emptyList(),
    val stepActions: List<StepActionRequest> = emptyList()
)