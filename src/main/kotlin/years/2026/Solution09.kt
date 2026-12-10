package years.`2026`

import adventOfCode.InputHandler
import adventOfCode.Solution
import adventOfCode.util.PairOf
import adventOfCode.util.Point2D
import adventOfCode.util.plus

typealias Edge = Set<Point2D>

object Solution09 : Solution<List<String>>(AOC_YEAR, 9) {
    private val UP = Pair(-1, 0)
    private val DOWN = Pair(1, 0)
    private val LEFT = Pair(0, -1)
    private val RIGHT = Pair(0, 1)

    private val DIRECTIONS = sequenceOf(UP, DOWN, LEFT, RIGHT)

    private val TRACE_DIRECTIONS = mapOf(
        '|' to setOf(UP, DOWN),
        '-' to setOf(LEFT, RIGHT),
        'F' to setOf(DOWN, RIGHT),
        '7' to setOf(DOWN, LEFT),
        'L' to setOf(UP, RIGHT),
        'J' to setOf(UP, LEFT)
    )

    private val DIRECTIONS_TRACE = TRACE_DIRECTIONS.map { it.value to it.key }.associate { it }

    private val TRACE_COSTS = mapOf(
        '|' to 2,
        '-' to 3,
        'F' to 5,
        '7' to 7,
        'L' to 11,
        'J' to 13
    )

    override fun getInput(handler: InputHandler) = handler.getInput("\n")

    private fun populateStates(adjEdges: Map<Point2D, Collection<Edge>>, edgeStates: MutableMap<Edge, Boolean?>, checkLoop: Boolean) {
        var changed = true
        while (changed) {
            changed = false
            // update positions where the connected edges are known
            adjEdges.forEach { (_, edges) ->
                val connected = mutableSetOf<Edge>()
                val unknown = mutableSetOf<Edge>()
                edges.forEach {
                    when (edgeStates[it]) {
                        true -> connected.add(it)
                        null -> unknown.add(it)
                        else -> {}
                    }
                }
                if (unknown.isEmpty()) return@forEach
                if (connected.size == 2) {
                    unknown.forEach { edgeStates[it] = false }
                    changed = true
                } else if (connected.size + unknown.size == 2) {
                    unknown.forEach { edgeStates[it] = true }
                    changed = true
                }
            }
            if (!checkLoop) continue
            val chainEnds = adjEdges.keys.associateWith { it }.toMutableMap()
            fun getEnd(p: Point2D): Point2D {
                var ret = p
                while (chainEnds[ret] != ret) {
                    chainEnds[ret] = chainEnds.getValue(chainEnds.getValue(ret))
                    ret = chainEnds.getValue(ret)
                }
                return ret
            }
            // connect known edges together
            edgeStates.forEach { (edge, state) ->
                if (state == true) {
                    val (end1, end2) = edge.map(::getEnd)
                    if (end1 != end2) {
                        chainEnds[end1] = end2
                        chainEnds[end2] = end1
                    }
                }
            }
            val loopSizes = mutableMapOf<Point2D, Int>()
            adjEdges.forEach { (p, _) ->
                val end = getEnd(p)
                loopSizes[end] = loopSizes.getOrDefault(end, 0) + 1
            }
            // disconnect any edges that would make an undersized loop
            edgeStates.forEach { (edge, state) ->
                if (state != null) return@forEach
                val (end1, end2) = edge.map(::getEnd)
                if (end1 == end2 && loopSizes.getValue(end1) < adjEdges.size) {
                    edgeStates[edge] = false
                    changed = true
                }
            }
        }
    }

    private fun timePrint(positions: Set<Point2D>, edgeStates: Map<Edge, Boolean?>): Long {
        var ret = 0L
        positions.forEach { p ->
            val connected = DIRECTIONS.filter { d ->
                val adj = p + d
                adj in positions && edgeStates[setOf(p, adj)] == true
            }.toSet()
            DIRECTIONS_TRACE[connected]?.let {
                ret += TRACE_COSTS.getValue(it) * (p.first + 1000 * p.second + 1)
            }
        }
        return ret
    }

    override fun solve(input: List<String>): PairOf<Long> {
        val positions = input.withIndex().flatMap { (i, row) ->
            row.withIndex()
                .filter { (_, c) -> c != '#' }
                .map { (j, _) -> Pair(i, j) }
        }.toSet()

        // build adjacency map and initialize edge states
        val adjEdges = positions.associateWith { mutableListOf<Edge>() }
        var edgeStates = mutableMapOf<Edge, Boolean?>()
        positions.forEach { p ->
            sequenceOf(DOWN, RIGHT).forEach { d ->
                val adj = p + d
                if (adj in positions) {
                    val edge = setOf(p, adj)
                    edgeStates[edge] = null
                    adjEdges[p]?.add(edge)
                    adjEdges[adj]?.add(edge)
                }
            }
        }

        // update edge states with given traces
        positions.forEach { p ->
            val c = input[p.first][p.second]
            TRACE_DIRECTIONS[c]?.let { directions ->
                DIRECTIONS.forEach { d ->
                    val adj = p + d
                    if (adj in positions) {
                        edgeStates[setOf(p, adj)] = d in directions
                    }
                }
            }
        }

        // Part 1
        populateStates(adjEdges, edgeStates, checkLoop = false)
        val ans1 = timePrint(positions, edgeStates)

        // Part 2
        populateStates(adjEdges, edgeStates, checkLoop = true)
        val ans2 = timePrint(positions, edgeStates)

        return Pair(ans1, ans2)
    }
}
