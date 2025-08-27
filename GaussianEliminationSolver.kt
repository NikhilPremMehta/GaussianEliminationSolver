import java.math.BigDecimal
import java.math.RoundingMode
import kotlin.math.round

abstract class GaussianEliminationSolver(var m : Matrix) {

    val origMatrix = m.copy()

    fun solve() {
        var row = 0
        var col = 0
        while (row<m.numRows && col < m.numCols) {
            println(m)
            if(swapRowWithNonZeroCol(row,col)) {
                reduceCol(row, col)
                scaleRow(row, col)
            } else {
                col++
                continue
            }
            row++
            col++
        }
        getSol()
    }

    fun reduceCol(row : Int, col : Int) {
        for (i in 0..<m.numRows) {
            if (i != row && m[i][col] != BigDecimal.valueOf(0.0)) {
                val mul = -m[i][col] / m[row][col]
                m.multRow(row,mul)
                m.addRows(i,row)
//                m.m.forEach { x -> x.replaceAll {v -> BigDecimal(v)
//                    .setScale(5, RoundingMode.DOWN) // Truncate after 5 decimals
//                    .toDouble() } }
            }
        }
    }

    fun swapRowWithNonZeroCol(row: Int,col: Int) : Boolean {
        for (i in row..<m.numRows) {
            if (m[i][col] != BigDecimal.valueOf(0.0)) {
                m.swapRows(row,i)
                return true
            }
        }
        return false
    }

    fun scaleRow(row: Int,col: Int) {
        m.multRow(row,BigDecimal.valueOf(1)/m[row][col])
    }

    abstract fun getSol()

}

class SystemOfLinearEquationsSolver(m : Matrix) : GaussianEliminationSolver(m){
    override fun getSol() { //NEED TO FIX THIS - ARRAY SHOULD BE SIZE OF NUM COLS
        println(m)
        val v : Array<Array<BigDecimal>> = Array(m.numCols) {Array(m.numCols-1) {BigDecimal.valueOf(0.0)} }
        for (i in 0..<m.numRows) {
            var pivot = -1
            for (j in 0..<m.numCols-1) {
                if (m[i][j] != BigDecimal.valueOf(0.0)) {
                    if (pivot == -1) pivot = j
                    else {
                        v[j+1][pivot] = -m[i][j]
                        v[j+1][j] = BigDecimal.valueOf(1.0)
                    }
                }
            }
            if(pivot != -1) v[0][pivot] = m[i][m.numCols-1]
        }

        val vWithVars = v.mapIndexed() {index:Int, doubles: Array<BigDecimal> -> if(index == 0) Pair(doubles,"") else Pair(doubles, "x$index") } . filter { !it.first.all { x -> x == BigDecimal.valueOf(0.0) } }
        println("Solutions : " + vWithVars.joinToString(separator = " + ") {it.second + it.first.joinToString(prefix = "[", postfix = "]")})
    }

}

class RankAndNullityOfMatrixSolver(m:Matrix) : GaussianEliminationSolver(m) {
    override fun getSol() {
        println(origMatrix)
        val rank = m.m.count() { !it.all() {x -> x == BigDecimal.valueOf(0.0)} }
        println("Rank : $rank\nNullity : ${m.numCols - rank}")
    }
}

class BasisOfMatrixSolver(m:Matrix) : GaussianEliminationSolver(m) {
    override fun getSol() {
        println(origMatrix)
        val mTranspose = m.transpose()
        val origMTranspose = origMatrix.transpose()
        val basis : MutableList<List<BigDecimal>> = mutableListOf()
        val pivots : Array<Boolean> = Array(m.numCols-1) {false}
        for (i in 0..<m.numRows) {
            for (j in 0..<m.numCols-1) {
                if (m[i][j] != BigDecimal.valueOf(0.0)) {
                    pivots[j] = true
                    break
                }
            }
        }
        pivots.forEachIndexed { index, b -> if (b) basis.add(origMTranspose[index])  }

        println("Basis Vectors: " + basis.joinToString(prefix = "{",postfix = "}", separator = ", ") { it.joinToString(prefix = "[", postfix = "]") })
    }
}

fun main() {
    val m : MutableList<MutableList<Double>> = mutableListOf(
        mutableListOf(1.0,1.0,-3.0,6.0),
        mutableListOf(2.0,1.0,4.0,3.0),
        mutableListOf(5.0,2.0,16.0,4.0),
    )
    val m2 : MutableList<MutableList<Double>> = mutableListOf(
        mutableListOf(1.0,1.0,2.0,2.0),
        mutableListOf(2.0,-1.0,1.0,-2.0),
        mutableListOf(3.0,1.0,4.0,2.0),
    )

    val m3 : MutableList<MutableList<Double>> = mutableListOf(
        mutableListOf(1.0,2.0,3.0),
        mutableListOf(4.0,5.0,6.0),
        mutableListOf(7.0,8.0,9.0),
    )

    val m4 : MutableList<MutableList<Double>> = mutableListOf(
        mutableListOf(1.0,2.0,2.0,4.0,6.0,0.0),
        mutableListOf(2.0,4.0,-1.0,4.0,6.0,0.0),
        mutableListOf(4.0,5.0,1.0,3.0,5.0,0.0),
    )

    val m5 : MutableList<MutableList<Double>> = mutableListOf(
        mutableListOf(1.0,1.0,1.0,0.0,0.0),
        mutableListOf(2.0,0.0,4.0,1.0,-1.0),
        mutableListOf(3.0,2.0,4.0,1.0,0.0),
    )

    val m6 : MutableList<MutableList<Double>> = mutableListOf(
        mutableListOf(1.0,4.0,7.0,0.0),
        mutableListOf(2.0,5.0,8.0,0.0),
        mutableListOf(3.0,6.0,9.0,0.0),
    )

    val m7 : MutableList<MutableList<Double>> = mutableListOf(
        mutableListOf(1.0,2.0,0.0,0.0,3.0,0.0),
        mutableListOf(2.0,4.0,1.0,1.0,7.0,0.0),
        mutableListOf(3.0,6.0,0.0,1.0,9.0,0.0),
        mutableListOf(4.0,8.0,-2.0,0.0,10.0,0.0),
    )

    val mmtq2 : MutableList<MutableList<Double>> = mutableListOf(
        mutableListOf(1.0,2.0,1.0, 3.0),
        mutableListOf(2.0,3.0,4.0, 1.0),
        mutableListOf( 3.0,4.0,5.0,3.0),
    )

    fun listToBigDouble(m : MutableList<MutableList<Double>>) : MutableList<MutableList<BigDecimal>>
       =  m.map { list -> list.map(BigDecimal::valueOf) } as MutableList<MutableList<BigDecimal>>

    val test : List<List<Any>> = mutableListOf<MutableList<Any>>()

    val g = SystemOfLinearEquationsSolver(Matrix(listToBigDouble(m3)))
    val r = test as MutableList<String>
//    val r = RankAndNullityOfMatrixSolver(Matrix(m3))
//    val b = BasisOfMatrixSolver(Matrix(m7))
    g.solve()
//    r.solve()
//    b.solve()
}