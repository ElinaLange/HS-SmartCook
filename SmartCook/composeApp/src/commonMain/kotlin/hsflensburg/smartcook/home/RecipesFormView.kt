package hsflensburg.smartcook.home

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll

import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.BorderStroke
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.shape.CircleShape


import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import getContext
import hsflensburg.smartcook.*
import hsflensburg.smartcook.dto.CreateRecipeRequest
import hsflensburg.smartcook.dto.RecipeIngredientRequest
import hsflensburg.smartcook.dto.StepActionRequest
import hsflensburg.smartcook.viewmodel.RecipesViewModel
import kotlinx.coroutines.launch


@Composable
fun RecipesFormView(
    recipe: CreateRecipeRequest,
    recipeId: String? = null,
    authorId: String,
    viewModel: RecipesViewModel,
    navController: NavController,
    showSnackbar: (String) -> Unit
) {
    val context = getContext()

    var title by remember { mutableStateOf(recipe.title) }
    var description by remember { mutableStateOf(recipe.description) }
    var imageUrl by remember { mutableStateOf(recipe.imageUrl ?: "") }
    var tagsText by remember { mutableStateOf(recipe.tags.joinToString(",")) }
    var instructionsText by remember { mutableStateOf(recipe.instructionsText ?: "") }

    // Simple ingredient input
    var ingredients by remember { mutableStateOf(recipe.ingredients.toMutableList()) }

    var newIngredientName by remember { mutableStateOf("") }
    var newIngredientQty by remember { mutableStateOf("") }
    var newIngredientUnit by remember { mutableStateOf("") }

    var stepActions by remember { mutableStateOf(recipe.stepActions.toMutableList()) }
    var newStepInstruction by remember { mutableStateOf("") }
    var newStepAction by remember { mutableStateOf("") }
    var newStepIngredient by remember { mutableStateOf("") }
    var newStepQty by remember { mutableStateOf("") }
    var newStepUnit by remember { mutableStateOf("") }

    var pickedPath by remember { mutableStateOf<String?>(null) }
    var pickerRequested by remember { mutableStateOf(false) }

    var message by remember { mutableStateOf<String?>(null) }
    var keyword by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }
    var isSaving by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    val isOffline = errorMessage?.contains("internet", ignoreCase = true) == true

    val canEditFields = (recipeId == null) || (recipe.authorId == authorId)

    val scrollState = rememberScrollState()

    fun String.fileNameOrLastSegment(): String =
        substringAfterLast('/').ifBlank { this }

    Scaffold { padding ->
        Box(Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(scrollState)
                    .padding(padding),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            )
            {
                AiPanel(
                    keyword = keyword,
                    onKeywordChange = { keyword = it },
                    isLoading = isLoading,
                    onApply = {
                        if (keyword.isBlank()) return@AiPanel
                        isLoading = true
                        errorMessage = null

                        viewModel.modifyRecipeWithCategory(
                            context = context,
                            recipe = recipe,
                            keyword = keyword,
                        ) { result, err ->
                            isLoading = false
                            if (result != null) {
                                try {
                                    val withAuthor = result.copy(authorId = authorId)
                                    viewModel.clearSelected()
                                    viewModel.setDraftRecipe(withAuthor)
                                    navController.navigate(RecipesFormPage)
                                } catch (e: Exception) {
                                    errorMessage = "Failed to parse AI result: ${e.message}"
                                }
                            } else {
                                errorMessage = err ?: "AI request failed. Please try again."
                            }
                        }
                    }
                )

                Spacer(Modifier.height(8.dp))

                errorMessage?.let { msg ->
                    InlineErrorBanner(
                        message = msg,
                        onRetry = {
                            if (!isLoading) {
                                isLoading = true
                                viewModel.modifyRecipeWithCategory(context, recipe, keyword) { result, err ->
                                    isLoading = false
                                    if (result != null) {
                                        val withAuthor = result.copy(authorId = authorId)
                                        viewModel.clearSelected()
                                        viewModel.setDraftRecipe(withAuthor)
                                        navController.navigate(RecipesFormPage)
                                    } else {
                                        errorMessage = err ?: "AI request failed. Please try again."
                                    }
                                }
                            }
                        }
                    )
                }

                if (!canEditFields) {
                    InfoBanner(
                        title = "Locked (foreign recipe)",
                        text  = "You cannot change this original directly. Apply an AI modifier above – then a separate, editable copy will be created for you.",
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Spacer(Modifier.height(8.dp))
                }


                Text(
                    if (recipeId != null) "Change recipe" else "Create recipe",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.SemiBold
                )
                // ===== BASICS =====
                SectionCard(title = "Basics") {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("Title") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        enabled = canEditFields,
                        readOnly = !canEditFields
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "Recipe ID: ${recipeId ?: "— new recipe —"}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(Modifier.height(8.dp))

                    OutlinedTextField(
                        value = description,
                        onValueChange = { description = it },
                        label = { Text("Description") },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = canEditFields,
                        readOnly = !canEditFields
                    )
                    Spacer(Modifier.height(8.dp))
                    Column {
                        OutlinedButton(
                            onClick = { pickerRequested = true },
                            enabled = canEditFields && !isLoading,
                            shape = MaterialTheme.shapes.large,
                        ) {
                            Text(if (imageUrl.isNotBlank()) "Change image" else "Select image")
                        }

                    }
                    if (pickerRequested) {
                        FilePicker { path ->
                            pickerRequested = false
                            pickedPath = path

                            if (IS_ANDROID && path != null &&
                                !path.startsWith("content://") &&
                                !path.startsWith("file://")
                            ) {
                                pickedPath = null
                                AppEvents.emit(UiEvent.ShowSnackbar(
                                        "Please select the image from the gallery/photos - not from 'Files/Recents'."
                                    ))
                            }
                        }
                    }

                    Spacer(Modifier.height(8.dp))

                    OutlinedTextField(
                        value = imageUrl,
                        onValueChange = { imageUrl = it },
                        label = { Text("Picture URL") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        enabled = canEditFields,
                        readOnly = !canEditFields,
                        supportingText = {
                            pickedPath?.let { path ->
                                Text(
                                    "Selected image: ${path.fileNameOrLastSegment()}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    )

                    Spacer(Modifier.height(8.dp))

                    OutlinedTextField(
                        value = tagsText,
                        onValueChange = { tagsText = it },
                        label = { Text("Tags (comma-separated)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text("e.g., Cake,Party,Summer") },
                        enabled = canEditFields,
                        readOnly = !canEditFields
                    )

                    Spacer(Modifier.height(8.dp))

                    OutlinedTextField(
                        value = instructionsText,
                        onValueChange = { instructionsText = it },
                        label = { Text("General notes (optional)") },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = canEditFields,
                        readOnly = !canEditFields
                    )
                }

                // ===== INGREDIENTS =====
                SectionCard(title = "Ingredients") {
                    ingredients.forEachIndexed { index, ingredient ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            val qty = ingredient.quantity
                            val hasQty = qty != null && qty != 0.0
                            val line = buildString {
                                append("• ")
                                if (hasQty) {
                                    val pretty =
                                        if (qty!! % 1.0 == 0.0) qty.toInt().toString() else String.format("%.1f", qty)
                                    append(pretty)
                                    ingredient.unit?.takeIf { it.isNotBlank() }?.let { append(" $it") }
                                    append(" ")
                                }
                                append(ingredient.name)
                            }
                            Text(line, modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodyLarge)
                            IconButton(
                                onClick = {
                                    if (!isLoading) ingredients =
                                        ingredients.toMutableList().also { it.removeAt(index) }
                                },
                                enabled = canEditFields
                            ) { Icon(Icons.Filled.Delete, contentDescription = "Remove ingredient") }
                        }
                    }

                    ElevatedCard(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.elevatedCardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant,
                            contentColor = MaterialTheme.colorScheme.onSurface
                        ),
                        shape = MaterialTheme.shapes.large,
                        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 2.dp),
                    ) {
                        Column(Modifier.padding(16.dp)) {
                            Text("Add Ingredient", style = MaterialTheme.typography.titleMedium)
                            Spacer(Modifier.height(4.dp))
                            Text(
                                "Add a base ingredient for this recipe.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            Spacer(Modifier.height(12.dp))

                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                OutlinedTextField(
                                    value = newIngredientName, onValueChange = { newIngredientName = it },
                                    label = { Text("Name *") },
                                    placeholder = { Text("e.g., Flour") },
                                    modifier = Modifier.weight(1f),
                                    singleLine = true
                                )
                                OutlinedTextField(
                                    value = newIngredientQty,
                                    onValueChange = {
                                        newIngredientQty =
                                            it.replace(',', '.').filter { ch -> ch.isDigit() || ch == '.' }
                                    },
                                    label = { Text("Qty *") },
                                    modifier = Modifier.widthIn(max = 70.dp),
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    supportingText = {
                                        if (newIngredientQty.isNotBlank() && newIngredientQty.toDoubleOrNull() == null)
                                            Text("Enter a number")
                                    }
                                )
                                OutlinedTextField(
                                    value = newIngredientUnit, onValueChange = { newIngredientUnit = it },
                                    label = { Text("Unit *") },
                                    modifier = Modifier.widthIn(max = 75.dp),
                                    singleLine = true
                                )
                            }

                            Spacer(Modifier.height(12.dp))
                            OutlinedButton(
                                enabled = canEditFields && !isLoading,
                                onClick = {
                                    val qty = newIngredientQty.toDoubleOrNull()
                                    if (newIngredientName.isNotBlank() && qty != null && newIngredientUnit.isNotBlank()) {
                                        ingredients = ingredients.toMutableList().apply {
                                            add(
                                                RecipeIngredientRequest(
                                                    newIngredientName.trim(),
                                                    qty,
                                                    newIngredientUnit.trim()
                                                )
                                            )
                                        }
                                        newIngredientName = ""; newIngredientQty = ""; newIngredientUnit = ""
                                    }
                                },
                                shape = MaterialTheme.shapes.large,
                            ) {
                                Icon(Icons.Filled.Add, contentDescription = null)
                                Spacer(Modifier.width(8.dp))
                                Text("Add ingredient")
                            }
                        }
                    }
                }

                // ===== STEPS =====
                SectionCard(title = "Steps") {

                    var highlightIndex by remember { mutableStateOf<Int?>(null) }
                    val scope = rememberCoroutineScope()

                    stepActions.forEachIndexed { index, sa ->
                        StepRowCard(
                            index = index,
                            total = stepActions.size,
                            instruction = sa.instruction,
                            action = sa.action,
                            ingredient = sa.ingredient,
                            quantity = sa.quantity,
                            unit = sa.unit,
                            canEditFields = canEditFields,
                            isActive = highlightIndex == index,
                            canMoveUp = !isLoading && index > 0,
                            canMoveDown = !isLoading && index < stepActions.size - 1,
                            onMoveUp = {
                                stepActions = stepActions.toMutableList().apply {
                                    add(index - 1, removeAt(index))
                                }
                                highlightIndex = index - 1
                                scope.launch {
                                    kotlinx.coroutines.delay(650)
                                    highlightIndex = null
                                }
                            },
                            onMoveDown = {
                                stepActions = stepActions.toMutableList().apply {
                                    add(index + 1, removeAt(index))
                                }
                                highlightIndex = index + 1
                                scope.launch {
                                    kotlinx.coroutines.delay(650)
                                    highlightIndex = null
                                }
                            },
                            onDelete = {
                                if (!isLoading) {
                                    stepActions = stepActions.toMutableList().also { it.removeAt(index) }
                                }
                            }
                        )

                        if (index < stepActions.lastIndex) Spacer(Modifier.height(8.dp))
                    }

                    Spacer(Modifier.height(12.dp))

                    ElevatedCard(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.elevatedCardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant,
                            contentColor = MaterialTheme.colorScheme.onSurface
                        ),
                        shape = MaterialTheme.shapes.large,
                        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 2.dp)
                    ) {
                        Column(Modifier.padding(16.dp)) {
                            Text("Add a Step", style = MaterialTheme.typography.titleMedium)
                            Spacer(Modifier.height(4.dp))
                            Text(
                                "Describe what to do. Optional fields help with scaling & automation.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            Spacer(Modifier.height(12.dp))
                            OutlinedTextField(
                                value = newStepInstruction, onValueChange = { newStepInstruction = it },
                                label = { Text("Instruction *") },
                                placeholder = { Text("e.g., Mix 100 g sugar with 2 eggs") },
                                modifier = Modifier.fillMaxWidth()
                            )

                            Spacer(Modifier.height(12.dp))
                            Text(
                                "Optional",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(Modifier.height(6.dp))
                            OutlinedTextField(
                                value = newStepAction, onValueChange = { newStepAction = it },
                                label = { Text("Action") },
                                placeholder = { Text("e.g., weigh, stir, chop") },
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true
                            )

                            Spacer(Modifier.height(8.dp))
                            OutlinedTextField(
                                value = newStepIngredient, onValueChange = { newStepIngredient = it },
                                label = { Text("Ingredient") },
                                placeholder = { Text("e.g., Sugar") },
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true
                            )

                            Spacer(Modifier.height(8.dp))
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                val qty = newStepQty.toDoubleOrNull()
                                OutlinedTextField(
                                    value = newStepQty,
                                    onValueChange = {
                                        newStepQty = it.replace(',', '.').filter { ch -> ch.isDigit() || ch == '.' }
                                    },
                                    label = { Text("Quantity") },
                                    placeholder = { Text("e.g., 100") },
                                    modifier = Modifier.weight(1f),
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    supportingText = {
                                        if (newStepQty.isNotBlank() && qty == null) Text("Enter a number, e.g., 100 or 2.5")
                                    }
                                )
                                OutlinedTextField(
                                    value = newStepUnit, onValueChange = { newStepUnit = it },
                                    label = { Text("Unit") },
                                    placeholder = { Text("g, ml, tsp …") },
                                    modifier = Modifier.weight(1f),
                                    singleLine = true
                                )
                            }

                            Spacer(Modifier.height(12.dp))
                            OutlinedButton(
                                enabled = canEditFields && !isLoading,
                                onClick = {
                                    val qty = newStepQty.toDoubleOrNull()
                                    if (newStepInstruction.isNotBlank()) {
                                        stepActions = stepActions.toMutableList().apply {
                                            add(
                                                StepActionRequest(
                                                    instruction = newStepInstruction.trim(),
                                                    action = newStepAction.trim().ifBlank { null },
                                                    ingredient = newStepIngredient.trim().ifBlank { null },
                                                    quantity = qty,
                                                    unit = newStepUnit.trim().ifBlank { null }
                                                )
                                            )
                                        }
                                        newStepInstruction = ""; newStepAction = ""; newStepIngredient = ""
                                        newStepQty = ""; newStepUnit = ""
                                    }
                                },
                                shape = MaterialTheme.shapes.large
                            ) {
                                Icon(Icons.Filled.Add, contentDescription = null)
                                Spacer(Modifier.width(8.dp))
                                Text("Add step")
                            }
                        }
                    }
                }

                // ===== CANCEL / SAVE =====
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        enabled = !isLoading,
                        onClick = {
                            viewModel.clearSelected()
                            viewModel.setDraftRecipe(null)
                            navController.navigate(RecipesPage) {
                                popUpTo(RecipesPage) { inclusive = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        modifier = Modifier.weight(1f),
                        shape = MaterialTheme.shapes.extraLarge
                    ) {
                        Text("Cancel")
                    }

                    val canUpdateOriginal = (recipeId != null) && (recipe.authorId == authorId)
                    val canCreateNew      = (recipeId == null)

                    Button(
                        enabled = !isSaving && (canUpdateOriginal || canCreateNew),
                        onClick = {
                            if (isOffline) {
                                showSnackbar("No internet connection.")
                                return@Button
                            }
                            isSaving = true
                            if (recipeId != null) {
                                if (recipe.authorId != authorId) {
                                    isSaving = false
                                    showSnackbar("You cannot change the original. Please use AI modifier to create your own copy.")
                                    return@Button
                                }
                                viewModel.updateRecipeWithImage(
                                    context = context,
                                    id = recipeId,
                                    title = title,
                                    description = description,
                                    pickedPath = pickedPath,
                                    existingImageUrl = recipe.imageUrl,
                                    tags = tagsText.split(",").map(String::trim).filter(String::isNotBlank).toSet(),
                                    instructionsText = instructionsText.takeIf(String::isNotBlank),
                                    ingredients = ingredients,
                                    stepActions = stepActions
                                ) { success, msg ->
                                    message = msg
                                    isSaving = false
                                    if (success) {
                                        viewModel.clearSelected()
                                        viewModel.setDraftRecipe(null)
                                        navController.navigate(RecipesPage) {
                                            popUpTo(RecipesPage) { inclusive = true }
                                            launchSingleTop = true
                                            restoreState = true
                                        }
                                    } else {
                                        showSnackbar(msg)
                                    }
                                }
                            } else {
                                viewModel.createRecipeWithImage(
                                    context = context,
                                    title = title,
                                    description = description,
                                    authorId = authorId,
                                    pickedPath = pickedPath,
                                    existingImageUrl = recipe.imageUrl,
                                    tags = tagsText.split(",").map(String::trim).filter(String::isNotBlank).toSet(),
                                    instructionsText = instructionsText.takeIf(String::isNotBlank),
                                    ingredients = ingredients,
                                    stepActions = stepActions
                                ) { success, msg ->
                                    message = msg
                                    isSaving = false
                                    if (success) {
                                        viewModel.clearSelected()
                                        viewModel.setDraftRecipe(null)
                                        navController.navigate(RecipesPage) {
                                            popUpTo(RecipesPage) { inclusive = true }
                                            launchSingleTop = true
                                            restoreState = true
                                        }
                                    } else {
                                        AppEvents.emit(UiEvent.ShowSnackbar(msg))
                                    }
                                }
                            }
                        },
                        modifier = Modifier.weight(1f),
                        shape = MaterialTheme.shapes.extraLarge,
                        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp)
                    ) {
                        AnimatedContent(
                            targetState = isSaving,
                            label = "save-loading"
                        ) { loading: Boolean ->
                            if (loading) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(18.dp),
                                        strokeWidth = 2.dp
                                    )
                                    Text(if (recipeId != null) "Updating…" else "Saving…")
                                }
                            } else {
                                Text(if (recipeId != null) "Update recipe" else "Save recipe")
                            }
                        }
                    }
                }
            }
            BlockingLoader(
                show = isLoading,
                title = "Applying AI changes…",
                message = "This can take a little while. Please review the modified recipe carefully – AI can be wrong."
            )
        }
    }
}

@Composable
private fun SectionCard(
    title: String,
    description: String? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    ElevatedCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.elevatedCardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.elevatedCardElevation(2.dp)
    ) {
        Column(Modifier.padding(16.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            if (description != null) {
                Spacer(Modifier.height(4.dp))
                Text(description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Spacer(Modifier.height(12.dp))
            content()
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SuggestionChips(
    suggestions: List<String>,
    onClick: (String) -> Unit
) {
    ProvideTextStyle(MaterialTheme.typography.labelSmall) {
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            suggestions.forEach { s ->
                SuggestionChip(
                    onClick = { onClick(s) },
                    label = { Text(s) },
                    colors = SuggestionChipDefaults.suggestionChipColors(
                        containerColor = MaterialTheme.colorScheme.surface,
                        labelColor = MaterialTheme.colorScheme.onSurface
                    ),
                    shape = MaterialTheme.shapes.large
                )
            }
        }
    }
}

@Composable
private fun AiPanel(
    keyword: String,
    onKeywordChange: (String) -> Unit,
    isLoading: Boolean,
    onApply: () -> Unit
) {
    SectionCard(
        title = "AI Modifiers",
        description = "Tell SmartCook how to transform this recipe. Examples: “Translate to English”, “Vegan”, “Gluten-free”, “Halal”."
    ) {
        // Quick suggestions
        SuggestionChips(
            suggestions = listOf(
                "English language", "German language",
                "Vegan", "Halal", "Lactose-free"
            ),
            onClick = onKeywordChange
        )

        Spacer(Modifier.height(12.dp))

        OutlinedTextField(
            value = keyword,
            onValueChange = onKeywordChange,
            label = { Text("Describe the change") },
            placeholder = { Text("e.g., “Vegan”, “Translate to English”, “Convert to US cups”…") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End
        ) {
            Button(
                enabled = !isLoading && keyword.isNotBlank(),
                onClick = onApply,
                shape = MaterialTheme.shapes.large
            ) {
                if (isLoading) {
                    CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp, color = MaterialTheme.colorScheme.onPrimary)
                    Spacer(Modifier.width(8.dp))
                }
                Text(if (isLoading) "Applying…" else "Apply")
            }
        }

        Spacer(Modifier.height(4.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Filled.Info, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.width(8.dp))
            Text(
                "Your current draft will be re-opened with AI changes applied. You can still edit everything before saving.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun StepRowCard(
    index: Int,
    total: Int,
    instruction: String,
    action: String?,
    ingredient: String?,
    quantity: Double?,
    unit: String?,
    canEditFields: Boolean,
    isActive: Boolean,
    canMoveUp: Boolean,
    canMoveDown: Boolean,
    onMoveUp: () -> Unit,
    onMoveDown: () -> Unit,
    onDelete: () -> Unit
) {
    val targetElevation = if (isActive) 6.dp else 0.dp
    val tonal by animateDpAsState(targetElevation, label = "tonal")

    val bg = MaterialTheme.colorScheme.surfaceColorAtElevation(tonal)

    val borderCol by animateColorAsState(
        if (isActive) MaterialTheme.colorScheme.primary
        else (MaterialTheme.colorScheme.outlineVariant ?: MaterialTheme.colorScheme.outline),
        label = "border"
    )

    val elevation by animateDpAsState(if (isActive) 4.dp else 1.dp, label = "elev")

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .animateContentSize(),
        color = bg,
        tonalElevation = tonal,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, borderCol),
        shadowElevation = 0.dp
    ) {
        Column(Modifier.padding(12.dp)) {

            Row(verticalAlignment = Alignment.Top) {
                val badgeBg by animateColorAsState(
                    if (isActive) MaterialTheme.colorScheme.primaryContainer
                    else MaterialTheme.colorScheme.surfaceVariant,
                    label = "badge"
                )

                val badgeFg = if (isActive)
                    MaterialTheme.colorScheme.onPrimaryContainer
                else MaterialTheme.colorScheme.onSurfaceVariant

                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(badgeBg),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "${index + 1}",
                        style = MaterialTheme.typography.labelMedium,
                        color = badgeFg
                    )
                }
                Spacer(Modifier.width(12.dp))

                Column(Modifier.weight(1f)) {
                    Text(
                        text = instruction.ifBlank { "(no instruction)" },
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = if (isActive) FontWeight.SemiBold else FontWeight.Normal
                    )

                    val meta = listOfNotNull(
                        action?.takeIf { it.isNotBlank() },
                        ingredient?.takeIf { it.isNotBlank() },
                        quantity?.let { q ->
                            val qStr = if (q % 1.0 == 0.0) q.toInt().toString() else q.toString()
                            qStr + (unit?.let { " $it" } ?: "")
                        }
                    ).joinToString(" • ")

                    if (meta.isNotBlank()) {
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = meta,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Spacer(Modifier.height(8.dp))
            HorizontalDivider(
                color = MaterialTheme.colorScheme.outlineVariant ?: MaterialTheme.colorScheme.outline,
                thickness = 1.dp
            )

            Spacer(Modifier.height(6.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                SmallRoundIconButton(
                    icon = Icons.Filled.KeyboardArrowUp,
                    contentDescription = "Move up",
                    onClick = onMoveUp,
                    enabled = canEditFields && canMoveUp
                )
                Spacer(Modifier.width(6.dp))
                SmallRoundIconButton(
                    icon = Icons.Filled.KeyboardArrowDown,
                    contentDescription = "Move down",
                    onClick = onMoveDown,
                    enabled = canEditFields && canMoveDown
                )
                Spacer(Modifier.width(6.dp))
                SmallRoundIconButton(
                    icon = Icons.Filled.Delete,
                    contentDescription = "Remove step",
                    onClick = onDelete,
                    enabled = canEditFields && true,
                    containerColor = MaterialTheme.colorScheme.errorContainer,
                    contentColor   = MaterialTheme.colorScheme.onErrorContainer
                )
            }
        }
    }
}


@Composable
private fun SmallRoundIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    enabled: Boolean,
    containerColor: Color = MaterialTheme.colorScheme.surfaceVariant,
    contentColor: Color   = MaterialTheme.colorScheme.onSurfaceVariant
) {
    FilledTonalIconButton(
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier.size(32.dp),
        shape = CircleShape,
        colors = IconButtonDefaults.filledTonalIconButtonColors(
            containerColor = containerColor,
            contentColor = contentColor,
            disabledContainerColor = containerColor.copy(alpha = 0.6f),
            disabledContentColor   = contentColor.copy(alpha = 0.4f)
        )
    ) {
        Icon(icon, contentDescription = contentDescription, modifier = Modifier.size(18.dp))
    }
}

@Composable
fun InfoBanner(
    title: String,
    text: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        color = MaterialTheme.colorScheme.surfaceVariant,
        contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
        shape = MaterialTheme.shapes.large,
        tonalElevation = 0.dp,
        shadowElevation = 0.dp,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
    ) {
        Row(Modifier.padding(0.dp)) {
            Box(Modifier.width(6.dp).fillMaxHeight().background(MaterialTheme.colorScheme.secondary))
            Column(Modifier.padding(16.dp)) {
                Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(6.dp))
                Text(text, style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}

@Composable
private fun InlineErrorBanner(
    message: String,
    onRetry: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.errorContainer,
        contentColor = MaterialTheme.colorScheme.onErrorContainer,
        shape = MaterialTheme.shapes.large,
        tonalElevation = 0.dp
    ) {
        Row(
            Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Outlined.ErrorOutline, contentDescription = null)
            Spacer(Modifier.width(10.dp))
            Text(
                message,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.weight(1f)
            )
            if (onRetry != null) {
                Spacer(Modifier.width(8.dp))
                TextButton(onClick = onRetry, shape = MaterialTheme.shapes.medium) {
                    Text("Retry")
                }
            }
        }
    }
}




