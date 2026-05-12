package hsflensburg.smartcook.home.recipes

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.*
import androidx.compose.material.Button
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.navigation.NavController
import hsflensburg.smartcook.viewmodel.RecipesViewModel
import hsflensburg.smartcook.viewmodel.UserViewModel
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import getContext
import hsflensburg.smartcook.RecipesPage

@Composable
fun MyRecipesView(
    navController: NavController,
    recipesViewModel: RecipesViewModel,
    userViewModel: UserViewModel,
) {
    val context = getContext()

    val userInfo by userViewModel.userInfo.collectAsState()
    val myRecipes by recipesViewModel.userRecipes.collectAsState()
    val recipes by recipesViewModel.recipes.collectAsState()
    val favorites by userViewModel.favorites.collectAsState()
    val isLoading by recipesViewModel.loading.collectAsState()

    var searchQuery by remember { mutableStateOf("") }

    // Daten laden
    LaunchedEffect(Unit) {
        userViewModel.setUserInfo(context)
        recipesViewModel.loadRecipes(context)
    }

    LaunchedEffect(userInfo) {
        userInfo?.let { userViewModel.loadFavorites(it.id, context) }
    }

    LaunchedEffect(userInfo, recipes) {
        val safeUser = userInfo
        if (safeUser != null && recipes.isNotEmpty()) {
            recipesViewModel.loadUserRecipes(safeUser.id)
        }
    }

    Column(modifier = Modifier.padding(16.dp)) {

        // Suchfeld
        TextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            label = { Text("Search recipes") },
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp)
        )

        // Header + Button
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("My Recipes", style = MaterialTheme.typography.h5)
            Button(onClick = {
                navController.navigate(RecipesPage)
            }) {
                Text("Load all Recipes")
            }
        }

        if (userInfo == null) {
            Text(
                "You are not logged in.",
                style = MaterialTheme.typography.h6,
                color = Color.White
            )
            return
        }

        if (myRecipes.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(
                    if (isLoading) "Loading recipes…"
                    else "You haven't created any recipes yet."
                )
            }
        } else {
            // ✅ Filter auf eigene Rezepte anwenden
            val filteredRecipes = myRecipes.filter {
                it.title.contains(searchQuery, ignoreCase = true)
            }

            if (filteredRecipes.isEmpty()) {
                // 🟨 Rezepte vorhanden, aber nichts gefunden
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text("No recipes found for your search.")
                }
            } else {
                // 🟩 Gefilterte Rezepte anzeigen
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 8.dp)
                ) {
                    items(filteredRecipes, key = { it.id }) { recipe ->
                        val isFavorite = favorites.any { it.id == recipe.id }

                        RecipeCard(
                            recipe = recipe,
                            isFavorite = isFavorite,
                            onFavoriteToggle = {
                                userInfo?.let { user ->
                                    if (isFavorite) {
                                        userViewModel.removeFavorite(user.id.toString(), recipe.id, context)
                                    } else {
                                        userViewModel.addFavorite(user.id.toString(), recipe.id, context)
                                    }
                                }
                            },
                            onClick = {
                                navController.navigate("recipes/${recipe.id}")
                            }
                        )
                    }
                }
            }
        }
    }
}

