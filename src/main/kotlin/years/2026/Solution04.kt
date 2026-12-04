package years.`2026`

import adventOfCode.InputHandler
import adventOfCode.Solution
import adventOfCode.util.PairOf

object Solution04 : Solution<Collection<String>>(AOC_YEAR, 4) {
    override fun getInput(handler: InputHandler) = handler.getInput("\n")

    private fun findMinInstructions(barcode: String): Int {
        val n = barcode.length
        (1..<n).forEach { chunkLength ->
            if ((0..<chunkLength).all { startIndex ->
                val characters = (startIndex..<n step chunkLength)
                    .map(barcode::get)
                    .toSet()
                (characters - setOf('?')).size < 2
            }) {
                return chunkLength
            }
        }
        return n
    }

    override fun solve(input: Collection<String>): PairOf<Int> {
        val ans1 = input.sumOf(::findMinInstructions)
        val ans2 = findMinInstructions(input.joinToString(""))
        return Pair(ans1, ans2)
    }
}
