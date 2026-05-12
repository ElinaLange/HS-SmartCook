package hsflensburg.smartcook.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import getToken
import hsflensburg.smartcook.AppEvents
import hsflensburg.smartcook.UiEvent
import hsflensburg.smartcook.baseUrl
import hsflensburg.smartcook.client.RecipesClient
import hsflensburg.smartcook.dto.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import hsflensburg.smartcook.readFileData
import io.ktor.utils.io.errors.*
import kotlinx.coroutines.launch

class RecipesViewModel() : ViewModel() {

    private val client = RecipesClient(baseUrl)

    private val _recipes = MutableStateFlow<List<RecipeDTO>>(emptyList())
    val recipes: StateFlow<List<RecipeDTO>> = _recipes.asStateFlow()

    private val _selected = MutableStateFlow<RecipeDTO?>(null)
    val selected: StateFlow<RecipeDTO?> = _selected.asStateFlow()

    private val _portions = MutableStateFlow(1)
    val portions: StateFlow<Int> = _portions.asStateFlow()

    private val _error = MutableStateFlow<Throwable?>(null)
    val error: StateFlow<Throwable?> = _error.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    private val _userRecipes = MutableStateFlow<List<RecipeDTO>>(emptyList())
    val userRecipes: StateFlow<List<RecipeDTO>> = _userRecipes.asStateFlow()

    private val _draftRecipe = MutableStateFlow<CreateRecipeRequest?>(null)
    val draftRecipe: CreateRecipeRequest? get() = _draftRecipe.value

    private val _loading = MutableStateFlow(false)
    val loading: StateFlow<Boolean> = _loading.asStateFlow()

    fun loadRecipes(context: Any) {
        val token = getToken(context)
        if (token.isNullOrBlank()) {
            _errorMessage.value = "Not authenticated"
            return
        }
        viewModelScope.launch {
            _loading.value = true
            try {
                _recipes.value = client.getAllRecipes(token)
                _error.value = null
                _errorMessage.value = null
            } catch (t: Throwable) {
                val msg = ErrorMapper.toUserMessage(t)
                _error.value = t
                _errorMessage.value = msg
                //AppEvents.emit(UiEvent.ShowSnackbar(msg))
            } finally {
                _loading.value = false
            }
        }
    }

    fun loadUserRecipes(userId: String) {
        viewModelScope.launch {
            _userRecipes.value = _recipes.value.filter { it.authorId == userId }
        }
    }

    fun getRecipeById(id: String): RecipeDTO? {
        return recipes.value.find { it.id == id }
    }

    fun setPortions(p: Int) {
        _portions.value = p
    }

    fun fetchRecipe(
        context: Any,
        url: String,
        onResult: (CreateRecipeRequest?, String?) -> Unit
    ) {
        val token = getToken(context)
        if (token.isNullOrBlank()) {
            _errorMessage.value = "Not authenticated"
            onResult(null, "Not authenticated")
            return
        }

        viewModelScope.launch {
            try {
                val fetchedRecipe = client.fetchRecipe(token,url)
                onResult(fetchedRecipe, null)
            } catch (t: Throwable) {
                val msg = ErrorMapper.toUserMessage(t)
                if (msg.isNotBlank()){
                    onResult(null, msg)
                }
                _error.value = t
                //_errorMessage.value = msg
                onResult(null, msg)
                //AppEvents.emit(UiEvent.ShowSnackbar("Failed to load recipes ${msg}"))
            }
        }
    }

    fun modifyRecipeWithCategory(
        context: Any,
        recipe: CreateRecipeRequest,
        keyword: String,
        onResult: (CreateRecipeRequest?, String?) -> Unit
    ) {
        val token = getToken(context)
        if (token.isNullOrBlank()) {
            val msg = "Not authenticated"
            _errorMessage.value = msg
            AppEvents.emit(UiEvent.ShowSnackbar(msg))
            onResult(null, msg)
            return
        }

        viewModelScope.launch {
            try {
                val result = client.modifyWithAi(recipe, keyword, token)
                AppEvents.emit(UiEvent.ShowSnackbar("AI modification successful"))
                onResult(result, null)
            } catch (t: Throwable) {
                val msg = ErrorMapper.toUserMessage(t)
                _errorMessage.value = "AI modification failed: \n ${msg}"
                onResult(null, msg)
            }
        }
    }

    fun loadRecipeById(context: Any, id: String) {
        val token = getToken(context)
        if (token.isNullOrBlank()) {
            _errorMessage.value = "Not authenticated"
            return
        }
        viewModelScope.launch {
            try {
                _selected.value = client.getRecipeById(id, token)
                _error.value = null
                _errorMessage.value = null
            } catch (t: Throwable) {
                _error.value = t
                _errorMessage.value = "Could not load recipe: ${t.message}"
                AppEvents.emit(UiEvent.ShowSnackbar("Could not load recipe: ${t.message}"))
            }
        }
    }

    fun createRecipe(
        context: Any,
        title: String,
        description: String,
        authorId: String,
        imageUrl: String? = null,
        tags: Set<String> = emptySet(),
        instructionsText: String? = null,
        instructionsUrl: String? = null,
        ingredients: List<RecipeIngredientRequest> = emptyList(),
        stepActionRequests: List<StepActionRequest> = emptyList(),
        onResult: (Boolean, String) -> Unit
    ) {
        val token = getToken(context)
        if (token.isNullOrBlank()) {
            onResult(false, "Not authenticated")
            return
        }
        viewModelScope.launch {
            try {
                client.createRecipe(
                    token, title, description, authorId,
                    imageUrl, tags, instructionsText,
                    instructionsUrl, ingredients,stepActionRequests
                )
                onResult(true, "Recipe created")
                loadRecipes(context)
            } catch (t: Throwable) {
                onResult(false, "Error creating recipe: ${t.message}")
            }
        }
    }

    fun createRecipeWithImage(
        context: Any,
        title: String,
        description: String,
        authorId: String,
        pickedPath: String?,
        existingImageUrl: String?,
        tags: Set<String>,
        instructionsText: String?,
        instructionsUrl: String? = null,
        ingredients: List<RecipeIngredientRequest>,
        stepActions: List<StepActionRequest>,
        onResult: (Boolean, String) -> Unit
    ) {
        val token = getToken(context).takeIf { !it.isNullOrBlank() }
            ?: return onResult(false, "Not authenticated")

        viewModelScope.launch {
            try {
                val created = client.createRecipe(
                    token, title, description, authorId,
                    null, tags, instructionsText, instructionsUrl,
                    ingredients, stepActions
                )

                var finalImageUrl: String? = null
                var imageWarning: String? = null

                // 1) Upload
                if (pickedPath != null) {
                    try {
                        val (bytes, fileName) = readFileData(pickedPath, context)
                        val resp = client.uploadRecipeImage(token, bytes, fileName, created.id)
                        if (resp.imageUrl.isNullOrBlank()) {
                            throw IOException("Upload returned no image URL")
                        }
                        finalImageUrl = resp.imageUrl
                    } catch (t: Throwable) {
                        imageWarning = "Image upload failed: ${ErrorMapper.toUserMessage(t)}"
                    }
                } else if (!existingImageUrl.isNullOrBlank()) {
                    finalImageUrl = existingImageUrl
                }

                // 2) Rezept mit Bild-URL aktualisieren (falls vorhanden)
                if (!finalImageUrl.isNullOrBlank()) {
                    try {
                        client.updateRecipe(
                            id = created.id,
                            token = token,
                            title = title,
                            description = description,
                            imageUrl = finalImageUrl,
                            tags = tags,
                            instructionsText = instructionsText,
                            instructionsUrl = instructionsUrl,
                            ingredients = ingredients,
                            stepActions = stepActions
                        )
                    } catch (t: Throwable) {
                        imageWarning = "Recipe updated but attaching image failed: ${ErrorMapper.toUserMessage(t)}"
                    }
                }

                // 3) Ergebnis-Meldung
                val msg = buildString {
                    append("Recipe created")
                    when {
                        pickedPath != null && finalImageUrl != null -> append(" with image")
                        pickedPath != null && finalImageUrl == null -> append(" (image upload failed)")
                        !existingImageUrl.isNullOrBlank() -> append(" (image URL kept)")
                    }
                }

                onResult(true, imageWarning ?: msg)
                AppEvents.emit(UiEvent.ShowSnackbar(imageWarning ?: "Recipe created successfully"))
                loadRecipes(context)
            } catch (e: Throwable) {
                onResult(false, ErrorMapper.toUserMessage(e))
                AppEvents.emit(UiEvent.ShowSnackbar(ErrorMapper.toUserMessage(e)))
            }
        }
    }

//    fun createRecipeWithImage(
//        context: Any,
//        title: String,
//        description: String,
//        authorId: String,
//        pickedPath: String?,
//        existingImageUrl: String?,
//        tags: Set<String>,
//        instructionsText: String?,
//        instructionsUrl: String? = null,
//        ingredients: List<RecipeIngredientRequest>,
//        stepActions: List<StepActionRequest>,
//        onResult: (Boolean, String) -> Unit
//    ) {
//        val token = getToken(context).takeIf { !it.isNullOrBlank() }
//            ?: return onResult(false, "Not authenticated")
//
//        viewModelScope.launch {
//            try {
//                val created: RecipeDTO = client.createRecipe(
//                    token, title, description, authorId,
//                    null, tags, instructionsText, instructionsUrl,
//                    ingredients, stepActions
//                )
//                var finalImageUrl: String? = null
//
//                if (pickedPath != null) {
//                    val (bytes, fileName) = readFileData(pickedPath, context)
//                    val resp = client.uploadRecipeImage(token, bytes, fileName, created.id)
//                    finalImageUrl = resp.imageUrl
//                } else if (!existingImageUrl.isNullOrBlank()) {
//                    finalImageUrl = existingImageUrl
//                }
//
//                if (!finalImageUrl.isNullOrBlank()) {
//                    client.updateRecipe(
//                        id = created.id,
//                        token = token,
//                        title = title,
//                        description = description,
//                        imageUrl = finalImageUrl,
//                        tags = tags,
//                        instructionsText = instructionsText,
//                        instructionsUrl = instructionsUrl,
//                        ingredients = ingredients,
//                        stepActions = stepActions
//                    )
//                }
//
//                onResult(true, buildString {
//                    append("Recipe created")
//                    when {
//                        pickedPath != null -> append(" with image")
//                        !existingImageUrl.isNullOrBlank() -> append(" (image URL kept)")
//                    }
//                })
//                AppEvents.emit(UiEvent.ShowSnackbar("Recipe created successfully"))
//                loadRecipes(context)
//            } catch (t: Throwable) {
//                val msg = ErrorMapper.toUserMessage(t)
//                onResult(false, msg)
//            }
//        }
//    }

    fun updateRecipeWithImage(
        context: Any,
        id: String,
        title: String,
        description: String,
        pickedPath: String?,
        existingImageUrl: String?,
        tags: Set<String>,
        instructionsText: String?,
        ingredients: List<RecipeIngredientRequest>,
        stepActions: List<StepActionRequest>,
        onResult: (Boolean, String) -> Unit
    ) {
        val token = getToken(context).takeIf { !it.isNullOrBlank() }
            ?: return onResult(false, "Not authenticated")

        viewModelScope.launch {
            try {
                val imageUrlToSend: String? = if (pickedPath != null) {
                    val (bytes, fileName) = readFileData(pickedPath, context)
                    val resp = client.uploadRecipeImage(token, bytes, fileName, id)
                    resp.imageUrl
                } else {
                    existingImageUrl
                }

                client.updateRecipe(
                    id, token,
                    title, description,
                    imageUrlToSend, tags, instructionsText, null, ingredients, stepActions
                )
                onResult(true, "Updated${if (pickedPath!=null) " with new image" else ""}")
                AppEvents.emit(UiEvent.ShowSnackbar("Recipe updated successfully"))
                loadRecipes(context)
            } catch (t: Throwable) {
                val msg = ErrorMapper.toUserMessage(t)
                onResult(false, msg)
            }
        }
    }

    fun updateRecipe(
        context: Any,
        id: String,
        title: String,
        description: String,
        imageUrl: String? = null,
        tags: Set<String> = emptySet(),
        instructionsText: String? = null,
        instructionsUrl: String? = null,
        ingredients: List<RecipeIngredientRequest> = emptyList(),
        stepActionRequests: List<StepActionRequest> = emptyList(),
        onResult: (Boolean, String) -> Unit
    ) {
        val token = getToken(context)
        if (token.isNullOrBlank()) {
            onResult(false, "Not authenticated")
            return
        }
        viewModelScope.launch {
            try {
                val updated = client.updateRecipe(
                    id, token, title, description,
                    imageUrl, tags, instructionsText,
                    instructionsUrl, ingredients, stepActionRequests
                )
                if (updated != null) {
                    onResult(true, "Recipe updated")
                    loadRecipes(context)
                } else {
                    onResult(false, "Recipe not found")
                }
            } catch (t: Throwable) {
                onResult(false, "Error updating recipe: ${t.message}")
            }
        }
    }

    fun deleteRecipe(
        context: Any,
        id: String,
        onResult: (Boolean, String) -> Unit
    ) {
        val token = getToken(context)
        if (token.isNullOrBlank()) {
            onResult(false, "Not authenticated")
            return
        }
        viewModelScope.launch {
            try {
                val success = client.deleteRecipe(id, token)
                onResult(success, if (success) "Recipe deleted" else "Deletion failed")
                if (success) loadRecipes(context)
                AppEvents.emit(UiEvent.ShowSnackbar( "Recipe deleted successfully"))
            } catch (t: Throwable) {
                onResult(false, "Error deleting recipe: ${t.message}")
                //AppEvents.emit(UiEvent.ShowSnackbar("Error deleting recipe: ${t.message}"))
            }
        }
    }

    fun ensureStepIdsIfNeeded(
        context: Any,
        recipeId: String,
        onReady: (RecipeDTO) -> Unit,
        onError: (String) -> Unit = {}
    ) {
        val token = getToken(context)
        if (token.isNullOrBlank()) {
            onError("Not authenticated")
            return
        }

        viewModelScope.launch {
            try {
                // 1) Rezept non-null besorgen
                val recipe: RecipeDTO = getRecipeById(recipeId) ?: run {
                    val loaded = client.getRecipeById(recipeId, token)
                    // in den State übernehmen
                    _recipes.value = _recipes.value.filterNot { it.id == recipeId } + loaded
                    loaded
                }

                // 2) Wenn schon alle IDs da → fertig
                if (recipe.stepActions.all { it.id != null }) {
                    onReady(recipe)
                    return@launch
                }

                // 3) IDs fehlen → einmaliges Update (Backend vergibt UUIDs)
                client.updateRecipe(
                    id = recipe.id,
                    token = token,
                    title = recipe.title,
                    description = recipe.description,
                    imageUrl = recipe.imageUrl,
                    tags = recipe.tags,
                    instructionsText = recipe.instructionsText,
                    instructionsUrl = recipe.instructionsUrl,
                    ingredients = recipe.ingredients,
                    // !!! Parametername im Client ist stepActions (nicht stepActionRequests)
                    stepActions = recipe.stepActions.map {
                        StepActionRequest(
                            instruction = it.instruction,
                            action = it.action,
                            ingredient = it.ingredient,
                            quantity = it.quantity,
                            unit = it.unit,
                            id = it.id,
                            timeMinSec   = it.timeMinSec,
                            timeMaxSec   = it.timeMaxSec,
                            temperatureC = it.temperatureC,
                            needsTimer   = it.needsTimer
                        )
                    }
                )

                // 4) Frisch laden und State updaten
                val fresh: RecipeDTO = client.getRecipeById(recipeId, token)
                _recipes.value = _recipes.value.map { if (it.id == recipeId) fresh else it }
                if (_selected.value?.id == recipeId) _selected.value = fresh

                onReady(fresh)
            } catch (t: Throwable) {
                onError("Update failed: ${t.message}")
            }
        }
    }


    fun clearError() {
        _error.value = null
        _errorMessage.value = null
    }

    fun setDraftRecipe(recipe: CreateRecipeRequest?) {
        _draftRecipe.value = recipe
    }

    fun setSelected(recipe: RecipeDTO) {
        _selected.value = recipe
        _portions.value = 1
    }

    fun clearSelected() {
        _selected.value = null
        _portions.value = 1
    }
}
