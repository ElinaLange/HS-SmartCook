package hsflensburg.smartcook.dto

import kotlinx.serialization.Serializable

@Serializable
data class ImageUploadResponse(
    val imageUrl: String,
    val message: String
)