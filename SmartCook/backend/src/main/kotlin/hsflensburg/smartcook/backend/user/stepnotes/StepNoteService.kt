package hsflensburg.smartcook.backend.user.stepnotes

import hsflensburg.smartcook.backend.user.mapper.toResponse
import hsflensburg.smartcook.dto.StepNoteResponse
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.util.*

@Service
class StepNoteService(private val repo: StepNoteRepository) {

    @Transactional
    fun saveOrUpdateNote(userId: UUID, recipeId: UUID, stepIndex: UUID, note: String): StepNoteResponse {
        val existing = repo.findByUserIdAndRecipeIdAndStepIndex(userId, recipeId, stepIndex)
        val saved = if (existing != null) {
            existing.note = note
            repo.save(existing)
        } else {
            repo.save(StepNote(userId = userId, recipeId = recipeId, stepIndex = stepIndex, note = note))
        }
        return saved.toResponse()
    }

    @Transactional(readOnly = true)
    fun getNotesForRecipe(userId: UUID, recipeId: UUID): List<StepNoteResponse> =
        repo.findAllByUserIdAndRecipeIdOrderByStepIndexAsc(userId, recipeId).map { it.toResponse() }

    @Transactional(readOnly = true)
    fun getNote(userId: UUID, recipeId: UUID, stepIndex: UUID): StepNoteResponse? =
        repo.findByUserIdAndRecipeIdAndStepIndex(userId, recipeId, stepIndex)?.toResponse()

    @Transactional
    fun delete(userId: UUID, recipeId: UUID, stepIndex: UUID): Boolean =
        repo.deleteByUserIdAndRecipeIdAndStepIndex(userId, recipeId, stepIndex) > 0
}


