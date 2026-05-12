package hsflensburg.smartcook.backend.recipe

import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.*
import org.springframework.web.server.ResponseStatusException

@RestController
@RequestMapping("/api/tags")
class TagController(private val tagRepository: TagRepository) {

    @GetMapping
    fun findAll() = tagRepository.findAll()

    @GetMapping("/{id}")
    fun findById(@PathVariable id: Long) =
        tagRepository.findById(id)
            .orElseThrow { ResponseStatusException(HttpStatus.NOT_FOUND, "Tag $id not found") }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    fun create(@RequestBody tag: Tag) = tagRepository.save(tag)

    @PutMapping("/{id}")
    fun update(@PathVariable id: Long, @RequestBody updated: Tag): Tag {
        val existing = tagRepository.findById(id)
            .orElseThrow { ResponseStatusException(HttpStatus.NOT_FOUND, "Tag $id not found") }
        existing.name = updated.name
        return tagRepository.save(existing)
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    fun delete(@PathVariable id: Long) {
        if (!tagRepository.existsById(id))
            throw ResponseStatusException(HttpStatus.NOT_FOUND, "Tag $id not found")
        tagRepository.deleteById(id)
    }
}