package years.`2026`

import adventOfCode.InputHandler
import adventOfCode.Solution
import adventOfCode.util.PairOf
import kotlin.math.sqrt

object Solution08 : Solution<Triple<String, Long, Long>>(AOC_YEAR, 8) {
    override fun getInput(handler: InputHandler): Triple<String, Long, Long> {
        val (seed, start, length) = handler.getInput("\n").map { it.substringAfter(": ") }
        return Triple(seed, start.toLong(), length.toLong())
    }

    private fun getIteration(addedLetters: Long): Long {
        val n = (sqrt(8 * addedLetters + 1.0).toLong() - 1) / 2
        return if (n * (n + 1) / 2 < addedLetters) n + 1 else n
    }

    private fun getLetter(seed: String, position: Long): Char {
        val length = seed.length
        var p = position
        while (p > length) {
            val addedLetters = p - length
            val n = getIteration(addedLetters)
            val prevLength = length + n * (n - 1) / 2
            val i = p - prevLength
            p = 2 * n - i
        }
        return seed[p.toInt() - 1]
    }

    private fun getPassword(seed: String, start: Long, length: Long): String {
        return (0..<length).map { getLetter(seed, start + it) }.joinToString("")
    }

    override fun solve(input: Triple<String, Long, Long>): PairOf<String> {
        val (seed, start, length) = input
        return Pair(
            getPassword(seed, start, length),
            getPassword(seed, start + 100_000_000_000_000L, length)
        )
    }
}
