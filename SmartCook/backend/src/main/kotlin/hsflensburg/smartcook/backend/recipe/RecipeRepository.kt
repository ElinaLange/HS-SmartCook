package hsflensburg.smartcook.backend.recipe

import org.springframework.data.jpa.repository.JpaRepository
import java.util.*

interface RecipeRepository : JpaRepository<Recipe, UUID>