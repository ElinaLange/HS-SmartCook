package hsflensburg.smartcook.home.recipes

import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Check
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import getContext
import hsflensburg.smartcook.BluetoothConnectPage
import hsflensburg.smartcook.IS_ANDROID
import hsflensburg.smartcook.StepTopBar
import hsflensburg.smartcook.bluetooth.BluetoothViewModel
import hsflensburg.smartcook.bluetooth.ConnectionState
import hsflensburg.smartcook.dto.RecipeDTO
import hsflensburg.smartcook.dto.StepActionRequest
import hsflensburg.smartcook.home.recipes.icons.ActionIconPanel
import hsflensburg.smartcook.home.recipes.icons.ActionIconResolver
import hsflensburg.smartcook.home.recipes.notes.NoteDialog
import hsflensburg.smartcook.home.recipes.scale.ScalePanel
import hsflensburg.smartcook.home.recipes.time.StepTimerInline
import hsflensburg.smartcook.home.recipes.time.parseDurationWindow
import hsflensburg.smartcook.viewmodel.RecipesViewModel
import hsflensburg.smartcook.viewmodel.UserViewModel
import kotlinx.coroutines.delay

@Composable
fun RecipesStepsScreen(
    navController: NavController,
    recipeId: String,
    bluetoothViewModel: BluetoothViewModel,
    recipesViewModel: RecipesViewModel,
    userViewModel: UserViewModel,
    isOffline: Boolean
) {
    val context = getContext()

    val portions by recipesViewModel.portions.collectAsState()
    val notes by userViewModel.notes.collectAsState()

    var pulse by remember { mutableStateOf(false) }
    var readyRecipe by remember { mutableStateOf<RecipeDTO?>(null) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(recipeId) {
        recipesViewModel.ensureStepIdsIfNeeded(
            context = context,
            recipeId = recipeId,
            onReady = { readyRecipe = it },
            onError = { errorMsg = it }
        )
    }

    LaunchedEffect(Unit) { ActionIconResolver.init() }

    when {
        errorMsg != null -> { Text("Error: $errorMsg"); return }
        readyRecipe == null -> {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
            return
        }
    }

    val recipe = readyRecipe!!
    val actions: List<StepActionRequest> = (recipe.stepActions ?: emptyList()).dedupeAdjacentExact()

    //var currentIndex by remember { mutableStateOf(0) }
    var currentIndex by rememberSaveable(recipeId) { mutableStateOf(0) }
    val action = actions[currentIndex]
    val stepId = action.id ?: ""
    val noteKey = "$recipeId#$stepId"

    var showNoteDialog by remember { mutableStateOf(false) }
    var noteDraft by remember(noteKey) { mutableStateOf(notes[noteKey].orEmpty()) }
    var noteSaving by remember { mutableStateOf(false) }
    var noteError by remember { mutableStateOf<String?>(null) }
    val hasNote = notes[noteKey]?.isNotBlank() == true

    // Notiz für aktuellen Schritt laden
    LaunchedEffect(noteKey) { userViewModel.loadNote(context, recipe.id, stepId) }
    LaunchedEffect(notes[noteKey], showNoteDialog) { if (showNoteDialog) noteDraft = notes[noteKey].orEmpty() }
    LaunchedEffect(pulse) { if (pulse) { delay(1600); pulse = false } }

    // Timer-Logik
    val TIMER_ACTIONS = setOf("bake","boil","simmer","steam","roast","fry","rest","proof","rise","marinate","soak","chill","cool","freeze")
    val windowFromJson = run {
        val lo = action.timeMinSec
        val hi = action.timeMaxSec
        if (lo != null || hi != null) (lo ?: hi!!) to (hi ?: lo!!) else null
    }
    val hasDurationFallback = remember(action.instruction) {
        windowFromJson == null && parseDurationWindow(action.instruction) != null
    }
    val showTimer = action.needsTimer == true ||
            (windowFromJson != null && (action.action?.lowercase() in TIMER_ACTIONS)) ||
            hasDurationFallback

    // Scale / Icon
    val targetGrams = remember(action, portions) { gramsFromJsonOnly(action, portions) }
    val showScale = targetGrams != null
    val showIcon = !showTimer && !showScale
    val iconKey = remember(action.instruction, action.action) {
        ActionIconResolver.pickIconKey(action.instruction, action.action)
    }
    val painter = if (showIcon) ActionIconResolver.painterForOrNull(iconKey) else null

    // Anzeige-Text (mit Portions-Skalierung)
    // 1) Menge erzwingen
    val ensuredInstruction = ensureAmountInInstruction(
        instruction = action.instruction,
        action = action.action,
        ingredient = action.ingredient,
        quantity = action.quantity,
        unit = action.unit
    )


    val scaledInstruction: String = scaleAmountInInstruction(
        instruction = ensuredInstruction,
        unit = action.unit,
        quantity = action.quantity,
        portions = portions
    )

    val durationWindow = windowFromJson ?: parseDurationWindow(action.instruction)

    val displayText = when {
        showTimer -> ensureTimeInInstructionText(scaledInstruction, durationWindow)
        else -> stripTimeFromInstructionText(scaledInstruction) // optional, hält Texte "sauber"
    }

    // ---- UI ----
    val compact = (recipe.title)
    val buttonMinWidth = 150.dp
    val buttonHeight = 56.dp

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            Box(Modifier.statusBarsPadding()) {
                StepTopBar(
                    title = compact,
                    onBack = { navController.popBackStack() },
                    onEdit = {
                        noteDraft = notes[noteKey].orEmpty()
                        showNoteDialog = true
                    },
                    hasNote = hasNote,
                    pulsing = pulse
                )
            }
        },
        bottomBar = {
            Surface(elevation = 8.dp) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                        .navigationBarsPadding(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (currentIndex > 0) {
                        Button(
                            onClick = { currentIndex-- },
                            modifier = Modifier.height(buttonHeight).widthIn(min = buttonMinWidth)
                        ) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                            Spacer(Modifier.width(ButtonDefaults.IconSpacing))
                            Text("Back")
                        }
                        Spacer(Modifier.width(16.dp))
                    }

                    if (currentIndex < actions.lastIndex) {
                        Button(
                            onClick = { currentIndex++ },
                            modifier = Modifier.height(buttonHeight).widthIn(min = buttonMinWidth)
                        ) {
                            Text("Next")
                            Spacer(Modifier.width(ButtonDefaults.IconSpacing))
                            Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = "Next")
                        }
                    } else {
                        Button(
                            onClick = { navController.popBackStack() },
                            modifier = Modifier.height(buttonHeight).widthIn(min = buttonMinWidth)
                        ) {
                            Icon(Icons.Filled.Check, contentDescription = "finished")
                            Spacer(Modifier.width(ButtonDefaults.IconSpacing))
                            Text("Finished")
                        }
                    }
                }
            }
        }
    ) { inner ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(inner)
                .padding(16.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Action ${currentIndex + 1} from ${actions.size}", style = MaterialTheme.typography.h6)
            }

            Spacer(Modifier.height(10.dp))

            LinearProgressIndicator(
                progress = (currentIndex + 1f) / actions.size,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(12.dp),
                color = MaterialTheme.colors.primary,
                backgroundColor = MaterialTheme.colors.onSurface.copy(alpha = 0.15f)
            )

            Spacer(Modifier.height(12.dp))

            Text(
                text = displayText,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.h5
            )

            Spacer(Modifier.height(12.dp))

            if (showTimer) {
                StepTimerInline(
                    instruction = action.instruction,
                    fixedWindow = windowFromJson,
                    onFinished = { /* ... */ }
                )
                Spacer(Modifier.height(12.dp))
            }

            if (painter != null) {
                ActionIconPanel(
                    painter = painter,
                    iconKey = iconKey,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
            }

            if (showScale) {
                if (IS_ANDROID) {
                    ScalePanel(
                        targetGrams = targetGrams,
                        bluetoothViewModel = bluetoothViewModel,
                        onOpenBluetooth = { navController.navigate(BluetoothConnectPage) }
                    )
                } else {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        elevation = 2.dp
                    ) {
                        Column(Modifier.padding(16.dp)) {
                            Text("Bluetooth scale unavailable on Desktop", style = MaterialTheme.typography.subtitle1)
                            Spacer(Modifier.height(4.dp))
                            Text(
                                "Live weighing is currently supported only on Android.",
                                style = MaterialTheme.typography.body2
                            )
                        }
                    }
                }
            }

//            if (showScale) {
//                ScalePanel(
//                    targetGrams = targetGrams,
//                    bluetoothViewModel = bluetoothViewModel,
//                    onOpenBluetooth = { navController.navigate(BluetoothConnectPage) }
//                )
//            }

            Spacer(Modifier.height(24.dp))

            if (showNoteDialog) {
                NoteDialog(
                    text = noteDraft,
                    onTextChange = { noteDraft = it },
                    saving = noteSaving,
                    errorText = noteError ?: if (isOffline) "No internet connection. Please reconnect to save this note." else null,
                    onSave = {
                        if (isOffline) {
                            noteError = "No internet connection. Please reconnect to save this note."
                        } else {
                            noteError = null
                            noteSaving = true
                            userViewModel.saveNote(context, recipe.id, stepId, noteDraft) { ok ->
                                noteSaving = false
                                if (ok) {
                                    showNoteDialog = false
                                    pulse = true
                                } else {
                                    noteError = userViewModel.error.value ?: "Saving the note failed. Please try again."
                                }
                            }
                        }
                    },
                    onDelete = if (hasNote) {
                        {
                            if (isOffline) {
                                noteError = "No internet connection. Please reconnect to delete this note."
                            } else {
                                noteError = null
                                noteSaving = true
                                userViewModel.deleteNote(context, recipe.id, stepId) { ok ->
                                    noteSaving = false
                                    if (ok) {
                                        showNoteDialog = false
                                        pulse = true
                                    } else {
                                        noteError = userViewModel.error.value ?: "Deleting the note failed. Please try again."
                                    }
                                }
                            }
                        }
                    } else null,
                    onDismiss = { showNoteDialog = false }
                )
            }

//            if (showNoteDialog) {
//                NoteDialog(
//                    text = noteDraft,
//                    onTextChange = { noteDraft = it },
//                    onSave = {
//                        userViewModel.saveNote(context, recipe.id, stepId, noteDraft) { ok ->
//                            if (ok) { showNoteDialog = false; pulse = true }
//                        }
//                    },
//                    onDelete = if (hasNote) {
//                        {
//                            userViewModel.deleteNote(context, recipe.id, stepId) { ok ->
//                                if (ok) { showNoteDialog = false; pulse = true }
//                            }
//                        }
//                    } else null,
//                    onDismiss = { showNoteDialog = false }
//                )
//            }
        }
    }
}

/* ---------- Helpers ---------- */

private fun parseGramsFromInstruction(instruction: String, portions: Double): Double? {
    val regex = Regex("""(\d+(?:[.,]\d+)?)\s*(kg|g)\b""", RegexOption.IGNORE_CASE)
    val m = regex.find(instruction) ?: return null
    val value = m.groupValues[1].replace(',', '.').toDoubleOrNull() ?: return null
    val unit  = m.groupValues[2].lowercase()
    val grams = if (unit == "kg") value * 1000.0 else value
    return grams * portions
}

private fun formatWindow(window: Pair<Int, Int>): String {
    val (lo, hi) = window
    fun fmt(s: Int) = if (s % 60 == 0) "${s / 60} Min" else "${s} s"
    return if (lo == hi) fmt(lo) else "${fmt(lo)} – ${fmt(hi)}"
}

private fun gramsFromJsonOnly(action: StepActionRequest, portions: Int): Double? {
    val q = action.quantity ?: return null
    val unit = action.unit?.lowercase() ?: return null
    val p = portions.toDouble()
    return when (unit) {
        "g", "gram", "gramm", "gr" -> q * p
        "kg" -> q * 1000.0 * p
        "ml", "milliliter", "millilitre", "milliliters" -> q * p
        "l", "liter", "litre", "liters" -> q * 1000.0 * p
        "cl", "centiliter", "centiliters", "zentiliter"-> q * 10.0 * p
        "dl", "deciliter", "decilitre", "deziliter"    -> q * 100.0 * p
        else -> null
    }
}

private val AMOUNT_UNITS_IN_TEXT = setOf("g","kg","ml","l","dl","cl","el","tl")

private fun formatDE(x: Double): String {
    val asInt = kotlin.math.abs(x - x.toInt()) < 1e-9
    return if (asInt) x.toInt().toString() else java.lang.String.format(java.util.Locale.GERMAN, "%.1f", x)
}

private fun containsAmount(instruction: String, unit: String): Boolean {
    val u = unit.lowercase().trim()
    val bare = u.trimEnd('.', ':', ';') // "pck." -> "pck"

    // Ein paar übliche Synonyme/Abr., damit "Päckchen", "Pck.", "Packung" etc. erkannt werden
    val candidates: List<String> = when (bare) {
        "pck", "päckchen", "paeckchen", "packung", "pkt", "pkg" ->
            listOf("pck", "pck\\.", "päckchen", "paeckchen", "packung", "pkt", "pkg")
        "stk", "stück", "stueck" ->
            listOf("stk", "stk\\.", "stück", "stueck")
        else -> listOf(Regex.escape(bare), Regex.escape(bare) + "\\.") // Einheit ± Punkt
    }

    val alt = candidates.joinToString("|")
    // Kein \b am Ende, sondern: optionaler Punkt und dann *keine* Buchstabe/Ziffer mehr
    val pattern = Regex(
        """\b\d+(?:[.,]\d+)?\s*(?:$alt)(?![\p{L}\p{N}])""",
        RegexOption.IGNORE_CASE
    )
    return pattern.containsMatchIn(instruction)
}


/**
 * Sorgt dafür, dass die Menge (quantity + unit) im Instruction-Text vorkommt.
 * - Fehlt sie, wird sie nach dem Verb eingefügt (oder bei "mit" nach dem "mit ").
 * - Danach kannst du noch skalieren.
 */
private fun ensureAmountInInstruction(
    instruction: String,
    action: String?,
    ingredient: String?,
    quantity: Double?,
    unit: String?
): String {
    if (quantity == null || unit.isNullOrBlank()) return instruction
    val normalizedUnit = unit.lowercase()
    if (normalizedUnit.isBlank()) return instruction
    if (containsAmount(instruction, normalizedUnit)) return instruction

    if (normalizedUnit in COUNT_UNITS &&
        hasNumericQuantityBeforeIngredient(instruction, ingredient, quantity)
    ) {
        return instruction
    }

    val amount = "${formatDE(quantity)} $unit"
    val trimmed = instruction.trim()
    val parts = trimmed.split(" ", limit = 2)
    val verb = parts.firstOrNull().orEmpty()
    val rest0 = parts.getOrNull(1).orEmpty()

    // kleine Grammatik-Glättung am Satzanfang (z. B. "die"/"den"/"das")
    val rest = rest0.replaceFirst(Regex("^(die|den|das)\\s+", RegexOption.IGNORE_CASE), "")

    val actionKey = (action ?: "").lowercase()

    // Sonderfälle: lieber nach "mit " einfügen (z. B. "Bedecke die Schicht mit 400 g ...")
    if (actionKey in setOf("cover","layer","sprinkle","spread") || rest.contains(" mit ", ignoreCase = true)) {
        val replaced = Regex("\\bmit\\b\\s+", RegexOption.IGNORE_CASE).replace(rest, "mit $amount ")
        if (replaced != rest) {
            return "$verb $replaced".replace(Regex("\\s+"), " ").trim()
        }
    }

    // Sonst Standard: direkt nach dem Verb
    return "$verb $amount $rest".replace(Regex("\\s+"), " ").trim()
}

/**
 * Skaliert NUR das erste Vorkommen von "Zahl + Einheit" passend zu quantity/unit.
 * (Wichtig: erst ensureAmountInInstruction aufrufen, dann scale.)
 */
private fun scaleAmountInInstruction(
    instruction: String,
    unit: String?,
    quantity: Double?,
    portions: Int
): String {
    if (unit.isNullOrBlank() || quantity == null) return instruction
    val normalizedUnit = unit.lowercase()
    if (normalizedUnit !in AMOUNT_UNITS_IN_TEXT) return instruction

    val unitPattern = Regex("""(\d+(?:[.,]\d+)?)\s*(${Regex.escape(normalizedUnit)})\b""", RegexOption.IGNORE_CASE)
    val scaledValue = formatDE(quantity * portions.toDouble())

    var replaced = false
    return unitPattern.replace(instruction) { mr ->
        if (replaced) mr.value else { replaced = true; "$scaledValue ${mr.groupValues[2]}" }
    }
}

// ---- Zeit/Text Helpers ----
private val DURATION_TEXT_REGEX = Regex(
    """\b\d+(?:[.,]\d+)?\s*(?:sek(?:unden)?|s|min(?:uten)?|std(?:unden)?)\b""",
    RegexOption.IGNORE_CASE
)

/** 60s -> "1 Minute", 90s -> "2 Minuten", 45s -> "45 Sekunden" */
private fun fmtDE(seconds: Int): String {
    return if (seconds < 60) {
        "$seconds Sekunden"
    } else {
        val min = (seconds + 59) / 60
        if (min == 1) "1 Minute" else "$min Minuten"
    }
}

/** (lo,hi) -> "1–2 Minuten" oder "3 Minuten" */
private fun formatWindowNice(win: Pair<Int, Int>): String {
    val (lo, hi) = win
    return if (lo == hi) fmtDE(lo) else "${fmtDE(lo)} – ${fmtDE(hi)}"
}

/** Hängt die Dauer in Klammern an, falls noch nicht im Text vorhanden. */
private fun ensureTimeInInstructionText(text: String, window: Pair<Int, Int>?): String {
    if (window == null) return text
    if (DURATION_TEXT_REGEX.containsMatchIn(text)) return text
    val core = text.trim().removeSuffix(".")
    return "$core (${formatWindowNice(window)})."
}

/** Optional: wenn fälschlich Zeit im Text steht, aber kein Timer gesetzt ist → entfernen. */
private fun stripTimeFromInstructionText(text: String): String {
    return text.replace(Regex("""\s*\((?:ca\.\s*)?[^\)]*(?:sek|min|std)[^\)]*\)\.?$""", RegexOption.IGNORE_CASE), "")
}

private fun List<StepActionRequest>.dedupeAdjacentExact(): List<StepActionRequest> {
    if (isEmpty()) return this
    val out = ArrayList<StepActionRequest>(size)
    var last: StepActionRequest? = null
    for (s in this) {
        val dup = last != null &&
                last!!.instruction.trim() == s.instruction.trim() &&
                (last!!.ingredient ?: "") == (s.ingredient ?: "") &&
                (last!!.unit ?: "").lowercase() == (s.unit ?: "").lowercase() &&
                (last!!.quantity ?: Double.NaN) == (s.quantity ?: Double.NaN)
        if (!dup) {
            out += s
            last = s
        }
    }
    return out
}

private val COUNT_UNITS = setOf(
    "stk","stück","stueck",
    "pck","päckchen","paeckchen","packung","pkt","pkg",
    "dose","dosen",
    "scheibe","scheiben",
    "zehe","zehen",
    "ei","eier"
)

private fun hasNumericQuantityBeforeIngredient(
    text: String,
    ingredient: String?,
    quantity: Double?
): Boolean {
    if (ingredient.isNullOrBlank()) return false

    val ingPattern = ingredient
        .lowercase()
        .split("\\s+".toRegex())
        .filter { it.isNotBlank() }
        .joinToString("\\s+") { w ->
            val base = Regex.escape(w)
            "$base(?:e|en|er|n|s)?"
        }

    val numberOrArticle =
        if (quantity != null && kotlin.math.abs(quantity - 1.0) < 1e-9)
            """(?:\d+(?:[.,]\d+)?|ein(?:e|en|es)?)"""
        else
            """\d+(?:[.,]\d+)?"""

    val WORD = """[\p{L}\-]+"""
    val SEP  = """(?:\s|[,.;:]\s*)"""

    val pattern = Regex(
        """\b(?:$WORD$SEP){0,3}$numberOrArticle(?:$SEP$WORD){0,3}$SEP$ingPattern\b""",
        RegexOption.IGNORE_CASE
    )

    return pattern.containsMatchIn(text)
}


