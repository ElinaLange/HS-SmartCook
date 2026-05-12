package hsflensburg.smartcook.dto

import kotlinx.serialization.Serializable

@Serializable
data class RecipeIngredientRequest(
    val name: String,
    val quantity: Double? = null,
    val unit: String
)