package ru.mindup

import android.app.Activity
import android.os.*
import android.graphics.*
import android.graphics.drawable.GradientDrawable
import android.view.*
import android.widget.*
import java.time.LocalDate
import java.time.format.DateTimeFormatter

class MainActivity : Activity() {
    private val journal by lazy { Journal(this) }
    private val handler=Handler(Looper.getMainLooper())
    private lateinit var body:LinearLayout
    private val ink="#211921"
    private val orange="#FF9D50"
    private val shades=listOf("#FFE7D6","#DCF5E7","#EEE0FE")
    private var screen=-1
    private fun dp(n:Int)=(n*resources.displayMetrics.density).toInt()
    private fun shape(color:String)=GradientDrawable().apply {
        setColor(Color.parseColor(color)); cornerRadius=dp(18).toFloat()
    }
    private fun column()=LinearLayout(this).apply { orientation=LinearLayout.VERTICAL }
    private fun label(str:String,size:Int=16,bold:Boolean=false)=TextView(this).apply {
        text=str; textSize=size.toFloat(); setTextColor(Color.parseColor(ink))
        if(bold) typeface=Typeface.DEFAULT_BOLD
        gravity=Gravity.CENTER_VERTICAL
        setPadding(dp(6),dp(10),dp(6),dp(10))
    }
    private fun add(view:View,h:Int=-2) {
        body.addView(view,LinearLayout.LayoutParams(-1,if(h>0) dp(h) else h).apply { bottomMargin=dp(10) })
    }
    private fun action(title:String,color:String=orange,fn:()->Unit) {
        add(label(title,18,true).apply {
            gravity=Gravity.CENTER; background=shape(color); setOnClickListener { fn() }
        },58)
    }
    override fun onCreate(state:Bundle?) {
        super.onCreate(state)
        window.statusBarColor=Color.parseColor("#FFFAF7")
        window.navigationBarColor=Color.WHITE
        window.decorView.systemUiVisibility=View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR or View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR
        home()
    }
    private fun page(id:Int,title:String) {
        handler.removeCallbacksAndMessages(null)
        screen=id
        val root=column()
        root.setBackgroundColor(Color.parseColor("#FFFAF7"))
        root.setOnApplyWindowInsetsListener { v,i ->
            v.setPadding(i.systemWindowInsetLeft,i.systemWindowInsetTop,i.systemWindowInsetRight,i.systemWindowInsetBottom); i
        }
        body=column().apply { setPadding(dp(18),dp(18),dp(18),dp(18)) }
        root.addView(ScrollView(this).apply { addView(body) },LinearLayout.LayoutParams(-1,0,1f))
        if(id<0){
            val nav=LinearLayout(this)
            nav.setBackgroundColor(Color.WHITE)
            listOf("Главная","Статистика").forEachIndexed { index,name ->
                nav.addView(label(name,16,true).apply {
                    gravity=Gravity.CENTER
                    if(id == -1-index) setTextColor(Color.parseColor("#BB4A04"))
                    setOnClickListener { if(index==0) home() else stats() }
                },LinearLayout.LayoutParams(0,dp(64),1f))
            }
            root.addView(nav)
            val brand=label("MindUp",23,true)
            val logo=packageManager.getApplicationIcon(packageName)
            logo.setBounds(0,0,dp(38),dp(38))
            brand.setCompoundDrawables(logo,null,null,null)
            brand.compoundDrawablePadding=dp(8)
            add(brand)
        } else add(label("‹   К тренировкам",17,true).apply { setOnClickListener { home() } })
        add(label(title,32,true))
        setContentView(root)
    }
    private fun home(){
        page(-1,"Тренировки")
        val history=journal.history()
        val done=history.count { it.date==LocalDate.now() }
        val goal=if(done>=3) "Цель достигнута · $done за сегодня" else "Цель на сегодня · $done из 3"
        add(label(goal,16,true).apply { gravity=Gravity.CENTER; background=shape("#FFECD8") },46)
        val hints=listOf("Запомни порядок","Таблица Шульте","Нажми вовремя")
        Training.titles.forEachIndexed { i,name ->
            val card=LinearLayout(this).apply {
                background=shape(shades[i]); gravity=Gravity.CENTER_VERTICAL
                setPadding(dp(12),0,dp(12),0)
                setOnClickListener { play(i) }
            }
            card.addView(column().apply {
                addView(label(name,24,true)); addView(label(hints[i]))
            },LinearLayout.LayoutParams(0,-2,1f))
            card.addView(label(listOf("▦","▤","ϟ")[i],54,true).apply {
                setTextColor(Color.parseColor(listOf("#DB6514","#218760","#9352C8")[i]))
            })
            add(card,112)
        }
    }
    private fun play(mode:Int){
        page(mode,Training.titles[mode])
        when(mode){ 0->memory(); 1->attention(); 2->reaction() }
    }
    private fun result(mode:Int,value:Int){
        val previous=Training.best(journal.history(),mode)
        journal.save(Attempt(mode,value))
        page(mode,"Результат")
        add(label(Training.titles[mode],21))
        add(label(Training.format(mode,value),36,true).apply {
            gravity=Gravity.CENTER; background=shape(shades[mode])
        },140)
        val record = previous != null && (if(mode==0) value>previous else value<previous)
        val note=when {
            record -> "Новый личный рекорд!"
            previous==null -> "Первая попытка сохранена"
            else -> "Прошлый рекорд · "+Training.format(mode,previous)
        }
        add(label(note,17,true))
        action("Ещё раз"){ play(mode) }
        action("Моя статистика","#EEEEEE"){ stats() }
    }
    private fun board(n:Int):List<TextView>{
        val cells=mutableListOf<TextView>()
        val side=minOf(resources.displayMetrics.widthPixels-dp(40),dp(410))/n
        repeat(n){
            val row=LinearLayout(this)
            repeat(n){
                val tile=label("",if(n==5) 18 else 24,true).apply {
                    gravity=Gravity.CENTER; background=shape("#EFE9E5")
                    setPadding(0,0,0,0)
                }
                cells.add(tile)
                row.addView(tile,LinearLayout.LayoutParams(0,side,1f).apply { setMargins(dp(3),0,dp(3),0) })
            }
            add(row)
        }
        return cells
    }
    private fun memory(){
        val game=Memory()
        val message=label("",19,true)
        add(message)
        val cells=board(3)
        var ready=false
        fun show(){
            ready=false
            message.text="Запомни порядок · ${game.length} из 9"
            game.pattern.forEachIndexed { index,id ->
                val t=500L+index*750L
                handler.postDelayed({cells[id].background=shape(orange)},t)
                handler.postDelayed({cells[id].background=shape("#EFE9E5")},t+480)
            }
            handler.postDelayed({ready=true; message.text="Повтори последовательность"},400L+game.length*750L)
        }
        cells.forEachIndexed { i,tile ->
            tile.contentDescription="Плитка ${i+1}"
            tile.setOnClickListener {
                if(ready){
                    tile.background=shape(shades[1])
                    handler.postDelayed({tile.background=shape("#EFE9E5")},160)
                    when(game.tap(i)){
                        Memory.Step.LOST->result(0,if(game.length==2) 0 else game.length-1)
                        Memory.Step.WON->result(0,9)
                        Memory.Step.LONGER->show()
                        Memory.Step.NEXT->Unit
                    }
                }
            }
        }
        show()
    }
    private fun attention(){
        val info=label("Нажимай числа от 1 до 25",18,true)
        add(info)
        val cells=board(5)
        var next=1
        val start=SystemClock.elapsedRealtime()
        Training.grid().forEachIndexed { i,num ->
            cells[i].apply {
                text=num.toString()
                setOnClickListener {
                    if(num==next){
                        background=shape("#A1DEBA"); isEnabled=false
                        if(++next==26) result(1,(SystemClock.elapsedRealtime()-start).toInt())
                        else info.text="Найди число $next"
                    } else info.text="Попробуй ещё раз · найди $next"
                }
            }
        }
    }
    private fun reaction(){
        add(label("Коснись поля, когда оно станет зелёным.",18))
        var signal=0L
        val field=label("Жди…",26,true).apply { gravity=Gravity.CENTER; background=shape(shades[0]) }
        add(field,280)
        field.setOnClickListener {
            if(signal==0L){
                page(2,"Слишком рано")
                add(label("Попытка не засчитана"))
                action("Попробовать снова"){ play(2) }
            } else result(2,(SystemClock.elapsedRealtime()-signal).toInt())
        }
        handler.postDelayed({
            field.background=shape("#7CD8A1"); field.text="Нажми!"
            signal=SystemClock.elapsedRealtime()
        },(1700L..4300L).random())
    }
    private fun stats(){
        page(-2,"Статистика")
        val rows=journal.history()
        val today=LocalDate.now()
        val counts=Training.week(rows,today)
        add(label("За 7 дней · ${counts.sum()} попыток",19,true))
        val chart=LinearLayout(this).apply { background=shape(shades[0]); gravity=Gravity.BOTTOM }
        counts.forEachIndexed { i,count ->
            val col=column().apply { gravity=Gravity.CENTER_HORIZONTAL }
            col.addView(label("$count",13))
            col.addView(View(this).apply { background=shape(orange) },dp(19),dp(3+60*count/(counts.maxOrNull()?:1).coerceAtLeast(1)))
            col.addView(label(today.minusDays(6L-i).dayOfMonth.toString(),13))
            chart.addView(col,LinearLayout.LayoutParams(0,-2,1f))
        }
        add(chart,150)
        val scores=rows.filter{it.mode==0}.take(60).map{it.value}.reversed()
        val predicted=Forecast.predict(scores)
        val note=if(predicted==null) "Для прогноза памяти осталось попыток: ${Forecast.minimum-scores.size}"
            else "Прогноз памяти · $predicted из 9"
        add(label(note,16,true).apply { gravity=Gravity.CENTER; background=shape("#FFF0DD") })
        add(label("Личные рекорды",23,true))
        Training.titles.forEachIndexed { i,title ->
            val record=Training.best(rows,i)?.let { Training.format(i,it) } ?: "—"
            add(label("  $title   ·   $record",18,true).apply { background=shape(shades[i]) },56)
        }
        var streak=0
        val dates=rows.map{it.date}.toSet()
        while(today.minusDays(streak.toLong()) in dates) streak++
        add(label("Дней подряд по сегодня · $streak",17,true))
        add(label("Последние попытки",22,true))
        if(rows.isEmpty()) add(label("Здесь появятся результаты тренировок."))
        for(a in rows.take(15)){
            val date=a.date.format(DateTimeFormatter.ofPattern("dd.MM"))
            add(label("$date    ${Training.titles[a.mode]}    ${Training.format(a.mode,a.value)}"))
        }
    }
    override fun onBackPressed(){ if(screen == -1) finish() else home() }
    override fun onPause(){ if(screen>=0) home(); super.onPause() }
    override fun onDestroy(){ handler.removeCallbacksAndMessages(null); journal.close(); super.onDestroy() }
}
