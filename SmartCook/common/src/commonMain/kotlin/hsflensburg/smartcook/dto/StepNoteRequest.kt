package hsflensburg.smartcook.dto

data class StepNoteRequest(
    val userId: String,
    val recipeId: String,
    val stepIndex: String,
    val note: String
)