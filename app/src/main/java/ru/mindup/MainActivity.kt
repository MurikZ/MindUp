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
    private val shades=listOf("#FFE7D6","#DCF5E7","#EEE0FE","#DCEEFF","#FFE0E7")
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
        val hints=listOf("Запомни порядок","Таблица Шульте","Нажми вовремя","Решай примеры · 60 с","Выбери цвет текста · 30 с")
        Training.titles.forEachIndexed { i,name ->
            val card=LinearLayout(this).apply {
                background=shape(shades[i]); gravity=Gravity.CENTER_VERTICAL
                setPadding(dp(12),0,dp(12),0)
                setOnClickListener { choose(i) }
            }
            card.addView(column().apply {
                addView(label(name,21,true)); addView(label(hints[i]))
            },LinearLayout.LayoutParams(0,-2,1f))
            card.addView(label(listOf("▦","▤","ϟ","±","А")[i],54,true).apply {
                setTextColor(Color.parseColor(listOf("#DB6514","#218760","#9352C8","#2364AC","#B33359")[i]))
            })
            add(card,112)
        }
    }
    private var level=Level.MEDIUM
    private fun choose(mode:Int){
        if(mode==2){
            level=Level.MEDIUM
            play(mode)
            return
        }
        page(mode,Training.titles[mode])
        add(label(when(mode){
            0 -> "Запомни вспышки и повтори их порядок."
            1 -> "Нажимай числа по возрастанию, начиная с 1."
            3 -> "За 60 секунд реши как можно больше примеров."
            else -> "Выбирай цвет букв, игнорируя слово. Тест длится 30 секунд. Пропуск считается ошибкой."
        },18))
        add(label("Выбери сложность",21,true))
        for(l in Level.values()){
            val detail=when(mode){
                0 -> "шаг ${l.interval} мс"
                1 -> "${l.side} × ${l.side}"
                3 -> when(l){
                    Level.EASY -> "+ − до 20"
                    Level.MEDIUM -> "± до 100, × ÷ до 10"
                    Level.HARD -> "± до 500, × ÷ до 20"
                }
                else -> "${l.deadline/1000.0} с на ответ"
            }
            action("${l.title} · $detail",shades[mode]){ level=l; play(mode) }
        }
    }
    private fun play(mode:Int){
        page(mode,Training.titles[mode])
        when(mode){ 0->memory(); 1->attention(); 2->reaction(); 3,4->quiz(mode) }
    }
    private fun result(mode:Int,value:Int,errors:Int=0){
        val previous=Training.best(journal.history(),mode,level)
        val attempt=Attempt(mode,value,level=level,errors=errors)
        journal.save(attempt)
        page(mode,"Результат")
        add(label(Training.titles[mode]+if(mode==2) "" else " · "+level.title,21))
        add(label(Training.format(mode,value),36,true).apply {
            gravity=Gravity.CENTER; background=shape(shades[mode])
        },140)
        if(mode>=3) add(label("Ошибок · $errors    Точность · ${attempt.accuracy}%",18,true))
        val record = previous != null && (if(mode !in 1..2) value>previous else value<previous)
        val note=when {
            record -> "Новый личный рекорд!"
            previous==null -> "Первая попытка сохранена"
            else -> "Прошлый рекорд · "+Training.format(mode,previous)
        }
        add(label(note,17,true))
        action("Ещё раз"){ play(mode) }
        if(mode!=2) action("Сменить сложность",shades[mode]){ choose(mode) }
        action("Моя статистика","#EEEEEE"){ stats() }
    }
    private fun board(n:Int):List<TextView>{
        val cells=mutableListOf<TextView>()
        val side=minOf(resources.displayMetrics.widthPixels-dp(40),dp(410))/n
        repeat(n){
            val row=LinearLayout(this)
            repeat(n){
                val tile=label("",if(n>=5) 17 else 24,true).apply {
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
                val t=500L+index*level.interval
                handler.postDelayed({cells[id].background=shape(orange)},t)
                handler.postDelayed({cells[id].background=shape("#EFE9E5")},t+level.interval*64/100)
            }
            handler.postDelayed({ready=true; message.text="Повтори последовательность"},400L+game.length*level.interval)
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
        val side=level.side
        val info=label("Нажимай числа от 1 до ${side*side}",18,true)
        add(info)
        val cells=board(side)
        var next=1
        val start=SystemClock.elapsedRealtime()
        Training.grid(side).forEachIndexed { i,num ->
            cells[i].apply {
                text=num.toString()
                setOnClickListener {
                    if(num==next){
                        background=shape("#A1DEBA"); isEnabled=false
                        if(++next>side*side) result(1,(SystemClock.elapsedRealtime()-start).toInt())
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
    private fun quiz(mode:Int){
        val stroop=mode==4
        val clock=label("",18,true)
        val score=label("",16,true)
        val prompt=label("",32,true).apply {
            gravity=Gravity.CENTER
            background=shape("#FFFFFF")
        }
        add(clock)
        add(label(if(stroop) "Выбери цвет букв" else "Выбери ответ"))
        add(prompt,92)
        val buttons=List(4){
            label("",18,true).apply { gravity=Gravity.CENTER; background=shape(shades[mode]) }
        }
        for(pair in buttons.chunked(2)){
            val row=LinearLayout(this)
            for(button in pair) row.addView(button,LinearLayout.LayoutParams(0,-1,1f).apply {
                setMargins(dp(3),0,dp(3),0)
            })
            add(row,68)
        }
        add(score)
        var correct=0
        var errors=0
        val end=SystemClock.elapsedRealtime()+if(stroop) 30000L else 60000L
        var due=end
        var current:Question?=null
        fun advance(now:Long,choice:Int?=null){
            if(screen!=mode || body.indexOfChild(clock)<0) return
            val expired=stroop && due<=now && due<=end && current!=null
            if(expired) errors++
            if(now>=end){
                result(mode,correct,errors)
                return
            }
            if(current==null || choice!=null || expired){
                if(!expired && choice!=null){
                    if(choice==current?.answer) correct++ else errors++
                }
                var q:Question
                do { q=if(stroop) Quiz.stroop() else Quiz.math(level) }
                while(q.prompt==current?.prompt)
                current=q
                if(stroop) due=now+level.deadline
                prompt.text=q.prompt
                if(stroop) prompt.setTextColor(Color.parseColor(Quiz.inks[q.answer]))
                buttons.forEachIndexed { i,b -> b.text=q.options[i] }
                val accuracy=Attempt(mode,correct,errors=errors).accuracy
                score.text="Верно $correct   Ошибок $errors   Точность $accuracy%"
            }
            clock.text="Осталось ${(end-now+999)/1000} с"+if(stroop)
                "   ·   Ответ %.1f с".format((due-now)/1000.0) else ""
        }
        buttons.forEachIndexed { i,b ->
            b.setOnClickListener { advance(SystemClock.elapsedRealtime(),i) }
        }
        val tick=object:Runnable {
            override fun run(){
                advance(SystemClock.elapsedRealtime())
                if(body.indexOfChild(clock)>=0) handler.postDelayed(this,50)
            }
        }
        tick.run()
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
        var selected=Level.MEDIUM
        val levels=LinearLayout(this)
        val forecast=label("",16,true).apply { gravity=Gravity.CENTER; background=shape("#FFF0DD") }
        val records=Training.titles.mapIndexed { i,_ -> label("",17,true).apply { background=shape(shades[i]) } }
        fun refresh(){
            val scores=rows.filter{it.mode==0 && it.level==selected}.take(60).map{it.value}.reversed()
            val predicted=Forecast.predict(scores)
            forecast.text=if(predicted==null) "Для прогноза памяти осталось попыток: ${Forecast.minimum-scores.size}"
                else "Прогноз памяти · $predicted из 9"
            records.forEachIndexed { i,view ->
                val best=Training.best(rows,i,if(i==2) Level.MEDIUM else selected)
                val record=best?.let { Training.format(i,it) } ?: "—"
                view.text=Training.titles[i]+" · "+record
            }
            for(i in 0 until levels.childCount)
                levels.getChildAt(i).background=shape(if(i==selected.ordinal) orange else "#FFFFFF")
        }
        add(label("Личные рекорды",23,true))
        for(l in Level.values()){
            levels.addView(label(l.title,15,true).apply {
                gravity=Gravity.CENTER
                setOnClickListener { selected=l; refresh() }
            },LinearLayout.LayoutParams(0,-1,1f))
        }
        add(levels,52)
        add(forecast)
        records.forEach { add(it) }
        refresh()
        var streak=0
        val dates=rows.map{it.date}.toSet()
        while(today.minusDays(streak.toLong()) in dates) streak++
        add(label("Дней подряд по сегодня · $streak",17,true))
        add(label("Последние попытки",22,true))
        if(rows.isEmpty()) add(label("Здесь появятся результаты тренировок."))
        for(a in rows.take(15)){
            val date=a.date.format(DateTimeFormatter.ofPattern("dd.MM"))
            val difficulty=if(a.mode==2) "" else " · "+a.level.title
            val details=if(a.mode>=3) " · Ошибок ${a.errors} · ${a.accuracy}%" else ""
            add(label("$date   ${Training.titles[a.mode]}$difficulty\n${Training.format(a.mode,a.value)}$details"))
        }
    }
    override fun onBackPressed(){ if(screen == -1) finish() else home() }
    override fun onPause(){ if(screen>=0) home(); super.onPause() }
    override fun onDestroy(){ handler.removeCallbacksAndMessages(null); journal.close(); super.onDestroy() }
}
