package hsflensburg.smartcook.dto

@kotlinx.serialization.Serializable
data class StepNoteResponse(
    val id: Long,
    val userId: String,
    val recipeId: String,
    val stepIndex: String,
    val note: String
)