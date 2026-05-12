package hsflensburg.smartcook.home.recipes

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import getContext
import hsflensburg.smartcook.viewmodel.RecipesViewModel
import hsflensburg.smartcook.viewmodel.UserViewModel


@Composable
fun RecipesView(
    navController: NavController,
    recipesViewModel: RecipesViewModel,
    userViewModel: UserViewModel,
    initialShowAll: Boolean = true,
) {
    val context = getContext()

    var query by remember { mutableStateOf("") }
    var showAll by rememberSaveable(initialShowAll) { mutableStateOf(initialShowAll) }

    val all by recipesViewModel.recipes.collectAsState()
    val mine by recipesViewModel.userRecipes.collectAsState()
    val favorites by userViewModel.favorites.collectAsState()
    val userInfo by userViewModel.userInfo.collectAsState()
    val err by recipesViewModel.errorMessage.collectAsState()
    val isLoading by recipesViewModel.loading.collectAsState()

    LaunchedEffect(Unit) {
        userViewModel.setUserInfo(context)
        recipesViewModel.loadRecipes(context)
    }

    LaunchedEffect(userInfo?.id) {
        userInfo?.let { userViewModel.loadFavorites(it.id, context) }
    }

    LaunchedEffect(showAll, all, userInfo?.id) {
        if (!showAll && userInfo?.id != null) {
            recipesViewModel.loadUserRecipes(userInfo!!.id)
        }
    }

    val base = if (showAll) all else mine
    val filtered = remember(base, query) {
        base.filter { it.title.contains(query, ignoreCase = true) }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        Row(
            Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                if (showAll) "All recipes" else "My recipes",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.SemiBold)
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp, alignment = Alignment.End)
            ) {
                FilterChip(
                    selected = !showAll,
                    onClick = { showAll = false },
                    label = {
                        Text(
                            "Mine",
                            modifier = Modifier.fillMaxWidth(),
                            textAlign = TextAlign.Center
                        ) },
                    modifier = Modifier
                        .width(65.dp)
                        .height(40.dp),
                    shape = MaterialTheme.shapes.large,
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                        containerColor = Color.Transparent,
                        labelColor = MaterialTheme.colorScheme.primary
                    ),
                    border = FilterChipDefaults.filterChipBorder(
                        enabled = true,
                        selected = !showAll,
                        borderColor = MaterialTheme.colorScheme.primary
                    )
                )
                FilterChip(
                    selected = showAll,
                    onClick = { showAll = true },
                    label = {
                        Text(
                            "All",
                            modifier = Modifier.fillMaxWidth(),
                            textAlign = TextAlign.Center
                        )
                    },
                    modifier = Modifier
                        .width(65.dp)
                        .height(40.dp),
                    shape = MaterialTheme.shapes.large,
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                        containerColor = Color.Transparent,
                        labelColor = MaterialTheme.colorScheme.primary
                    ),
                    border = FilterChipDefaults.filterChipBorder(
                        enabled = true,
                        selected = showAll,
                        borderColor = MaterialTheme.colorScheme.primary
                    )
                )
            }
        }

        Spacer(Modifier.height(12.dp))

        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
            placeholder = { Text("Search recipes") },
            singleLine = true,
            shape = MaterialTheme.shapes.extraLarge,
            modifier = Modifier.fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                disabledContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                focusedBorderColor = MaterialTheme.colorScheme.primary,
                unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                cursorColor = MaterialTheme.colorScheme.primary
            )
        )

//        if (err != null) {
//            Spacer(Modifier.height(8.dp))
//            AssistChip(
//                onClick = { recipesViewModel.loadRecipes(context) },
//                label = { Text(err!!) },
//                leadingIcon = { Icon(Icons.Outlined.ErrorOutline, null) }
//            )
//        }
        if (err != null) {
            Spacer(Modifier.height(8.dp))
            InlineErrorBanner(
                message = err!!,
                onRetry = { recipesViewModel.loadRecipes(context) }
            )
        }


        Spacer(Modifier.height(8.dp))

        if (filtered.isEmpty()) {
            val emptyText = when {
                isLoading -> "Loading recipes…"
                showAll && all.isEmpty() -> "No recipes yet."
                !showAll && mine.isEmpty() -> "You haven't created any recipes yet."
                else -> "No recipes found."
            }
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(bottom = 96.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    emptyText,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 140.dp),
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(6.dp, 6.dp, 6.dp, 96.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                items(filtered, key = { it.id }) { recipe ->
                    val isFav = favorites.any { it.id == recipe.id }
                    RecipeCard(
                        recipe = recipe,
                        isFavorite = isFav,
                        onFavoriteToggle = {
                            userInfo?.let { u ->
                                val uid = u.id
                                if (isFav) userViewModel.removeFavorite(uid, recipe.id, context)
                                else       userViewModel.addFavorite(uid, recipe.id, context)
                            }
                        },
                        onClick = { navController.navigate("recipes/${recipe.id}") }
                    )
                }
            }
        }
    }
}

@Composable
private fun InlineErrorBanner(
    message: String,
    onRetry: () -> Unit
) {
    Surface(
        shape = MaterialTheme.shapes.extraLarge,
        tonalElevation = 1.dp,
        color = MaterialTheme.colorScheme.errorContainer,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(Icons.Outlined.ErrorOutline, contentDescription = null,
                tint = MaterialTheme.colorScheme.onErrorContainer)
            Text(
                message,
                color = MaterialTheme.colorScheme.onErrorContainer,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.weight(1f)
            )
            TextButton(onClick = onRetry) { Text("Retry") }
        }
    }
}


