package hsflensburg.smartcook.home.recipes.time

import kotlin.math.roundToInt

private val RANGE_SEP = Regex("[–-]")
private val HOURS   = Regex("""(\d+(?:[.,]\d+)?)\s*(?:h|std\.?|stunde[n]?)(?!\p{L})""", RegexOption.IGNORE_CASE)
private val MINUTES = Regex("""(\d+(?:[.,]\d+)?)\s*(?:min\.?|minute[n]?)(?!\p{L})""", RegexOption.IGNORE_CASE)
private val SECONDS = Regex("""(\d+(?:[.,]\d+)?)\s*(?:s|sek\.?|sekunde[n]?)(?!\p{L})""", RegexOption.IGNORE_CASE)


fun parseDurationWindow(instruction: String): Pair<Int, Int>? {
    val t = instruction.lowercase()

    fun num(s: String) = s.replace(',', '.').toDouble()

    var minSec = 0.0
    var maxSec = 0.0
    var found = false

    HOURS.findAll(t).forEach { m ->
        val part = m.groupValues[1]
        val sides = part.split(RANGE_SEP).map { it.trim() }
        val lo = num(sides.first()) * 3600
        val hi = num(sides.last())  * 3600
        minSec += lo; maxSec += hi; found = true
    }

    MINUTES.findAll(t).forEach { m ->
        val part = m.groupValues[1]
        val sides = part.split(RANGE_SEP).map { it.trim() }
        val lo = num(sides.first()) * 60
        val hi = num(sides.last())  * 60
        minSec += lo; maxSec += hi; found = true
    }

    SECONDS.findAll(t).forEach { m ->
        val part = m.groupValues[1]
        val sides = part.split(RANGE_SEP).map { it.trim() }
        val lo = num(sides.first())
        val hi = num(sides.last())
        minSec += lo; maxSec += hi; found = true
    }

    return if (found) minSec.roundToInt() to maxSec.roundToInt() else null
}

fun formatMMSS(sec: Int): String {
    val m = sec / 60
    val s = sec % 60
    return if (m >= 60) {
        val h = m / 60
        val mm = m % 60
        "%d:%02d:%02d".format(h, mm, s)
    } else "%02d:%02d".format(m, s)
}

