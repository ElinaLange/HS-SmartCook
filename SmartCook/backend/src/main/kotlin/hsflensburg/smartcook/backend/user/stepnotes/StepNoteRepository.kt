package hsflensburg.smartcook.backend.user.stepnotes

import org.springframework.data.jpa.repository.JpaRepository
import java.util.*

interface StepNoteRepository : JpaRepository<StepNote, Long> {
    fun findAllByUserIdAndRecipeIdOrderByStepIndexAsc(userId: UUID, recipeId: UUID): List<StepNote>
    fun findByUserIdAndRecipeIdAndStepIndex(userId: UUID, recipeId: UUID, stepIndex: UUID): StepNote?
    fun deleteByUserIdAndRecipeIdAndStepIndex(userId: UUID, recipeId: UUID, stepIndex: UUID): Long
}
