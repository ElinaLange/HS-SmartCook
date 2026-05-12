package hsflensburg.smartcook.backend.recipe.mapper

import hsflensburg.smartcook.backend.recipe.Recipe
import hsflensburg.smartcook.dto.RecipeDTO
import hsflensburg.smartcook.dto.RecipeIngredientRequest
import hsflensburg.smartcook.dto.StepActionRequest

fun Recipe.toDto(): RecipeDTO =
    RecipeDTO(
        id               = this.id!!.toString(),
        title            = this.title,
        description      = this.description,
        imageUrl         = this.imageUrl,
        tags             = this.tags.map { it.name }.toSet(),
        authorId         = this.author?.id?.toString() ?: "",
        instructionsText = this.instructionsText,
        instructionsUrl  = this.instructionsUrl,
        ingredients      = this.ingredients.map { ing ->
            RecipeIngredientRequest(
                name     = ing.name,
                quantity = ing.quantity,
                unit     = ing.unit
            )
        },
        stepActions = this.stepActions.map {
            StepActionRequest(
                instruction = it.instruction,
                action = it.action,
                ingredient = it.ingredient,
                quantity = it.quantity,
                unit = it.unit,
                id = it.key.toString(),
                timeMinSec   = it.timeMinSec,
                timeMaxSec   = it.timeMaxSec,
                temperatureC = it.temperatureC,
                needsTimer   = it.needsTimer
            )
        }
    )