package hsflensburg.smartcook.home.info

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import hsflensburg.smartcook.viewmodel.UserViewModel
import hsflensburg.smartcook.ui.theme.SageGreen
import androidx.compose.ui.graphics.compositeOver
import hsflensburg.smartcook.ui.theme.ForestGreen
import hsflensburg.smartcook.ui.theme.OutlineBeige
import hsflensburg.smartcook.ui.theme.SandBeigeSurf
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.RestaurantMenu
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material.icons.outlined.Bluetooth
import androidx.compose.material.icons.outlined.HelpOutline



data class FaqItem(val question: String, val steps: List<String>)
data class HelpSection(val title: String, val items: List<FaqItem>, val icon: ImageVector? = null)

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun HelpCenterView(
    navController: NavController,
    userViewModel: UserViewModel
) {
    val userInfo by userViewModel.userInfo.collectAsState()
    val name = userInfo?.username ?: "du"
    var query by rememberSaveable { mutableStateOf("") }

    val cs = MaterialTheme.colorScheme
    val helpBg = remember(cs) {
        // 8% SageGreen über das Theme-Background legen => OPAKE Mischfarbe
        SageGreen.copy(alpha = 0.08f).compositeOver(cs.background)
    }

    val sections = remember {
        listOf(
            HelpSection(
                title = "Basic functions",
                icon = Icons.Outlined.Settings,
                items = listOf(
                    FaqItem(
                        "Welcome screen – what do I see here?",
                        listOf(
                            "„Sign In“: Log in with existing account.",
                            "„Create an Account“: Register a new account.",
                            "This screen appears when you first start the programme, after logging out, and after deleting your account."
                        )
                    ),
                    FaqItem(
                        "How do I register a new account?",
                        listOf(
                            "Tap “Create an Account” on the welcome screen.",
                            "Enter username, email, password and invite token (valid for 24 h).",
                            "Tap “SIGN UP” → you’ll be redirected to sign in."
                        )
                    ),
                    FaqItem(
                        "How do I sign in?",
                        listOf(
                            "Open “Sign In”.",
                            "Enter username and password.",
                            "Tap “SIGN IN” → you’ll land on the Home screen."
                        )
                    ),
                    FaqItem(
                        "How do I change my password?",
                        listOf(
                            "Profile icon → “My profile”.",
                            "“Change password” → “Open”.",
                            "Enter old password, new password + confirmation → “Change”."
                        )
                    ),
                    FaqItem(
                        "How do I change my username or email?",
                        listOf(
                            "Profile icon → “My profile”.",
                            "Tap “Edit profile” and adjust the fields.",
                            "Tap “Save” (or “Cancel” to discard)."
                        )
                    ),
                    FaqItem(
                        "How do I add or change my profile picture?",
                        listOf(
                            "Profile icon → “My profile”.",
                            "Tap the pencil on the avatar → “Choose new image”.",
                            "Pick a photo from your gallery."
                        )
                    ),
                    FaqItem(
                        "How do I remove my profile picture?",
                        listOf(
                            "Profile icon → “My profile”.",
                            "Tap the pencil on the avatar → “Remove image”.",
                            "The picture will be cleared."
                        )
                    ),
                    FaqItem(
                        "How do I sign out?",
                        listOf(
                            "Profile icon → “My profile”.",
                            "Tap “Sign out”.",
                            "You’ll return to the welcome screen."
                        )
                    ),
                    FaqItem(
                        "How do I delete my account?",
                        listOf(
                            "Profile icon → “My profile”.",
                            "Tap “Delete account” and confirm.",
                            "Caution: this permanently deletes all your data."
                        )
                    ),
                )
            ),
            HelpSection(
                title = "Recipes",
                icon = Icons.Outlined.RestaurantMenu,
                items = listOf(
                    FaqItem(
                        "How do I create a recipe with AI (via URL)?",
                        listOf(
                            "Open “Home”, paste the recipe URL → tap “Get recipe”.",
                            "Wait, review the result and edit if needed.",
                            "Tap “Save recipe” to add it to “My Recipes”."
                        )
                    ),
                    FaqItem(
                        "How do I create a recipe manually?",
                        listOf(
                            "Home → “Create manually”.",
                            "Fill in Basics, Ingredients, and Steps (Add ingredient/step).",
                            "Tap “Save recipe”."
                        )
                    ),
                    FaqItem(
                        "Create recipe – field glossary (quick)",
                        listOf(
                            "Basics: Title – name of the recipe. Example: \"Lasagna – classic\".\n" +
                                    "Description – short teaser/summary for the dish.\n" +
                                    "Select image – choose a photo from your gallery and add it.\n" +
                                    "Picture URL – web link to an image (if no local image is chosen).\n" +
                                    "Tags (comma-separated) – keywords separated by commas. Example: \"pasta, oven, family dinner\".\n" +
                                    "General notes (optional) – free-form notes/tips for the recipe.",
                            "Ingredients:   Name – ingredient name. Example: \"Tomatoes\".\n" +
                                    "Amount – quantity as a number (decimals allowed). Example: \"250\".\n" +
                                    "Unit – unit. Examples: g, kg, ml, l, tsp, tbsp, piece, pinch.",
                            "Steps: Instruction – concrete instruction (one action per step). Example: \"Bake for 20 minutes at 180 °C\".\n" +
                                    "Action (optional) – short verb/action. Examples: chop, mix, boil, bake.\n" +
                                    "Ingredient (optional) – ingredient referenced by this step. Example: \"Tomatoes\".\n" +
                                    "Quantity / Unit (optional) – amount + unit used within this step. Example: \"2\" + \"tbsp\"."
                        )
                    ),
                    FaqItem(
                        "How do I favorite a recipe?",
                        listOf(
                            "Tap the heart on cards (Home/Recipes) or inside Details.",
                            "Red = favorite, Grey = not favorited.",
                            "All favorites appear under “Favorites”."
                        )
                    ),
                    FaqItem(
                        "Where can I find my own recipes?",
                        listOf(
                            "Open “Recipes”.",
                            "“Mine” shows only recipes you created.",
                            "Use the search field to filter."
                        )
                    ),
                    FaqItem(
                        "How do I load all recipes from the database?",
                        listOf(
                            "Open “Recipes”.",
                            "Tap “All” to load all DB recipes.",
                            "Search through them with the search field."
                        )
                    ),
                    FaqItem(
                        "Where can I see a recipe’s ingredients?",
                        listOf(
                            "Tap a recipe card → open Details.",
                            "Scroll to the “Ingredients” section.",
                            "You’ll see amount, unit, and name."
                        )
                    ),
                    FaqItem(
                        "How do I adjust servings?",
                        listOf(
                            "In the Details view under “Ingredients”, use – / +.",
                            "Ingredient amounts update automatically.",
                            "Step quantities (if defined) scale with servings too."
                        )
                    ),
                    FaqItem(
                        "Where can I see the cooking steps?",
                        listOf(
                            "Open the recipe.",
                            "Select the “STEPS” tab/section.",
                            "The complete instructions are shown (serving-aware)."
                        )
                    ),
                    FaqItem(
                        "How do I delete a recipe?",
                        listOf(
                            "Open the recipe → scroll down.",
                            "Tap “Delete recipe” → confirm “Delete”.",
                            "Only your own recipes can be deleted."
                        )
                    ),
                    FaqItem(
                        "How do I update (edit) a recipe?",
                        listOf(
                            "Open the recipe → tap the pencil.",
                            "Adjust fields (title, ingredients, steps, image, …).",
                            "Tap “Update recipe” to save changes."
                        )
                    ),
                    FaqItem(
                        "How do I add or change a recipe image?",
                        listOf(
                            "While creating: use “Select image”.",
                            "While editing: “Change image”.",
                            "Save/Update the recipe afterwards."
                        )
                    ),
                    FaqItem(
                        "How do I categorize a recipe (AI Modifiers)?",
                        listOf(
                            "Open recipe → Edit → “AI Modifiers”.",
                            "Pick categories (e.g., Vegan/Spicy/Language) or describe your wish.",
                            "Tap “Apply”, review, then “Save recipe”."
                        )
                    ),
                )
            ),
            HelpSection(
                title = "Cooking Mode, Notes & Timer",
                icon = Icons.Outlined.Timer,
                items = listOf(
                    FaqItem(
                        "How do I start/finish Cooking Mode (“Let’s cook”)?",
                        listOf(
                            "In Details, tap “Let’s cook”.",
                            "Navigate with Back/Next; a progress bar helps.",
                            "Tap “Finish” at the end, or exit with Back."
                        )
                    ),
                    FaqItem(
                        "How do I use the timer?",
                        listOf(
                            "A timer appears on steps that include a time.",
                            "Adjust with –1/+1 min; use Start/Pause/Reset.",
                            "Reset returns to the initial value."
                        )
                    ),
                    FaqItem(
                        "How do I add notes to steps?",
                        listOf(
                            "In Cooking Mode, tap the pencil on a step.",
                            "Enter your note → “Save” (a red dot marks noted steps).",
                            "Notes are private."
                        )
                    ),
                    FaqItem(
                        "How do I edit or delete notes?",
                        listOf(
                            "Open the step with the red dot → tap the pencil.",
                            "Edit the text → “Save”, or tap “Delete”.",
                            "The red dot disappears after deleting."
                        )
                    ),
                    FaqItem(
                        "How do I use the scale in a step?",
                        listOf(
                            "A connected scale shows live weight, target, and remaining.",
                            "Colors: Grey (start), Orange (below target), Green (on target), Red (over).",
                            "“Tare” resets to 0 g (e.g., to null a bowl)."
                        )
                    ),
                )
            ),
            HelpSection(
                title = "Connect Bluetooth Scale",
                icon = Icons.Outlined.Bluetooth,
                items = listOf(
                    FaqItem(
                        "First-time pairing (Bluetooth off, start from the app)",
                        listOf(
                            "Recipe → “Let’s cook” → message “Bluetooth is turned off”.",
                            "Tap “Go to Bluetooth devices” → enable/allow Bluetooth.",
                            "Tap “Start scan” → pick your scale → “Connect” (it appears under “My devices”)."
                        )
                    ),
                    FaqItem(
                        "Bluetooth on, scale already paired (just connect)",
                        listOf(
                            "Recipe → “Let’s cook” → “No Bluetooth scale connected”.",
                            "Tap “Go to Bluetooth devices” → tap “Connect” on your scale.",
                            "Return to the recipe: weighing steps show live weight."
                        )
                    ),
                    FaqItem(
                        "Pair/connect via Settings",
                        listOf(
                            "Open “Settings” → “Bluetooth devices”.",
                            "Tap “Connect” on your scale (use “Disconnect” to detach).",
                            "Then use live weight in recipe steps."
                        )
                    ),
                )
            ),
            HelpSection(
                title = "Troubleshooting",
                icon = Icons.Outlined.HelpOutline,
                items = listOf(
                    FaqItem(
                        "Quick checks (start here)",
                        listOf(
                            "Internet on? Airplane mode off? Restart the app.",
                            "Permissions granted: Bluetooth & media/photos.",
                            "Bluetooth enabled; app updated; storage/battery OK."
                        )
                    ),
                    FaqItem(
                        "Login or registration fails",
                        listOf(
                            "Login: exact username/password; check internet.",
                            "Registration: valid email; invite token exact (valid 24 h).",
                            "Try again later or contact the admin if it persists."
                        )
                    ),
                    FaqItem(
                        "AI recipe import looks incorrect",
                        listOf(
                            "Always paste the full URL including https://",
                            "Is the source free of paywalls/pop-ups? Try “Get recipe” again.",
                            "If still off: manually fix fields before saving."
                        )
                    ),
                    FaqItem(
                        "Bluetooth scale won’t connect / no weight shown",
                        listOf(
                            "Bluetooth on, scale powered and in range.",
                            "Only one app/device at a time connected to the scale.",
                            "In “Bluetooth devices”: try “Disconnect” → “Connect”, else restart the app."
                        )
                    ),
                    FaqItem(
                        "Notes or categories are not applied",
                        listOf(
                            "Notes: tap “Save” (red dot indicates a note).",
                            "Categories: after “Apply”, wait 10–60 s, then review and save.",
                            "Re-apply if needed or adjust manually."
                        )
                    ),
                )
            ),
        )
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = helpBg,                      // <— hier passiert der neue Seiten-Background
        contentColor = cs.onBackground
    ) {
        val filtered = remember(query, sections) {
            if (query.isBlank()) sections
            else sections.map { section ->
                section.copy(items = section.items.filter {
                    it.question.contains(query, ignoreCase = true) ||
                            it.steps.any { s -> s.contains(query, ignoreCase = true) }
                })
            }.filter { it.items.isNotEmpty() }
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 8.dp)
                .navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(bottom = 16.dp)
        ) {

            item {
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "Hello $name,",
                    style = MaterialTheme.typography.headlineLarge,
                    fontSize = 30.sp,

                )
                Text(
                    text = "how can we help you?",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.9f),
                    fontSize = 25.sp,
                )
                Spacer(Modifier.height(15.dp))
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Search the Help Center …") },
                    singleLine = true,
                    shape = MaterialTheme.shapes.large,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor   = SandBeigeSurf,
                        unfocusedContainerColor = SandBeigeSurf,
                        disabledContainerColor  = SandBeigeSurf.copy(alpha = 0.6f),
                        errorContainerColor     = SandBeigeSurf,

                        focusedBorderColor   = ForestGreen,
                        unfocusedBorderColor = OutlineBeige,
                        errorBorderColor     = MaterialTheme.colorScheme.error,

                        cursorColor          = ForestGreen,
                        focusedLabelColor    = ForestGreen,
                        unfocusedLabelColor  = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                )
                Spacer(Modifier.height(8.dp))
            }

            sections.forEach { section ->
                stickyHeader {
                    Surface(color = helpBg) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp)
                        ) {
                            section.icon?.let { iv ->
                                Icon(
                                    imageVector = iv,
                                    contentDescription = "${section.title} icon",
                                    tint = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.75f),
                                    modifier = Modifier
                                        .padding(end = 8.dp)
                                        .size(22.dp)
                                )
                            }
                            Text(
                                text = section.title,
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontWeight = FontWeight.SemiBold
                                )
                            )
                        }
                    }
                }
                items(section.items) { item ->
                    ExpandableFaqCard(item)
                }
                item { Spacer(Modifier.height(6.dp)) }
            }
        }
    }
}

@Composable
private fun ExpandableFaqCard(item: FaqItem) {
    var expanded by rememberSaveable { mutableStateOf(false) }
    val rotation by animateFloatAsState(if (expanded) 90f else 0f, label = "chevron")

    ElevatedCard(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 2.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { expanded = !expanded }
    ) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    item.question,
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.weight(1f)
                )
                Icon(
                    imageVector = Icons.Filled.KeyboardArrowRight,
                    contentDescription = null,
                    modifier = Modifier.rotate(rotation)
                )
            }

            AnimatedVisibility(expanded) {
                Column(Modifier.padding(top = 10.dp)) {
                    item.steps.forEachIndexed { i, step ->
                        Row(
                            verticalAlignment = Alignment.Top,
                            modifier = Modifier.padding(bottom = 6.dp)
                        ) {
                            Text("${i + 1}. ", style = MaterialTheme.typography.bodyMedium)
                            Spacer(Modifier.width(4.dp))
                            Text(step, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }
        }
    }
}
