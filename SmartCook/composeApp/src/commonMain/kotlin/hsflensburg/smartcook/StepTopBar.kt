package hsflensburg.smartcook

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Icon
import androidx.compose.material.IconButton
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Surface
import androidx.compose.material.Text
import androidx.compose.material.TopAppBar
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Checklist
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import hsflensburg.smartcook.home.recipes.notes.NoteBadge
import hsflensburg.smartcook.ui.theme.MossGreen
import hsflensburg.smartcook.ui.theme.OnLightInk
import androidx.compose.ui.unit.sp

//fun compactTitle(raw: String): String {
//    // Zusätze entfernen & normalisieren
//    val cleaned = raw
//        .replace(Regex("""\s*[\(\[\{].*?[\)\]\}]\s*"""), " ")
//        .replace(Regex("""\b(der welt|aller zeiten|überhaupt|originalrezept)\b""", RegexOption.IGNORE_CASE), " ")
//        .replace(Regex("""[|:/–—\-]+"""), " ")
//        .replace(Regex("""\s+"""), " ")
//        .trim()
//    if (cleaned.isEmpty()) return raw.trim()
//
//    val tokens = cleaned.split(" ").filter { it.isNotBlank() }
//    val articles = setOf("der","die","das","den","dem","des","ein","eine","einen","einem","einer","eines")
//    val connectors = setOf("mit","ohne","und","oder","für","vom","von","am","im","auf","in","an","zum","zur","bei","beim","wie","nach","über","unter","zwischen","gegen","bis","durch","aus","sowie","plus")
//    val stop = articles + connectors
//
//    val categories = setOf(
//        "torte","kuchen","pizza","suppe","salat","auflauf","brot","brötchen","burger",
//        "risotto","curry","lasagne","gulasch","eintopf","quiche","tarte","pudding",
//        "dessert","sauce","soße","dip","gnocchi","nudeln","pasta","pfannkuchen",
//        "waffel","waffeln","brownie","brownies","muffin","muffins"
//    )
//
//    fun cap(s: String) = s.replaceFirstChar { if (it.isLowerCase()) it.titlecase() else it.toString() }
//    fun isJunk(w: String) = Regex(
//        """^(einfach|schnell|beste\w*|perfekt\w*|klassisch\w*|original\w*|hausgemacht\w*|lecker\w*|köstlich\w*|mega|genial|gut)$""",
//        RegexOption.IGNORE_CASE
//    ).matches(w)
//
//    // 1) Rechts nach zusammengesetzten Wörtern suchen (…kuchen, …salat, …torte, …)
//    for (t in tokens.asReversed()) {
//        val low = t.lowercase()
//        val hit = categories.firstOrNull { low.endsWith(it) }
//        if (hit != null && low != hit) return cap(t)  // Apfelkuchen, Kartoffelsalat, …
//    }
//
//    // 2) Letztes Wort ist Kategorie? -> evtl. mit sinnvollem Wort davor kombinieren
//    val last = tokens.last()
//    if (last.lowercase() in categories) {
//        // sinnvolles Wort vor der Kategorie suchen (kein Stop-/Junkwort)
//        val prev = tokens
//            .dropLast(1)
//            .asReversed()
//            .firstOrNull { it.lowercase() !in stop && !isJunk(it) }
//        return if (prev != null) "${cap(prev)} ${cap(last)}" else cap(last)
//        // Beispiele: "Kinder Bueno Torte" -> "Bueno Torte", "Pizza Margherita" -> "Margherita Pizza"
//    }
//
//    // 3) Fallback: erstes sinnvolles Nomen-ähnliches Wort
//    val core = tokens.firstOrNull {
//        val low = it.lowercase()
//        low !in stop && !isJunk(it) && it.firstOrNull()?.isUpperCase() == true
//    } ?: tokens.first()
//
//    return cap(core)
//}



@Composable
fun StepTopBar(
    title: String,
    onBack: () -> Unit,
    onEdit: (() -> Unit)? = null,
    hasNote: Boolean = false,
    pulsing: Boolean = false
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth(),
        color = MossGreen,
        contentColor = OnLightInk,
        elevation = 8.dp,
        shape = RoundedCornerShape(bottomStart = 12.dp, bottomEnd = 12.dp)
    ) {
        TopAppBar(
            backgroundColor = Color.Transparent,
            contentColor = OnLightInk,
            elevation = 0.dp
        ) {
            androidx.compose.foundation.layout.Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Back
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Zurück")
                }

                // Titel in der Mitte, bekommt den restlichen Platz
                Text(
                    text = title,
                    modifier = Modifier
                        .weight(1f)           // nimmt Raum zwischen den Icons
                        .padding(horizontal = 8.dp),
                    textAlign = TextAlign.Center,
                    softWrap = true,
                    maxLines = 2,             // 1..n nach Wunsch
                    overflow = TextOverflow.Ellipsis
                )

                // Edit / Badge rechts (oder Spacer, wenn null)
                if (onEdit != null) {
                    Box(
                        modifier = Modifier.size(48.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        IconButton(onClick = onEdit, modifier = Modifier.matchParentSize()) {
                            Icon(Icons.Filled.EditNote, contentDescription = "Notizen")
                        }
                        NoteBadge(
                            show = hasNote,
                            pulsing = pulsing,
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .offset(x = (-3).dp, y = 3.dp)
                        )
                    }
                } else {
                    // Platzhalter, damit der Titel wirklich mittig bleibt
                    Box(modifier = Modifier.size(48.dp))
                }
            }
        }
    }
}


