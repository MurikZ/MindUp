package ru.mindup

import java.time.LocalDate

data class Attempt(val mode:Int, val value:Int, val date:LocalDate = LocalDate.now(),
    val level:Level = Level.MEDIUM, val errors:Int = 0) {
    val accuracy:Int get() = if(value+errors==0) 0 else
        kotlin.math.round(100.0*value/(value+errors)).toInt()
}

enum class Level(val title:String, val interval:Long, val side:Int, val deadline:Long) {
    EASY("Лёгкий",1100,3,4000),
    MEDIUM("Средний",750,5,2500),
    HARD("Сложный",480,6,1500)
}

object Training {
    val titles = listOf("Память","Внимание","Реакция","Устный счёт","Тест Струпа")
    fun grid(side:Int=5) = (1..side*side).shuffled()
    fun sequence(size:Int) = List(size){ (0..8).random() }
    fun best(history:List<Attempt>, mode:Int, level:Level=Level.MEDIUM):Int? {
        val values = history.filter { it.mode == mode && it.level == level }.map { it.value }
        return if(mode !in 1..2) values.maxOrNull() else values.minOrNull()
    }
    fun week(history:List<Attempt>, today:LocalDate):List<Int> =
        (6 downTo 0).map { offset -> history.count { it.date == today.minusDays(offset.toLong()) } }
    fun format(mode:Int, value:Int) = when(mode) {
        0 -> "$value из 9"
        1 -> "%.1f с".format(value / 1000.0)
        2 -> "$value мс"
        else -> "Верно · $value"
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
