package years.`2026`

import adventOfCode.InputHandler
import adventOfCode.Solution
import adventOfCode.util.PairOf
import adventOfCode.util.combinations
import adventOfCode.util.minus
import adventOfCode.util.plus

object Solution03 : Solution<List<CharArray>>(AOC_YEAR, 3) {
    override fun getInput(handler: InputHandler) = handler.getInput("\n") { it.toCharArray() }

    override fun solve(input: List<CharArray>): PairOf<Int> {
        val trees = input.withIndex().flatMap { (i, row) ->
            row.withIndex().filter { (_, c) -> c == '#' }.map { (j, _) -> i to j }
        }.toSet()

        var orthogonalSides = 0
        var sides = 0
        trees.combinations(2).forEach { (first, second) ->
            val (dx, dy) = second - first
            val isOrthogonal = dx == 0 || dy == 0
            if (first + (-dy to dx) in trees && second + (-dy to dx) in trees) {
                sides++
                if (isOrthogonal) orthogonalSides++
            }
            if (first + (dy to -dx) in trees && second + (dy to -dx) in trees) {
                sides++
                if (isOrthogonal) orthogonalSides++
            }
        }

        return Pair(orthogonalSides / 4, sides / 4)
    }
}
