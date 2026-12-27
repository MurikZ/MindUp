package ru.mindup

/** Chronological scores, oldest first. Equal distances favour recent pairs. */
object Forecast {
    const val minimum = 8
    fun predict(history: List<Int>): Int? {
        if (history.size < minimum) return null
        val x = history.takeLast(60)
        val a = x[x.lastIndex - 1]
        val b = x.last()
        val neighbours = (x.lastIndex downTo 2).sortedBy { i ->
            val da = x[i-2] - a
            val db = x[i-1] - b
            da*da + db*db
        }.take(3)
        return neighbours.map { x[it] }.sorted()[1]
    }
}
