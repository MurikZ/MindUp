package ru.mindup

data class Question(val prompt:String, val options:List<String>, val answer:Int)

object Quiz {
    val colors = listOf("Красный","Синий","Зелёный","Фиолетовый")
    val inks = listOf("#C62828","#145DC4","#087644","#8533AB")

    fun stroop():Question {
        val ink = colors.indices.random()
        return Question(colors[(ink+(1..3).random())%4], colors, ink)
    }

    fun math(level:Level):Question {
        val (limit, factor, operations) = when(level) {
            Level.EASY -> Triple(20,0,"+−")
            Level.MEDIUM -> Triple(100,10,"+−×÷")
            Level.HARD -> Triple(500,20,"+−×÷")
        }
        val op = operations.random()
        val range = 1..(if(op=='×' || op=='÷') factor else limit)
        val x = range.random()
        val y = range.random()
        val (a,b,result) = when(op) {
            '+' -> Triple(x,y,x+y)
            '−' -> Triple(maxOf(x,y),minOf(x,y),kotlin.math.abs(x-y))
            '×' -> Triple(x,y,x*y)
            else -> Triple(x*y,y,x)
        }
        val choices = ((maxOf(0,result-6)..result+6).filter { it!=result }
            .shuffled().take(3)+result).shuffled()
        return Question("$a $op $b",choices.map { it.toString() },choices.indexOf(result))
    }
}
