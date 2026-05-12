package hsflensburg.smartcook.home

import androidx.compose.foundation.layout.*
import androidx.compose.material.Button
import androidx.compose.material.OutlinedTextField
import androidx.compose.material.Text
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import getContext
import hsflensburg.smartcook.RecipesFormPage
import hsflensburg.smartcook.viewmodel.RecipesViewModel

@Composable
fun FetchUrlView(
    viewModel: RecipesViewModel,
    navController: NavController
) {
    val context = getContext()
    var url by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Automatically extract Recipe from URL")

        OutlinedTextField(
            value = url,
            onValueChange = { url = it },
            label = { Text("Insert URL") },
            modifier = Modifier.fillMaxWidth()
        )

        Button(
            onClick = {
                if (url.isNotBlank()) {
                    isLoading = true
                    errorMessage = null

                    viewModel.fetchRecipe(context, url) { recipe, error ->
                        isLoading = false
                        if (recipe != null) {
                            viewModel.setDraftRecipe(recipe)
                            navController.navigate(RecipesFormPage)
                        } else if (error != null) {
                            errorMessage = error
                        }
                    }
                }
            }
        ) {
            Text("Get Recipe")
        }

        Button(
            onClick = {
                viewModel.setDraftRecipe(null)
                navController.navigate(RecipesFormPage)
            }
        ) {
            Text("Create Recipe by Hand")
        }

        if (isLoading) {
            CircularProgressIndicator(
                modifier = Modifier
                    .padding(top = 16.dp)
                    .size(32.dp),
                strokeWidth = 3.dp
            )
            Text("Loading Recipe...")
        }

        errorMessage?.let {
            Text("Error: $it", color = androidx.compose.ui.graphics.Color.Red)
        }
    }
}
