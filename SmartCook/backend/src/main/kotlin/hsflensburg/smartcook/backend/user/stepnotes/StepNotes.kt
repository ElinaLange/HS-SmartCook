package hsflensburg.smartcook.backend.user.stepnotes

import jakarta.persistence.*
import org.springframework.data.annotation.CreatedDate
import org.springframework.data.annotation.LastModifiedDate
import org.springframework.data.jpa.domain.support.AuditingEntityListener
import java.time.Instant
import java.util.UUID

@Entity
@Table(
    name = "step_notes",
    uniqueConstraints = [ UniqueConstraint(
        name = "uk_user_recipe_step",
        columnNames = ["userId", "recipeId", "stepIndex"]
    ) ]
)
@EntityListeners(AuditingEntityListener::class)
data class StepNote(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long = 0,

    @Column(nullable = false) val userId: UUID,
    @Column(nullable = false) val recipeId: UUID,
    @Column(nullable=false) val stepIndex: UUID,


    @Column(nullable = false, columnDefinition = "TEXT")
    var note: String,

    @CreatedDate var createdAt: Instant? = null,
    @LastModifiedDate var updatedAt: Instant? = null
)

