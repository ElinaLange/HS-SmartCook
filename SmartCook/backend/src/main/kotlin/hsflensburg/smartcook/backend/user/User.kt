package hsflensburg.smartcook.backend.user

import hsflensburg.smartcook.backend.recipe.Recipe
import jakarta.persistence.*
import java.util.*

@Entity
@Table(name = "users")
class User(
    @Id @GeneratedValue(strategy = GenerationType.UUID)
    val id: UUID? = null,
    var username: String,
    var email: String,
    var password: String,
    var role: String = "USER",
    var avatarUrl: String? = null,

    @OneToMany(
        mappedBy = "author",
        cascade = [CascadeType.REMOVE],
        orphanRemoval = true
    )
    var recipes: MutableList<Recipe> = mutableListOf(),

    @ManyToMany
    @JoinTable(
        name = "user_favorite_recipes",
        joinColumns = [JoinColumn(name = "user_id")],
        inverseJoinColumns = [JoinColumn(name = "recipe_id")]
    )
    var favoriteRecipes: MutableSet<Recipe> = mutableSetOf()

) {
    override fun equals(other: Any?): Boolean =
        this === other || (other is User && this.id != null && this.id == other.id)

    override fun hashCode(): Int =
        id?.hashCode() ?: 0

    @PreRemove
    private fun unlinkFavorites() {
        favoriteRecipes.forEach { recipe ->
            recipe.favoritedBy.remove(this)
        }
        favoriteRecipes.clear()
    }
}
