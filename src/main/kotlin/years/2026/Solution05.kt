package years.`2026`

import adventOfCode.InputHandler
import adventOfCode.Solution
import adventOfCode.util.PairOf

object Solution05 : Solution<Collection<String>>(AOC_YEAR, 5) {
    override fun getInput(handler: InputHandler) = handler.getInput(" ") { it.substring(1, it.lastIndex) }

    private fun Int.orDefault(previous: Int): Int = if (this < 10_000) this else previous

    private fun pressButtons(vararg buttons: String, startValue: Int = 0): Int {
        return buttons.fold(startValue) { value, button ->
            when {
                button == "oct" -> value.toString(8).toInt()
                button == "bksp" -> value / 10
                button.first() == '*' -> value * button.drop(1).toInt()
                button.first() == '/' -> value / button.drop(1).toInt()
                button.contains("->") -> {
                    val (a, b) = button.split("->")
                    value.toString().replace(a, b).toInt()
                }
                else -> (value.toString() + button).toInt()
            }.orDefault(value)
        }
    }

    override fun solve(input: Collection<String>): PairOf<Int> {
        val ans1 = input.flatMap { first ->
            input.flatMap { second ->
                input.map { third -> pressButtons(first, second, third) }
            }
        }.toSet().sum()
        val possibleNumbers = mutableSetOf<Int>()
        val q = mutableListOf(0)
        while (q.isNotEmpty()) {
            val n = q.removeLast()
            if (n in possibleNumbers) continue
            input.forEach { q.add(pressButtons(it, startValue = n)) }
            possibleNumbers.add(n)
        }
        return Pair(ans1, possibleNumbers.sum())
    }
}
