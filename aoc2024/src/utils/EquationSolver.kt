package utils

import java.math.BigInteger

class Rational private constructor(val numerator: BigInteger, val denominator: BigInteger) {
    constructor(value: Int) : this(BigInteger.valueOf(value.toLong()), BigInteger.ONE)

    private fun make(n: BigInteger, d: BigInteger): Rational {
        require(d != BigInteger.ZERO)
        val sign = if (d.signum() < 0) BigInteger.valueOf(-1) else BigInteger.ONE
        val gcd = n.gcd(d)
        return Rational(n.divide(gcd).multiply(sign), d.divide(gcd).multiply(sign))
    }

    operator fun plus(other: Rational) = make(
        numerator * other.denominator + other.numerator * denominator,
        denominator * other.denominator)
    operator fun minus(other: Rational) = make(numerator * other.denominator - other.numerator * denominator, denominator * other.denominator)
    operator fun times(other: Rational) = make(numerator * other.numerator, denominator * other.denominator)
    operator fun div(other: Rational) = make(numerator * other.denominator, denominator * other.numerator)
    fun isZero() = numerator == BigInteger.ZERO
    fun toIntExact(): Int {
        check(denominator == BigInteger.ONE) { "Not an integer: $numerator/$denominator" }
        return numerator.intValueExact()
    }
}

class Equation2D {
    val coefficients = mutableMapOf<Int, Rational>()
    var x = Rational(0)
    var y = Rational(0)

    fun add(index: Int, value: Rational) {
        val sum = (coefficients[index] ?: Rational(0)) + value
        if (sum.isZero()) coefficients.remove(index) else coefficients[index] = sum
    }

    fun setResult(value: Coordinates) {
        x = Rational(value.x)
        y = Rational(value.y)
    }

    fun divide(value: Rational) {
        coefficients.replaceAll { _, coefficient -> coefficient / value }
        x /= value
        y /= value
    }

    fun subtract(other: Equation2D, factor: Rational) {
        for ((index, value) in other.coefficients) add(index, Rational(0) - value * factor)
        x -= other.x * factor
        y -= other.y * factor
    }

    fun isZero() = coefficients.isEmpty() && x.isZero() && y.isZero()
    fun isInconsistent() = coefficients.isNotEmpty() || (x.isZero() && y.isZero())
}

class EquationSolver {
    // Pivot is the index of the variable with the smallest coefficient in the equation
    private val pivots = mutableMapOf<Int, Equation2D>()

    fun add(equation: Equation2D) {
        while (equation.coefficients.isNotEmpty()) {
            val pivot = equation.coefficients.keys.minOrNull()!!
            val existing = pivots[pivot]
            if (existing == null) {
                equation.divide(equation.coefficients.getValue(pivot))
                pivots[pivot] = equation
                break
            }
            equation.subtract(existing, equation.coefficients.getValue(pivot))
        }
        check(equation.isInconsistent()) {
            "Inconsistent clues"
        }
    }

    // Place the desired variable last: earlier pivots are not back-substituted.
    fun result(index: Int): Equation2D? = pivots[index]?.takeIf { it.coefficients.size == 1 }
}