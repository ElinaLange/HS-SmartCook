package hsflensburg.smartcook.home

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import getContext
import getToken
import hsflensburg.smartcook.RecipesFormPage
import hsflensburg.smartcook.RecipesPage
import hsflensburg.smartcook.dto.RecipeDTO
import hsflensburg.smartcook.home.recipes.RecipeCard
import hsflensburg.smartcook.viewmodel.RecipesViewModel
import hsflensburg.smartcook.viewmodel.UserViewModel

@Composable
fun HomeView(
    navController: NavController,
    recipesViewModel: RecipesViewModel,
    userViewModel: UserViewModel
) {
    val context = getContext()
    val scroll = rememberScrollState()

    var globalLoading by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        recipesViewModel.loadRecipes(context)
        userViewModel.setUserInfo(context)
    }

    val all by recipesViewModel.recipes.collectAsState()
    val userInfo by userViewModel.userInfo.collectAsState()
    val favorites by userViewModel.favorites.collectAsState(initial = emptyList())

    LaunchedEffect(userInfo?.id) {
        userInfo?.id?.let { uid ->
            userViewModel.loadFavorites(uid, context)
        }
    }

    val favoriteIds = remember(favorites) { favorites.map { it.id }.toSet()}

    Box(Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scroll)
                .padding(horizontal = 16.dp)
                .padding(top = 16.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // ---------- Import/Creation Card ----------
            ImportFromUrlCard(
                onGetFromUrl = { url, setLocalLoading, setError ->
                    if (url.isBlank()) return@ImportFromUrlCard
                    setLocalLoading(true); setError(null)
                    globalLoading = true

                    recipesViewModel.fetchRecipe(context, url) { recipe, error ->
                        setLocalLoading(false)
                        globalLoading = false

                        if (recipe != null) {
                            recipesViewModel.clearSelected()

                            val authorId = userInfo?.id
                            val draft = recipe.copy(authorId = authorId!!)

                            recipesViewModel.setDraftRecipe(draft)
                            navController.navigate(RecipesFormPage)
                        } else if (error != null) {
                            setError(error)
                        }
                    }
                },
                onCreateManually = {
                    recipesViewModel.clearSelected()
                    recipesViewModel.setDraftRecipe(null)
                    navController.navigate(RecipesFormPage)
                }
            )

            // ---------- Random picks ----------
            RandomRecipesCarousel(
                all = all,
                onOpen = { id -> navController.navigate("recipes/$id") },
                onToggleFavorite = { recipe ->
                    userInfo?.let { user ->
                        val uid = user.id
                        if (favoriteIds.contains(recipe.id))
                            userViewModel.removeFavorite(uid, recipe.id, context)
                        else
                            userViewModel.addFavorite(uid, recipe.id, context)
                    }
                },
                isFavorite = { recipe -> favoriteIds.contains(recipe.id) },
                onShowAll = { navController.navigate(RecipesPage) }
            )
        }

        BlockingLoader(
            show = globalLoading,
            title = "Fetching recipe…",
            message = "This may take a moment. Please review the extracted content – AI can make mistakes."
        )
    }
}

@Composable
private fun ImportFromUrlCard(
    onGetFromUrl: (url: String, setLoading: (Boolean) -> Unit, setError: (String?) -> Unit) -> Unit,
    onCreateManually: () -> Unit
) {
    var url by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }

    ElevatedCard(
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.elevatedCardElevation(2.dp),
        colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("Add recipes with one click", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            Text(
                "Just paste a recipe link – SmartCook extracts the title, ingredients, and steps automatically.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            OutlinedTextField(
                value = url,
                onValueChange = { url = it },
                label = { Text("Recipe URL") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                Button(
                    enabled = !loading && url.isNotBlank(),
                    onClick = { onGetFromUrl(url, { loading = it }, { error = it }) },
                    modifier = Modifier.weight(1f),
                    shape = MaterialTheme.shapes.large
                ) {
                    if (loading) {
                        CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp, color = MaterialTheme.colorScheme.onPrimary)
                        Spacer(Modifier.width(8.dp))
                    }
                    Text(if (loading) "Fetching" else "Get recipe")
                }
                OutlinedButton(
                    enabled = !loading,
                    onClick = onCreateManually,
                    modifier = Modifier.width(155.dp),
                    shape = MaterialTheme.shapes.large
                ) { Text("Create manually") }
            }

            error?.let {
                Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}

@Composable
private fun RandomRecipesCarousel(
    all: List<RecipeDTO>,
    onOpen: (String) -> Unit,
    onToggleFavorite: (RecipeDTO) -> Unit,
    isFavorite: (RecipeDTO) -> Boolean,
    onShowAll: () -> Unit
) {
    val picks = remember(all) { all.shuffled().take(3) }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            Text("Discover", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
            TextButton(onClick = onShowAll) { Text("Show all") }
        }

        if (picks.isEmpty()) {
            Text(
                "No recipes yet. Import from URL above or create one manually.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        } else {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(horizontal = 4.dp)
            ) {
                items(picks, key = { it.id }) { recipe ->
                    RecipeCard(
                        recipe = recipe,
                        isFavorite = isFavorite(recipe),
                        onFavoriteToggle = { onToggleFavorite(recipe) },
                        onClick = { onOpen(recipe.id) },
                        modifier = Modifier
                            .width(220.dp)
                    )
                }
            }
        }
    }
}
