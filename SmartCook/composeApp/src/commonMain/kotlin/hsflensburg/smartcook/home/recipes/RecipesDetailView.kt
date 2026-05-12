package hsflensburg.smartcook.home.recipes

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween

import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember

import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import androidx.navigation.NavController
import getContext
import hsflensburg.smartcook.RecipesFormPage
import hsflensburg.smartcook.RemoteImage
import hsflensburg.smartcook.dto.RecipeDTO
import hsflensburg.smartcook.dto.StepActionRequest
import hsflensburg.smartcook.ui.theme.MossGreen
import hsflensburg.smartcook.ui.theme.OnDarkInk
import hsflensburg.smartcook.ui.theme.OnLightInk
import hsflensburg.smartcook.ui.theme.WarmSand
import hsflensburg.smartcook.viewmodel.RecipesViewModel
import hsflensburg.smartcook.viewmodel.UserViewModel
import org.jetbrains.compose.resources.painterResource
import smartcook.composeapp.generated.resources.Res
import smartcook.composeapp.generated.resources.recipe_placeholder
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items


@Composable
fun RecipesDetailView(
    navController: NavController,
    recipe: RecipeDTO,
    onDelete: () -> Unit,
    userViewModel: UserViewModel,
    recipesViewModel: RecipesViewModel,
) {
    val context = getContext()
    val errorMsg by userViewModel.error.collectAsState()
    val isOffline = errorMsg?.contains("internet", ignoreCase = true) == true
    val userInfo by userViewModel.userInfo.collectAsState()
    val favorites by userViewModel.favorites.collectAsState()

    LaunchedEffect(userInfo) {
        userInfo?.let { userViewModel.loadFavorites(it.id, context) }
    }

    val isFavorite = remember(favorites, recipe.id) {
        favorites.any { fav -> fav.id == recipe.id }
    }
    val isAuthor = userInfo?.id == recipe.authorId

    var showDeleteDialog by remember { mutableStateOf(false) }
    var selectedTab by remember { mutableStateOf(0) }
    var portions by remember { mutableStateOf(1) }
    val baseIngredients = remember { recipe.ingredients }

    val deleteBarHeight = 64.dp

    val steps: List<StepActionRequest> = remember(recipe.id) {
        recipe.stepActions ?: emptyList()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(bottom = if (isAuthor) deleteBarHeight + 12.dp else 0.dp)
                .navigationBarsPadding()
        ) {
            val imageGutter = 12.dp
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface)
                    .padding(vertical = imageGutter)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(280.dp)
                ) {
                    if (recipe.imageUrl.isNullOrBlank()) {
                        Image(
                            painter = painterResource(Res.drawable.recipe_placeholder),
                            contentDescription = null,
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                    } else {
                        RemoteImage(
                            imageUrl = recipe.imageUrl,
                            contentDescription = recipe.title,
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                    }

                    Surface(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(12.dp)
                            .size(40.dp)
                            .clip(CircleShape)
                            .clickable {
                                userInfo?.let { u ->
                                    if (isFavorite) userViewModel.removeFavorite(u.id, recipe.id, context)
                                    else userViewModel.addFavorite(u.id, recipe.id, context)
                                }
                            },
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        tonalElevation = 1.dp,
                        shadowElevation = 1.dp
                    ) {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Icon(
                                if (isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                                contentDescription = null,
                                tint = if (isFavorite) Color(0xFFE53935)
                                else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    CookCtaFloating(
                        onClick = {
                            val hasSteps = !recipe.stepActions.isNullOrEmpty()
                            if (!hasSteps) {
                                hsflensburg.smartcook.AppEvents.emit(
                                    hsflensburg.smartcook.UiEvent.ShowSnackbar("This recipe has no steps.")
                                ); return@CookCtaFloating
                            }
                            recipesViewModel.setSelected(recipe)
                            recipesViewModel.setPortions(portions)
                            navController.navigate("stepByStep/${recipe.id}")
                        },
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .offset(x = (-16).dp, y = 5.dp)
                    )
                }
            }

            if (showDeleteDialog) {
                AlertDialog(
                    onDismissRequest = { showDeleteDialog = false },
                    title = { Text("Delete recipe?") },
                    text = { Text("This action cannot be undone.") },
                    confirmButton = {
                        TextButton(onClick = { showDeleteDialog = false; onDelete() }) {
                            Text("Delete")
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { showDeleteDialog = false }) {
                            Text("Cancel")
                        }
                    }
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.primary)
                    .padding(top = 28.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        recipe.title,
                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.weight(1f)
                    )

                    Surface(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .clickable {
                                recipesViewModel.setDraftRecipe(recipe.toCreateRecipeRequest())
                                recipesViewModel.setSelected(recipe)
                                navController.navigate(RecipesFormPage)
                            },
                        shape = CircleShape,
                        color = Color.Transparent,
                        border = BorderStroke(
                            1.dp,
                            MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.35f)
                        ),
                        tonalElevation = 0.dp,
                        shadowElevation = 0.dp
                    ) {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Icon(
                                Icons.Outlined.Edit,
                                contentDescription = "Edit",
                                tint = MaterialTheme.colorScheme.onPrimary
                            )
                        }
                    }
                }

                if (recipe.tags.isNotEmpty()) {
                    Spacer(Modifier.height(6.dp))
                    LazyRow(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(recipe.tags.toList()) { tag ->
                            TagPill(text = tag)
                        }
                    }
                }

                Spacer(Modifier.height(16.dp))

                val pillHeight: Dp = 44.dp
                Box(Modifier.fillMaxWidth()) {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = pillHeight),
                        color = MaterialTheme.colorScheme.surface,
                        border = null,
                        tonalElevation = 0.dp,
                        shadowElevation = 0.dp
                    ) {
                        Column(
                            modifier = Modifier.padding(
                                top = 24.dp, start = 16.dp, end = 16.dp, bottom = 12.dp
                            )
                        ) {
                            if (selectedTab == 0) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text("PORTIONS", color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    OutlinedIconButton(
                                        onClick = { if (portions > 1) portions-- },
                                        shape = CircleShape
                                    ) { Text("−") }
                                    Text("$portions", style = MaterialTheme.typography.titleMedium)
                                    OutlinedIconButton(
                                        onClick = { portions++ },
                                        shape = CircleShape
                                    ) { Text("+") }
                                }
                                Spacer(Modifier.height(12.dp))
                                baseIngredients.forEach { ing ->
                                    val scaledQty = ing.quantity
                                        ?.let { it * portions }
                                        ?.takeIf { it != 0.0 }

                                    val qtyStr = scaledQty?.let { q ->
                                        if (q % 1.0 == 0.0) q.toInt().toString() else String.format("%.1f", q)
                                    }

                                    val parts = buildList {
                                        if (qtyStr != null) add(qtyStr)
                                        ing.unit?.takeIf { it.isNotBlank() }?.let { add(it) }
                                        add(ing.name)
                                    }

                                    Text("• " + parts.joinToString(" "))
                                    Spacer(Modifier.height(6.dp))
                                }
                            }

                            if (selectedTab == 1) {
                                if (steps.isEmpty()) {
                                    Text("No steps yet.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                                } else {
                                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                        steps.forEachIndexed { index, s ->
                                            StepCard(
                                                index = index,
                                                step = s)
                                        }
                                    }
                                }
                            }

                            if (isAuthor) {
                                Spacer(Modifier.height(24.dp))
                                Divider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
                                Spacer(Modifier.height(12.dp))
                                Button(
                                    onClick = { showDeleteDialog = true },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(52.dp),
                                    shape = MaterialTheme.shapes.large,
                                    colors = ButtonDefaults.filledTonalButtonColors(
                                        containerColor = MaterialTheme.colorScheme.errorContainer,
                                        contentColor = MaterialTheme.colorScheme.onErrorContainer
                                    )
                                ) {
                                    Icon(Icons.Outlined.Delete, contentDescription = null)
                                    Spacer(Modifier.width(8.dp))
                                    Text("Delete recipe")
                                }
                            }
                        }
                    }


                    Row(
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .padding(horizontal = 16.dp)
                            .height(pillHeight)
                            .zIndex(2f),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        SmartTabPill(
                            text = "INGREDIENTS",
                            selected = selectedTab == 0,
                            onClick = { selectedTab = 0 },
                            modifier = Modifier.weight(1f)
                        )
                        SmartTabPill(
                            text = "STEPS",
                            selected = selectedTab == 1,
                            onClick = { selectedTab = 1 },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun TagPill(text: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.12f),
        contentColor = MaterialTheme.colorScheme.onPrimary,
        tonalElevation = 0.dp,
        shadowElevation = 0.dp,
        border = null
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall,  // bewusst kleiner
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
        )
    }
}

@Composable
private fun SmartTabPill(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val selectedShape = RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp, bottomStart = 0.dp, bottomEnd = 0.dp)
    val unselectedShape = RoundedCornerShape(16.dp)
    val noRipple = remember { MutableInteractionSource() }

    Surface(
        modifier = modifier
            .fillMaxHeight()
            .clip(if (selected) selectedShape else unselectedShape)
            .clickable(
                interactionSource = noRipple,
                indication = null,
                onClick = onClick
            ),
        color = if (selected) MaterialTheme.colorScheme.surface else Color.Transparent,
        contentColor = if (selected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onPrimary,
        border = null,
        shape = if (selected) selectedShape else unselectedShape,
        tonalElevation = 0.dp,
        shadowElevation = 0.dp
    ) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(text, style = MaterialTheme.typography.labelLarge, maxLines = 1)
        }
    }
}

@Composable
private fun CookCtaFloating(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    buttonWidth: Dp = 160.dp,
    // Tuning
    scrimAlpha: Float = 0.35f,
    shadowDp: Dp = 14.dp
) {
    val infinite = rememberInfiniteTransition(label = "cta")
    val pulse by infinite.animateFloat(
        initialValue = 0.96f, targetValue = 1.0f,
        animationSpec = infiniteRepeatable(tween(1600, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "pulse"
    )
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()

    Surface(
        modifier = modifier
            .width(buttonWidth)
            .height(56.dp)
            .graphicsLayer {
                val s = if (pressed) 0.98f else pulse
                scaleX = s; scaleY = s
            },
        color = Color.Black.copy(alpha = scrimAlpha),
        shape = RoundedCornerShape(28.dp),
        shadowElevation = shadowDp,
        tonalElevation = 0.dp
    ) {
        Button(
            onClick = onClick,
            interactionSource = interaction,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .border(1.dp, Color.White.copy(alpha = 0.35f), RoundedCornerShape(28.dp)),
            shape = RoundedCornerShape(28.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color.Transparent,
                contentColor   = OnLightInk
            ),
            elevation = ButtonDefaults.buttonElevation(
                defaultElevation = 0.dp, pressedElevation = 0.dp
            ),
            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp)
        ) {
            Surface(color = OnLightInk, shape = CircleShape) {
                Box(Modifier.size(30.dp), contentAlignment = Alignment.Center) {
                    Icon(Icons.Filled.PlayArrow, contentDescription = null, tint = MossGreen)
                }
            }
            Spacer(Modifier.width(12.dp))
            Text(
                "let's cook",
                maxLines = 1,
                softWrap = false,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold)
            )
        }
    }
}


@Composable
private fun StepCard(
    index: Int,
    step: StepActionRequest
) {
    ElevatedCard(
        colors = CardDefaults.elevatedCardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant,
            contentColor   = MaterialTheme.colorScheme.onSurface
        ),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(Modifier.padding(16.dp)) {
            // Step Nummer
            Text(
                "Step ${index + 1}",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold)
            )
            Spacer(Modifier.height(6.dp))

            // Anweisung
            if (step.instruction.isNotBlank()) {
                Text(step.instruction, style = MaterialTheme.typography.bodyMedium)
            }

            // Optional: Zutat mit Menge/Einheit, aber ohne "0"
            val showIngredientLine = !step.ingredient.isNullOrBlank()
                    || (step.quantity != null && step.quantity!! > 0)

            if (showIngredientLine) {
                Spacer(Modifier.height(8.dp))

                val qtyText = step.quantity?.takeIf { it > 0 }?.let { q ->
                    if (q % 1.0 == 0.0) q.toInt().toString() else String.format("%.1f", q)
                } ?: ""

                val unitText = step.unit?.takeIf { it.isNotBlank() } ?: ""
                val ingredientText = step.ingredient?.takeIf { it.isNotBlank() } ?: ""

                val line = listOf(qtyText, unitText, ingredientText)
                    .filter { it.isNotBlank() }
                    .joinToString(" ")

                if (line.isNotBlank()) {
                    Text(
                        "→ $line",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }

}
