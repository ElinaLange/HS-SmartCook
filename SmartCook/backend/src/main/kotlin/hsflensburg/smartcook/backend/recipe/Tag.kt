package hsflensburg.smartcook.backend.recipe

import com.fasterxml.jackson.annotation.JsonCreator
import jakarta.persistence.*

@Entity
@Table(name = "tags")
class Tag(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,

    @Column(nullable = false, unique = true)
    var name: String,

    @ManyToMany(mappedBy = "tags")
    var recipes: MutableSet<Recipe> = mutableSetOf()
) {
    protected constructor(): this(null, "")
}
