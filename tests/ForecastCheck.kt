import ru.mindup.Forecast
import kotlin.math.abs
import kotlin.random.Random

fun main() {
    check(Forecast.predict(List(7){4}) == null)
    check(Forecast.predict(List(8){6}) == 6)
    check(Forecast.predict(List(12){if(it%2==0) 3 else 7}) == 3)
    val random=Random(42)
    println("series,step,target,forecast,last")
    for(series in 0 until 3){
        val history=mutableListOf<Int>()
        repeat(80){i ->
            val target=when(series){
                0 -> 5
                1 -> listOf(3,5,7,5)[i%4]
                else -> random.nextInt(2,9)
            }
            Forecast.predict(history)?.let { prediction ->
                check(prediction in 0..9)
                println("$series,$i,$target,$prediction,${history.last()}")
            }
            history.add(target)
        }
    }
}
