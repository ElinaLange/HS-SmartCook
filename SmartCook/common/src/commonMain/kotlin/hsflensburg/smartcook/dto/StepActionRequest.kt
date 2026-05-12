package hsflensburg.smartcook.dto

import kotlinx.serialization.Serializable

@Serializable
data class StepActionRequest(
    val instruction: String,
    val action: String? = null,
    val ingredient: String? = null,
    val quantity: Double? = null,
    val unit: String? = null,
    val id: String? = null,
    val timeMinSec: Int? = null,
    val timeMaxSec: Int? = null,
    val temperatureC: Int? = null,
    val needsTimer: Boolean? = null
)

