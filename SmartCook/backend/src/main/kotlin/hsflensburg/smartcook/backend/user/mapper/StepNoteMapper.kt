package hsflensburg.smartcook.backend.user.mapper

import hsflensburg.smartcook.backend.user.stepnotes.StepNote
import hsflensburg.smartcook.dto.StepNoteResponse

fun StepNote.toResponse() = StepNoteResponse(
    id = id,
    userId = userId.toString(),
    recipeId = recipeId.toString(),
    stepIndex = stepIndex.toString(),
    note = note
)
