package hsflensburg.smartcook.home.recipes.icons

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.painter.Painter
import kotlinx.serialization.*
import kotlinx.serialization.json.Json
import org.jetbrains.compose.resources.ExperimentalResourceApi
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.Resource
import smartcook.composeapp.generated.resources.Res
import smartcook.composeapp.generated.resources.*

@Serializable
private data class KeywordRules(val map: Map<String, List<String>>)

object ActionIconResolver {
    private var rules: List<Pair<String,String>> = emptyList()
    private const val DEFAULT_ICON_KEY = "_default"
    private val ICONS = mapOf(

        "dice" to Res.drawable.ic_dice,
        "julienne" to Res.drawable.ic_julienne,
        "slice" to Res.drawable.ic_slice,
        "cut" to Res.drawable.ic_cut,
        "chop" to Res.drawable.ic_chop,
        "peel" to Res.drawable.ic_peel,
        "grate" to Res.drawable.ic_grate,
        //"mash" to Res.drawable.ic_mash,
        //"crush" to Res.drawable.ic_crush,
        "mix" to Res.drawable.ic_mix,
        "stir" to Res.drawable.ic_stir,
        "fold" to Res.drawable.ic_fold,
        "whisk" to Res.drawable.ic_whisk,
        "blend" to Res.drawable.ic_blend,
        "season" to Res.drawable.ic_season,
        //"salt" to Res.drawable.ic_salt,
        //"pepper" to Res.drawable.ic_pepper,
        "brush" to Res.drawable.ic_brush,
        "drizzle" to Res.drawable.ic_drizzle,
        "marinate" to Res.drawable.ic_marinate,
        "coat" to Res.drawable.ic_coat,
        "flour" to Res.drawable.ic_flour,
        "preheat" to Res.drawable.ic_preheat,
        "bake" to Res.drawable.ic_bake,
        "fry" to Res.drawable.ic_fry,
        "deep_fry" to Res.drawable.ic_deep_fry,
        "grill" to Res.drawable.ic_grill,
        "roast" to Res.drawable.ic_roast,
        "boil" to Res.drawable.ic_boil,
        "simmer" to Res.drawable.ic_simmer,
        "steam" to Res.drawable.ic_steam,
        //"braise" to Res.drawable.ic_braise,
        "deglaze" to Res.drawable.ic_deglaze,
        "reduce" to Res.drawable.ic_reduce,
        "thicken" to Res.drawable.ic_thicken,
        "strain" to Res.drawable.ic_strain,
        "drain" to Res.drawable.ic_drain,
        "rest" to Res.drawable.ic_rest,
        "proof" to Res.drawable.ic_proof,
        "chill" to Res.drawable.ic_chill,
        "freeze" to Res.drawable.ic_freeze,
        "thaw" to Res.drawable.ic_thaw,
        "roll" to Res.drawable.ic_roll,
        "knead" to Res.drawable.ic_knead,
        "shape" to Res.drawable.ic_shape,
        "portion" to Res.drawable.ic_portion,
        "wash" to Res.drawable.ic_wash,
        "dry" to Res.drawable.ic_dry,
        "microwave" to Res.drawable.ic_microwave,
        "air_fry" to Res.drawable.ic_air_fry,
        "plate" to Res.drawable.ic_plate,
        "serve" to Res.drawable.ic_serve,
        "garnish" to Res.drawable.ic_garnish,
        "add" to Res.drawable.ic_add,
        "pour" to Res.drawable.ic_pour,
        "place" to Res.drawable.ic_place,
        "fill" to Res.drawable.ic_fill,
        "smooth" to Res.drawable.ic_smooth,
        "grease" to Res.drawable.ic_grease,
        "line_pan" to Res.drawable.ic_line_pan,
        "heat" to Res.drawable.ic_heat,
        "cool" to Res.drawable.ic_cool,
        "set_aside" to Res.drawable.ic_set_aside,
        "press" to Res.drawable.ic_press,
        "score" to Res.drawable.ic_score,
        "sieve" to Res.drawable.ic_sieve,
        "prepare" to Res.drawable.ic_prepare,
        "melt" to Res.drawable.ic_melt,
        "cover" to Res.drawable.ic_cover,
        "layer" to Res.drawable.ic_layer,
        "sprinkle" to Res.drawable.ic_sprinkle,
        DEFAULT_ICON_KEY to Res.drawable.ic_default,
        )

    private fun normalize(s: String) = s.lowercase()
        .replace('ä','a').replace('ö','o').replace('ü','u').replace('ß','s')

    @OptIn(org.jetbrains.compose.resources.ExperimentalResourceApi::class)
    suspend fun init() {
        if (rules.isNotEmpty()) return
        val bytes = Res.readBytes("files/keywords.json")
        val parsed = Json.decodeFromString<Map<String, List<String>>>(bytes.decodeToString())
        rules = parsed
            .flatMap { (icon, needles) -> needles.map { normalize(it) to icon } }
            .sortedByDescending { it.first.length }
    }

    fun pickIconKey(instruction: String, explicitAction: String?): String {
        explicitAction?.lowercase()?.let { if (ICONS.containsKey(it)) return it }
        val text = normalize(instruction)
        val hit = rules.firstOrNull { (needle, _) -> text.contains(needle) }
        return hit?.second ?: DEFAULT_ICON_KEY
    }

    @Composable
    fun painterForOrNull(iconKey: String?): Painter? {
        val resId = ICONS[iconKey] ?: ICONS[DEFAULT_ICON_KEY]!!
        return painterResource(resId)
    }

}