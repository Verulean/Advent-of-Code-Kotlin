package years.`2026`

import adventOfCode.InputHandler
import adventOfCode.Solution
import adventOfCode.util.Point2D
import adventOfCode.util.minus
import adventOfCode.util.plus
import adventOfCode.util.times
import kotlin.math.sqrt

typealias Light = Int
typealias ConnectionMap = MutableMap<Int, MutableSet<Int>>

object Solution06 : Solution<Collection<String>>(AOC_YEAR, 6) {
    override fun getInput(handler: InputHandler) = handler.getInput("\n")

    private fun ConnectionMap.connect(a: Light, b: Light) {
        this.getOrPut(a) { mutableSetOf() }.add(b)
        this.getOrPut(b) { mutableSetOf() }.add(a)
    }

    private fun Point2D.transform(signs: Point2D, swapAxes: Boolean): Point2D {
        val (x, y) = this * signs
        return if (swapAxes) Pair(x, y) else Pair(y, x)
    }

    private fun getDistanceMap(start: Light, connections: ConnectionMap): Map<Light, Int> {
        val distanceMap = mutableMapOf(start to 0)
        val q = ArrayDeque(listOf(start))
        while (q.isNotEmpty()) {
            val light = q.removeFirst()
            val newDistance = distanceMap.getValue(light) + 1
            connections.getValue(light)
                .filterNot(distanceMap::containsKey)
                .forEach {
                    distanceMap[it] = newDistance
                    q.add(it)
                }
        }
        return distanceMap
    }

    override fun solve(input: Collection<String>): Pair<Int, String?> {
        val connections = mutableMapOf<Light, MutableSet<Light>>()
        input.forEach { line ->
            val (a, b) = line.split('-')
            val light = a.toInt()
            b.split(',').map(String::toInt).forEach { connections.connect(light, it) }
        }

        // Part 1
        val lights = connections.keys.toMutableSet()
        while (lights.size > 1) {
            val edgeLights = lights.filter { connections.getValue(it).intersect(lights).size < 4 }.toSet()
            lights.removeAll(edgeLights)
        }
        val ans1 = lights.single()

        // Part 2
        val corners = connections.filter { it.value.size == 2 }.map { it.key }
        val corner1 = corners.first()
        val distCorner1 = getDistanceMap(corner1, connections)
        val corner2 = corners.drop(1).minBy(distCorner1::getValue)
        val distCorner2 = getDistanceMap(corner2, connections)

        // calculate positions letting `corner` be the origin and `corner2` be (N - 1, 0)
        val N = sqrt(connections.size.toDouble()).toInt()
        val relativePositions = connections.keys.associate { light ->
            val dist1 = distCorner1.getValue(light)
            val dist2 = distCorner2.getValue(light)
            val x = (dist1 - dist2 + N - 1) / 2
            val y = dist1 - x
            light to Pair(x, y)
        }
        val relPos1 = relativePositions.getValue(1)

        // find the transformation that puts the lights in the correct positions
        val pos1 = Pair(47, 30)
        val pos2 = Pair(29, 59)
        val pos3 = Pair(56, 35)
        sequenceOf(1 to 1, 1 to -1, -1 to 1, -1 to -1).forEach { signs ->
            sequenceOf(false, true).forEach { swapAxes ->
                val p1 = relPos1.transform(signs, swapAxes)
                val offset = pos1 - p1
                fun getPos(light: Light): Point2D = relativePositions.getValue(light).transform(signs, swapAxes) + offset
                if (getPos(2) == pos2 && getPos(3) == pos3) {
                    val (x, y) = getPos(2026)
                    return Pair(ans1, "$x,$y")
                }
            }
        }

        return Pair(ans1, null)
    }
}
