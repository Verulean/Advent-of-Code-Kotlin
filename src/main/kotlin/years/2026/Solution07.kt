package years.`2026`

import adventOfCode.InputHandler
import adventOfCode.Solution
import adventOfCode.util.PairOf
import adventOfCode.util.Point2D
import com.microsoft.z3.ArithExpr
import com.microsoft.z3.Context
import com.microsoft.z3.Model
import com.microsoft.z3.Status

object Solution07 : Solution<Collection<String>>(AOC_YEAR, 7) {
    override fun getInput(handler: InputHandler) = handler.getInput("\n")

    private operator fun<T> List<T>.component6() = this[5]

    private fun String.asPoint(): Point2D {
        val (x, y) = this.split(',').map(String::toInt)
        return Pair(x, y)
    }

    private fun MutableMap<String, PairOf<ArithExpr>>.getVars(context: Context, name: String): PairOf<ArithExpr> {
        return this.getOrPut(name) {
            val x = context.mkRealConst("x$name")
            val y = context.mkRealConst("y$name")
            Pair(x, y)
        }
    }

    private fun Model.getPosition(variables: PairOf<ArithExpr>): String {
        val x = this.eval(variables.first, true)
        val y = this.eval(variables.second, true)
        return "$x,$y"
    }

    override fun solve(input: Collection<String>): Pair<Any?, Any?> {
        val context = Context()
        val solver = context.mkSolver()

        val vars = mutableMapOf<String, PairOf<ArithExpr>>()

        input.map { it.split(' ') }.forEach { pieces ->
            when (pieces.size) {
                4 -> { // <location> is at <x,y>
                    val (loc, _, _, pos) = pieces
                    val (x, y) = pos.asPoint()
                    val (xVar, yVar) = vars.getVars(context, loc)
                    solver.add(
                        context.mkEq(xVar, context.mkReal(x)),
                        context.mkEq(yVar, context.mkReal(y))
                    )
                }

                5 -> { // <a> is <offset> from <b>
                    val (a, _, offset, _, b) = pieces
                    val (dx, dy) = offset.asPoint()
                    val (xA, yA) = vars.getVars(context, a)
                    val (xB, yB) = vars.getVars(context, b)
                    solver.add(
                        context.mkEq(xA, context.mkAdd(xB, context.mkReal(dx))),
                        context.mkEq(yA, context.mkAdd(yB, context.mkReal(dy)))
                    )
                }

                6 -> { // <a> is between <b> and <c>
                    val (a, _, _, b, _, c) = pieces
                    val (xA, yA) = vars.getVars(context, a)
                    val (xB, yB) = vars.getVars(context, b)
                    val (xC, yC) = vars.getVars(context, c)
                    solver.add(
                        context.mkEq(xA, context.mkDiv(context.mkAdd(xB, xC), context.mkReal(2))),
                        context.mkEq(yA, context.mkDiv(context.mkAdd(yB, yC), context.mkReal(2)))
                    )
                }
            }
        }

        assert(solver.check() == Status.SATISFIABLE)
        val model = solver.model
        return Pair(
            model.getPosition(vars.getVars(context, "SHOVEL")),
            model.getPosition(vars.getVars(context, "X"))
        )
    }
}
