package years.`2026`

import adventOfCode.InputHandler
import adventOfCode.Solution
import adventOfCode.util.Counter
import adventOfCode.util.PairOf
import adventOfCode.util.ints

object Solution01 : Solution<List<Int>>(AOC_YEAR, 1) {
    override fun getInput(handler: InputHandler) = handler.getInput().ints()

    override fun solve(input: List<Int>): PairOf<Int> {
        val counter = Counter(input)
        val sortedIds = counter.entries.sortedByDescending { it.value }.map { it.key }
        val ans1 = sortedIds.take(3).fold(1, Int::times)
        val ans2 = sortedIds.takeLast(3).fold(1, Int::times)
        return Pair(ans1, ans2)
    }
}
