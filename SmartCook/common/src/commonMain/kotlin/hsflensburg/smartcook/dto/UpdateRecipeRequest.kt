package hsflensburg.smartcook.dto

import kotlinx.serialization.Serializable

@Serializable
data class UpdateRecipeRequest(
    val title: String,
    val description: String,
    val imageUrl: String? = null,
    val tags: Set<String> = emptySet(),
    val instructionsText: String? = null,
    val instructionsUrl: String? = null,
    val ingredients: List<RecipeIngredientRequest> = emptyList(),
    val stepActions: List<StepActionRequest> = emptyList()
)
