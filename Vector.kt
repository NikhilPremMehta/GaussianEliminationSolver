data class Vector(
    val v: List<Double>,
) {
    val length = v.size

    init {
        if (v.isEmpty()) throw IllegalArgumentException()
    }

    operator fun get(index: Int): Double =
        if (index >= length) {
            throw IndexOutOfBoundsException()
        } else {
            v[index]
        }

    operator fun plus(other: Vector): Vector =
        if (other.length != length) {
            throw UnsupportedOperationException()
        } else {
            Vector(v.zip(other.v, Double::plus))
        }

    operator fun times(other: Double): Vector = Vector(v.map { it * other })

    infix fun dot(other: Vector): Double =
        if (other.length != length) {
            throw UnsupportedOperationException()
        } else {
            v.zip(other.v, Double::times).sum()
        }

    override fun toString(): String = v.joinToString(prefix = "(", postfix = ")")
}

operator fun Double.times(other: Vector) = other.times(this)
