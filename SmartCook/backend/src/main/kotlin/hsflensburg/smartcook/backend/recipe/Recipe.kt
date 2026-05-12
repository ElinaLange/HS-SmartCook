package hsflensburg.smartcook.backend.recipe

import hsflensburg.smartcook.backend.user.User
import jakarta.persistence.*
import java.util.*

@Entity
@Table(name = "recipes")
class Recipe(

    @Id @GeneratedValue(strategy = GenerationType.UUID)
    val id: UUID? = null,

    var title: String,
    var description: String,

    /** Image-URL */
    var imageUrl: String? = null,

    /** Tags to Filter/Search */
    @ManyToMany(cascade = [CascadeType.PERSIST])
    @JoinTable(
        name = "recipe_tags",
        joinColumns = [JoinColumn(name = "recipe_id")],
        inverseJoinColumns = [JoinColumn(name = "tag_id")]
    )
    var tags: MutableSet<Tag> = mutableSetOf(),

    /** Favorite*/
    @ManyToMany(mappedBy = "favoriteRecipes")
    var favoritedBy: MutableSet<User> = mutableSetOf(),

    /** Wer hat’s angelegt? */
    @ManyToOne
    @JoinColumn(name = "author_id")
    var author: User? = null,

    /** Raw Text-Input for parsing */
    @Lob
    var instructionsText: String? = null,

    /** URL, auf die wir zugreifen und parsen */
    var instructionsUrl: String? = null,

    /**
     * Zutatenliste: Name + Menge + Einheit
     * In der DB-Tabelle `recipe_ingredients` mit Spalten:
     *   recipe_id | name | quantity | unit
     */
    @ElementCollection
    @CollectionTable(
        name = "recipe_ingredients",
        joinColumns = [JoinColumn(name = "recipe_id")]
    )
    var ingredients: MutableList<RecipeIngredient> = mutableListOf(),


    @ElementCollection
    @CollectionTable(
        name = "recipe_step_actions",
        joinColumns = [JoinColumn(name = "recipe_id")]
    )
    @OrderColumn(name = "position")
    var stepActions: MutableList<RecipeStepAction> = mutableListOf()

) {
    override fun equals(other: Any?): Boolean =
        this === other || (other is Recipe && this.id != null && this.id == other.id)

    override fun hashCode(): Int =
        id?.hashCode() ?: 0

    @PreRemove
    private fun unlinkFromUsers() {
        favoritedBy.forEach { user ->
            user.favoriteRecipes.remove(this)
        }
        favoritedBy.clear()
    }
}
