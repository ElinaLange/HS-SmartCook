package hsflensburg.smartcook.backend.image

import hsflensburg.smartcook.backend.recipe.RecipeService
import hsflensburg.smartcook.backend.user.UserRepository
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.core.io.UrlResource
import org.springframework.http.HttpHeaders
import org.springframework.http.HttpStatus
import org.springframework.http.MediaType
import org.springframework.http.ResponseEntity
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.security.core.userdetails.UserDetails
import org.springframework.web.bind.annotation.*
import org.springframework.web.multipart.MultipartFile
import org.springframework.web.server.ResponseStatusException
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.Paths
import java.util.*

@RestController
@RequestMapping("/api/images")
class ImageController @Autowired constructor(
    private val storageService: ImageStorageService,
    private val recipeService: RecipeService,
    private val userRepository: UserRepository
) {

    @PostMapping("/upload/recipe")
    fun uploadRecipeImage(
        @RequestParam("file") file: MultipartFile,
        @RequestParam("recipeId") recipeId: UUID
    ): ResponseEntity<Map<String, String>> {
        if (file.isEmpty) {
            return ResponseEntity.badRequest().body(mapOf("error" to "No file uploaded"))
        }
        if (file.size > 100 * 1024 * 1024) {
            return ResponseEntity
                .status(413)
                .body(mapOf("error" to "File too large. Maximum 100 MB"))
        }

        val imagePath = storageService.store(file)
        recipeService.updateRecipeImage(recipeId, imagePath)

        return ResponseEntity.ok(
            mapOf(
                "imageUrl" to imagePath,
                "message" to "Recipe image successfully uploaded with path ${imagePath}"
            )
        )
    }

    @PostMapping("/upload/user")
    fun uploadUserAvatar(
        @RequestParam("file") file: MultipartFile,
        @RequestParam("userId") userId: UUID,
        @AuthenticationPrincipal principal: UserDetails
    ): ResponseEntity<Map<String, String>> {
        if (file.isEmpty) return ResponseEntity.badRequest().body(mapOf("error" to "No file uploaded"))
        if (file.size > 100 * 1024 * 1024) return ResponseEntity.status(413)
            .body(mapOf("error" to "File too large. Maximum 100 MB"))

        // 🔐 Sicherheitscheck: nur eigener Avatar oder ADMIN
        val me = userRepository.findByUsername(principal.username)
            ?: throw ResponseStatusException(HttpStatus.NOT_FOUND, "Current user not found")
        if (me.role != "ADMIN" && me.id != userId) {
            throw ResponseStatusException(HttpStatus.FORBIDDEN, "You may only upload your own avatar")
        }

        val imagePath = storageService.store(file)

        // Avatar am User setzen
        val user = userRepository.findById(userId)
            .orElseThrow { ResponseStatusException(HttpStatus.NOT_FOUND, "User $userId not found") }
        user.avatarUrl = imagePath
        userRepository.save(user)

        return ResponseEntity.ok(
            mapOf(
                "imageUrl" to imagePath,
                "message" to "User avatar uploaded with path $imagePath"
            )
        )
    }


    // Optional: individuelles Bild ausliefern, falls du nicht über static-resources gehst
    @GetMapping("/{filename:.+}")
    fun getImage(@PathVariable filename: String): ResponseEntity<Any> {
        val uploadDir = Paths.get(storageService.uploadDir).toAbsolutePath().normalize()
        val file: Path = uploadDir.resolve(filename).normalize()

        if (!file.startsWith(uploadDir) || !Files.exists(file)) {
            return ResponseEntity.notFound().build()
        }
        val resource = UrlResource(file.toUri())
        val contentType = Files.probeContentType(file) ?: "application/octet-stream"
        return ResponseEntity.ok()
            .contentType(MediaType.parseMediaType(contentType))
            .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"$filename\"")
            .body(resource)
    }
}
