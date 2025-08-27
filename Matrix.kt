import java.math.BigDecimal

class Matrix(val m : MutableList<MutableList<BigDecimal>>) {
    val numRows = m.size
    val numCols: Int

    init {
        if (m.isEmpty()) throw IllegalArgumentException()
        if (m.any { it.size != m[0].size }) throw IllegalArgumentException()
        numCols = m[0].size
    }

    override fun toString(): String {
        val buffers = transpose().m.map { vector -> (0 until numRows).maxOf { vector[it].toString().length } }
        return m.joinToString("\n") { vector ->
            (0 until numCols).joinToString(prefix = "[ ", postfix = " ]", separator = " ") {
                vector[it].toString().padStart(buffers[it])
            }
        }
    }

    operator fun get(index: Int): MutableList<BigDecimal> {
        checkRowOutOfBounds(index)
        return m[index]
    }

    fun getRow(index: Int) = get(index)

    fun getColumn(index: Int): List<BigDecimal> {
        checkColOutOfBounds(index)
        return m.map { it[index] }
    }

    fun transpose(): Matrix = Matrix((0 until numCols).map { i -> getColumn(i) } as MutableList<MutableList<BigDecimal>>)

    private fun checkRowOutOfBounds(index: Int) {
        if (index >= numRows) throw IndexOutOfBoundsException()
    }

    private fun checkColOutOfBounds(index: Int) {
        if (index >= numCols) throw IndexOutOfBoundsException()
    }

    private fun checkSameSize(other: Matrix) {
        if (other.numCols != numCols || other.numRows != numRows) throw UnsupportedOperationException()
    }

    private fun checkMultipliable(other: Matrix) {
        if (numCols != other.numRows) throw UnsupportedOperationException()
    }


    fun copy() : Matrix{
        val new_m = mutableListOf<MutableList<BigDecimal>>()
        for (row in m) {
            new_m.add(row.map { it }.toMutableList())
        }
        return Matrix(new_m)
    }

    operator fun get(
        row: Int,
        col: Int,
    ): BigDecimal {
        checkRowOutOfBounds(row)
        checkColOutOfBounds(col)
        return m[row][col]
    }

//    operator fun plus(other: Matrix): Matrix {
//        checkSameSize(other)
//        return Matrix(m.zip(other.m, ::addLists).toMutableList())
//    }

//    operator fun times(other: Matrix): Matrix {
//        checkMultipliable(other)
//        return Matrix(m.map { vector -> Vector(other.transpose().m.map { vector dot it }) })
//    }
//
    operator fun times(other: BigDecimal): Matrix = Matrix(m.map { it -> it.map { n -> other * n }.toMutableList() } .toMutableList())

    fun multRow(index:Int, mult : BigDecimal) {
        m[index] = m[index].map { it * mult } . toMutableList()
    }

    fun addRows(index1:Int,index2 : Int) {
        for (i in 0..<numCols) {
            m[index1][i] += m[index2][i]
        }
    }

    fun swapRows(a : Int, b: Int) {
        checkRowOutOfBounds(a)
        checkRowOutOfBounds(b)
        val temp = m[a]
        m[a] = m[b]
        m[b] = temp
    }
}

fun addLists(list1: MutableList<Double>, list2: MutableList<Double>): MutableList<Double> {
    // Ensure both lists are the same size
    val size = minOf(list1.size, list2.size)
    return MutableList(size) { index -> list1[index] + list2[index] }
}

