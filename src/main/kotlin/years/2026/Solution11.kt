package years.`2026`

import adventOfCode.InputHandler
import adventOfCode.Solution
import adventOfCode.util.PairOf
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sign

typealias Range = PairOf<Long>
typealias MultiRange = List<Range>

private val rangeComparator = Comparator<Range> { a, b ->
    val diff = (a.first - b.first).sign
    if (diff != 0) diff else (a.second - b.second).sign
}

private infix fun MultiRange.and(bounds: Range): MultiRange {
    val (low, high) = bounds
    return this.map { (a, b) -> max(a, low) to min(b, high) }
}

private infix fun MultiRange.except(bounds: Range): MultiRange {
    val (low, high) = bounds
    return this.flatMap { (a, b) -> sequenceOf(
        a to min(b, low - 1),
        max(a, high + 1) to b
    )}
}

private fun normalize(range: MultiRange): MultiRange {
    val normalized = mutableListOf<Range>()
    range.filter { it.first <= it.second }.sortedWith(rangeComparator).forEach { (a, b) ->
        val prev = normalized.lastOrNull()
        if (prev != null && a <= prev.second + 1) {
            normalized[normalized.lastIndex] = prev.first to max(prev.second, b)
        } else {
            normalized.add(a to b)
        }
    }
    return normalized
}

class Instruction(instr: String) {
    private val subtract: Boolean
    private val n: Long
    private val comparison: Pair<Char, Long>?
    private val infinity = Long.MAX_VALUE / 4

    init {
        val pieces = instr.split(' ')
        val (a, _, b) = pieces.subList(2, 5)
        if (a == "acc") {
            subtract = false
            n = b.toLong()
        } else {
            subtract = true
            n = a.toLong()
        }
        val condition = pieces.drop(7)
        comparison = if (condition.isEmpty()) {
            null
        } else {
            val (cmp, x) = condition
            Pair(cmp[0], x.toLong())
        }
    }

    fun run(acc: Long): Long {
        if (
            comparison == null ||
            (comparison.first == '>' && acc > comparison.second) ||
            (comparison.first == '<' && acc < comparison.second)
            ) {
            return if (subtract) n - acc else acc + n
        }
        return acc
    }

    fun run(range: MultiRange): MultiRange {
        val transformed = if (subtract) {
            range.map { (a, b) -> n - b to n - a }
        } else {
            range.map { (a, b) -> a - n to b - n }
        }
        if (comparison == null) return transformed
        val (cmp, x) = comparison
        val bounds = if (cmp == '>') {
            (x + 1) to infinity
        } else {
            -infinity to (x - 1)
        }
        return normalize((transformed and bounds) + (range except bounds))
    }
}

object Solution11 : Solution<List<Instruction>>(AOC_YEAR, 11) {
    override fun getInput(handler: InputHandler) = handler.getInput("\n") { Instruction(it) }

    override fun solve(input: List<Instruction>): PairOf<Long> {
        val year = AOC_YEAR.toLong()
        val ans1 = input.fold(year) { acc, instr -> instr.run(acc) }
        val ans2 = input.reversed()
            .fold(listOf(year to year)) { inputs, instr ->
                instr.run(inputs)
            }.sumOf { (a, b) -> b - a + 1 }
        return Pair(ans1, ans2)
    }
}
