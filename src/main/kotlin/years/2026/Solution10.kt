package years.`2026`

import adventOfCode.InputHandler
import adventOfCode.Solution
import adventOfCode.util.PairOf
import adventOfCode.util.Point2D
import adventOfCode.util.plus
import java.util.PriorityQueue
import kotlin.collections.ArrayDeque
import kotlin.collections.set

object Solution10 : Solution<Collection<List<String>>>(AOC_YEAR, 10) {
    private val DIRECTIONS = sequenceOf(-1 to 0, 0 to 1, 1 to 0, 0 to -1)

    override fun getInput(handler: InputHandler) = handler.getInput("\n\n") { it.split('\n') }

    private fun getDistanceMap(shelters: List<Point2D>, walls: Set<Point2D>): Map<Point2D, Int> {
        val dist = shelters.associateWith { 0 }.toMutableMap()
        shelters.forEach { start ->
            val q = ArrayDeque<Point2D>()
            q.add(start)
            while (q.isNotEmpty()) {
                val p = q.removeFirst()
                DIRECTIONS.map(p::plus).forEach { adj ->
                    if (adj !in dist && adj !in walls) {
                        dist[adj] = dist.getValue(p) + 1
                        q.add(adj)
                    }
                }
            }
        }
        return dist
    }

    private fun getIndependentLength(robots: List<Point2D>, dist: Map<Point2D, Int>): Int {
        return robots.sumOf(dist::getValue)
    }

    private fun Point2D.tryMove(direction: Point2D, tiles: Set<Point2D>): Point2D {
        val moved = this + direction
        return if (moved in tiles) moved else this
    }

    private fun getSimultaneousLength(robots: List<Point2D>, shelters: List<Point2D>, dist: Map<Point2D, Int>): Int {
        fun h(state: List<Point2D>) = state.maxOf(dist::getValue)

        val best = mutableMapOf(robots to 0)
        val q = PriorityQueue<Triple<Int, Int, List<Point2D>>> { a, b -> a.first - b.first }
        q.add(Triple(h(robots), 0, robots))
        while (q.isNotEmpty()) {
            val (_, g, state) = q.remove()
            if (state == shelters) return g
            if (g > best.getOrDefault(state, Int.MAX_VALUE)) continue
            DIRECTIONS.forEach { d ->
                val newState = state.map { it.tryMove(d, dist.keys) }
                val newG = g + 1
                if (newG < best.getOrDefault(newState, Int.MAX_VALUE)) {
                    best[newState] = newG
                    q.add(Triple(newG + h(newState), newG, newState))
                }
            }
        }
        return 1
    }

    override fun solve(input: Collection<List<String>>): PairOf<Long> {
        var ans1 = 1L
        var ans2 = 1L
        input.forEach { region ->
            val robots = mutableListOf<Point2D>()
            val shelters = mutableListOf<Point2D>()
            val walls = mutableSetOf<Point2D>()
            region.withIndex().forEach { (i, row) ->
                row.withIndex().forEach { (j, c) ->
                    when (c) {
                        '@' -> robots.add(i to j)
                        'S' -> shelters.add(i to j)
                        '#' -> walls.add(i to j)
                    }
                }
            }
            val dist = getDistanceMap(shelters, walls)
            ans1 *= getIndependentLength(robots, dist)
            ans2 *= getSimultaneousLength(robots, shelters, dist)
        }
        return Pair(ans1, ans2)
    }
}
