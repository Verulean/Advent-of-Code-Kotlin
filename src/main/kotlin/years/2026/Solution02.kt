package years.`2026`

import adventOfCode.InputHandler
import adventOfCode.Solution
import adventOfCode.util.Counter
import adventOfCode.util.PairOf

object Solution02 : Solution<String>(AOC_YEAR, 2) {
    val colorKey = "roygbv".withIndex().associate { it.value to it.index }

    private fun Int.distanceTo(other: Int): Int {
        val distance = ((other - this) + 6) % 6
        return if (distance == 0) 6 else distance
    }

    override fun getInput(handler: InputHandler) = handler.getInput().trim()

    override fun solve(input: String): PairOf<Int> {
        val program = input.map(colorKey::getValue)
        val ans1 = program.fold(0 to 0) { (currColor, distance), newColor ->
            newColor to (distance + currColor.distanceTo(newColor))
        }.second

        val colorCounts = Counter(program)
        val ans2 = "rvbgyo".map(colorKey::getValue).fold(0 to 0) { (currColor, distance), newColor ->
            val count = colorCounts.getOrDefault(newColor, 0)
            if (count == 0) {
                currColor to distance
            } else {
                newColor to distance + currColor.distanceTo(newColor) + 6 * (count - 1)
            }
        }.second
        return Pair(ans1, ans2)
    }
}
