import ru.mindup.*
import java.time.LocalDate
fun main(){
    val now=LocalDate.of(2026,12,27)
    val rows=listOf(Attempt(0,4,now),Attempt(0,6,now),Attempt(2,270,now.minusDays(6)),Attempt(2,240,now.minusDays(7)))
    check(Training.week(rows,now)==listOf(1,0,0,0,0,0,2))
    check(Training.best(rows,0)==6)
    check(Training.best(rows,2)==240)
    check(Training.best(rows,1)==null)
    check(Training.best(listOf(Attempt(1,31000),Attempt(1,29000)),1)==29000)
    repeat(100){
        check(Training.grid().sorted()==(1..25).toList())
        val m=Memory()
        check(m.tap((m.pattern.first()+1)%9)==Memory.Step.LOST)
        val game=Memory()
        for(n in 2..9){
            check(game.pattern.size==n && game.pattern.all { it in 0..8 })
            game.pattern.forEachIndexed { i,t ->
                check(game.tap(t)==when {i<n-1 -> Memory.Step.NEXT; n==9 -> Memory.Step.WON; else -> Memory.Step.LONGER})
            }
        }
    }
    check(Attempt(3,0).accuracy==0)
    check(Attempt(4,2,errors=1).accuracy==67)
    check(Training.best(listOf(Attempt(3,2),Attempt(3,8),Attempt(3,10,level=Level.HARD)),3)==8)
    for(level in Level.values()){
        check(Training.grid(level.side).sorted()==(1..level.side*level.side).toList())
        val ops=mutableSetOf<String>()
        repeat(1000){
            val q=Quiz.math(level)
            val (left,op,right)=q.prompt.split(" ")
            val a=left.toInt()
            val b=right.toInt()
            ops.add(op)
            val answer=when(op){
                "+" -> a+b
                "−" -> a-b
                "×" -> a*b
                "÷" -> { check(a%b==0); a/b }
                else -> error(op)
            }
            check(q.options.size==4 && q.options.distinct().size==4)
            check(q.options[q.answer].toInt()==answer)
            val color=Quiz.stroop()
            check(color.options.size==4 && color.options[color.answer]!=color.prompt)
        }
        check(ops==if(level==Level.EASY) setOf("+","−") else setOf("+","−","×","÷"))
    }
    println("OK: 3000 math and Stroop questions, accuracy, levels")
    println("OK: records, date boundaries, 100 boards and 100 memory sessions")
}
