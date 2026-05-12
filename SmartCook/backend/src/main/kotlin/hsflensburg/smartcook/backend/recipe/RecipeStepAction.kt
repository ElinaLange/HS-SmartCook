package hsflensburg.smartcook.backend.recipe

import jakarta.persistence.Column

import jakarta.persistence.Embeddable
import java.util.*

@Embeddable
data class RecipeStepAction(

    @Column(name = "action_key", nullable = false, updatable = false)
    val key: UUID = UUID.randomUUID(),

    @Column(name = "instruction", nullable = false)
    val instruction: String,

    @Column(name = "action")
    val action: String? = null,

    @Column(name = "ingredient")
    val ingredient: String? = null,

    @Column(name = "quantity")
    val quantity: Double? = null,

    @Column(name = "unit")
    val unit: String? = null,

    @Column(name = "time_min_sec")
    var timeMinSec: Int? = null,

    @Column(name = "time_max_sec")
    var timeMaxSec: Int? = null,

    @Column(name = "temperature_c")
    var temperatureC: Int? = null,

    @Column(name = "needs_timer")
    var needsTimer: Boolean? = null
)


