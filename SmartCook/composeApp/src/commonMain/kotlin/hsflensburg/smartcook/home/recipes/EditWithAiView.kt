package hsflensburg.smartcook.home.recipes

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import getContext
import hsflensburg.smartcook.RecipesFormPage
import hsflensburg.smartcook.dto.RecipeDTO
import hsflensburg.smartcook.viewmodel.RecipesViewModel

@Composable
fun EditWithAiView(
    recipe: RecipeDTO,
    recipeViewModel: RecipesViewModel,
    navController: NavController
) {
    val context = getContext()
    val options = listOf("vegan", "vegetarian", "halal", "spicy", "mild", "lactose", "nutt", "english", "german")
    var expanded by remember { mutableStateOf(false) }
    var selectedOption by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(scrollState)
    ) {
        Text("Edit recipe: ${recipe.title}", style = MaterialTheme.typography.h6)
        Spacer(modifier = Modifier.height(16.dp))

        // --- Dropdown ---
        Box(modifier = Modifier.fillMaxWidth()) {
            OutlinedTextField(
                value = selectedOption.ifEmpty { "Choose category" },
                onValueChange = {},
                readOnly = true,
                enabled = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(end = 36.dp),
                label = { Text("Category") },
                trailingIcon = {
                    Icon(
                        imageVector = Icons.Default.ArrowDropDown,
                        contentDescription = "Dropdown"
                    )
                }
            )
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .clickable { expanded = true }
            )
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            modifier = Modifier.fillMaxWidth()
        ) {
            options.forEach { option ->
                DropdownMenuItem(onClick = {
                    selectedOption = option
                    expanded = false
                }) {
                    Text(option.replaceFirstChar { it.uppercaseChar() })
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // --- Apply AI Button ---
        Button(onClick = {
            if (selectedOption.isBlank()) {
                errorMessage = "Please select a category."
                return@Button
            }

            isLoading = true
            errorMessage = null

            recipeViewModel.modifyRecipeWithCategory(
                context = context,
                recipe = recipe.toCreateRecipeRequest(),
                keyword = selectedOption
            ) { result, err ->
                isLoading = false
                if (result != null) {
                    try {
                        val withAuthor = result.copy(authorId = recipe.authorId)
                        recipeViewModel.setDraftRecipe(withAuthor)
                        navController.navigate(RecipesFormPage)
                    } catch (e: Exception) {
                        errorMessage = "Failed to parse AI result: ${e.message}"
                    }
                } else {
                    errorMessage = "AI response was empty or failed."
                }
            }
        }) {
            Text("Apply AI")
        }

        Spacer(modifier = Modifier.height(24.dp))

        if (isLoading) {
            Text("Loading AI suggestion...", color = Color.Gray)
        }

        errorMessage?.let {
            Text("Error: $it", color = Color.Red)
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(onClick = {
            val manualRecipe = recipe.toCreateRecipeRequest()
            recipeViewModel.setDraftRecipe(manualRecipe)
            navController.navigate("recipes/form/${recipe.id}")
        }) {
            Text("Edit manually")
        }
    }
}
