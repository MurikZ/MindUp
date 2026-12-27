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
    println("OK: records, date boundaries, 100 boards and 100 memory sessions")
}
