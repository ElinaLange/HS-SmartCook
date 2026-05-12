package hsflensburg.smartcook.backend.recipe

import jakarta.persistence.Column
import jakarta.persistence.Embeddable

@Embeddable
data class RecipeIngredient(
    @Column(name = "name",    nullable = false)
    var name: String,

    @Column(name = "quantity", nullable = true)
    var quantity: Double? = null,

    @Column(name = "unit",     nullable = false)
    var unit: String
)
