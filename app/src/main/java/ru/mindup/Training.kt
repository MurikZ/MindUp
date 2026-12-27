package ru.mindup

import java.time.LocalDate

data class Attempt(val mode:Int, val value:Int, val date:LocalDate = LocalDate.now())

object Training {
    val titles = listOf("Память","Внимание","Реакция")
    fun grid() = (1..25).shuffled()
    fun sequence(size:Int) = List(size){ (0..8).random() }
    fun best(history:List<Attempt>, mode:Int):Int? {
        val values = history.filter { it.mode == mode }.map { it.value }
        return if(mode==0) values.maxOrNull() else values.minOrNull()
    }
    fun week(history:List<Attempt>, today:LocalDate):List<Int> =
        (6 downTo 0).map { offset -> history.count { it.date == today.minusDays(offset.toLong()) } }
    fun format(mode:Int, value:Int) = when(mode) {
        0 -> "$value из 9"
        1 -> "%.1f с".format(value / 1000.0)
        else -> "$value мс"
    }
}

class Memory {
    var length = 2
        private set
    var pattern = Training.sequence(length)
        private set
    private var cursor = 0
    enum class Step { NEXT, LONGER, LOST, WON }
    fun tap(tile:Int):Step {
        if (pattern[cursor] != tile) return Step.LOST
        if (++cursor < length) return Step.NEXT
        if (length == 9) return Step.WON
        cursor = 0
        pattern = Training.sequence(++length)
        return Step.LONGER
    }
}
