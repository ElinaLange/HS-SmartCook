package hsflensburg.smartcook.backend.recipe


import org.springframework.data.jpa.repository.JpaRepository
interface TagRepository : JpaRepository<Tag, Long> {
    fun findByName(name: String): Tag?
}