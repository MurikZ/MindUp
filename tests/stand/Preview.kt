package ru.mindup
import java.awt.Font
import java.awt.RenderingHints
import java.awt.image.BufferedImage
import java.io.File
import javax.imageio.ImageIO
import java.time.LocalDate

class Bundle
object Looper {fun getMainLooper()=1}
object SystemClock{var clock=0L; fun elapsedRealtime()=clock}
class Handler(i:Int){
 companion object{val jobs=mutableListOf<Pair<Long,()->Unit>>()}
 fun removeCallbacksAndMessages(x:Any?){jobs.clear()}
 fun postDelayed(fn:()->Unit,time:Long){jobs.add(time to fn)}
}
class Journal(c:Any) {
 companion object{val data=mutableListOf<Attempt>()}
 fun save(a:Attempt){data.add(0,a)}
 fun history()=data.toList()
 fun close(){}
}
class Metrics{val density=2f;val widthPixels=800;val displayMetrics get()=this}
class Window {var statusBarColor=0;var navigationBarColor=0;val decorView=View(this)}
class Manager {fun getApplicationIcon(x:String)=this;fun setBounds(a:Int,b:Int,c:Int,d:Int){}}
open class Activity {
 val window=Window();val resources=Metrics();val packageManager=Manager();val packageName="ru.mindup"
 lateinit var root:View
 fun setContentView(v:View){root=v}
 open fun onCreate(state:Bundle?){};open fun onPause(){};open fun onDestroy(){};open fun onBackPressed(){};fun finish(){}
}
object Gravity {const val CENTER=1;const val CENTER_VERTICAL=2;const val BOTTOM=3;const val CENTER_HORIZONTAL=4}
object Color{val WHITE=0xffffff;fun parseColor(s:String)=s.substring(1).toInt(16)}
object Typeface{val DEFAULT_BOLD=1}
class GradientDrawable {var rgb=0;var cornerRadius=0f;fun setColor(c:Int){rgb=c}}
class Insets{val systemWindowInsetLeft=0;val systemWindowInsetRight=0;val systemWindowInsetTop=0;val systemWindowInsetBottom=0}
val image=BufferedImage(800,1770,BufferedImage.TYPE_INT_RGB)
val g=image.createGraphics()
open class View(c:Any){
 companion object{const val SYSTEM_UI_FLAG_LIGHT_STATUS_BAR=1;const val SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR=2}
 var systemUiVisibility=0;var background:GradientDrawable?=null
 var isEnabled=true; var gravity=0; var contentDescription="";var tap:(()->Unit)?=null
 var left=0;var top=0;var right=0;var bottom=0
 var params=LinearLayout.LayoutParams(-1,-2)
 fun setBackgroundColor(c:Int){background=GradientDrawable().apply{setColor(c)}}
 fun setOnApplyWindowInsetsListener(f:(View,Insets)->Insets){}
 fun setOnClickListener(f:()->Unit){tap=f}
 fun setPadding(l:Int,t:Int,r:Int,b:Int){left=l;top=t;right=r;bottom=b}
 open fun minW()=0
 open fun minH()=0
 open fun draw(x:Int,y:Int,w:Int,h:Int){
    background?.let{ g.color=java.awt.Color(it.rgb);val r=it.cornerRadius.toInt()*2;g.fillRoundRect(x,y,w,h,r,r) }
 }
 open fun all():List<View> = listOf(this)
}
class TextView(c:Any):View(c){
 var text="";var textSize=16f;var typeface=0; var compoundDrawablePadding=0;var col=0
 fun setTextColor(v:Int){col=v};fun setCompoundDrawables(a:Any,b:Any?,c:Any?,d:Any?){}
 fun font()=Font("Segoe UI",typeface,(2*textSize).toInt())
 override fun minW()=g.getFontMetrics(font()).stringWidth(text)+left+right
 override fun minH()=maxOf(if(compoundDrawablePadding>0)76 else 0,g.getFontMetrics(font()).height)+top+bottom
 override fun draw(x:Int,y:Int,w:Int,h:Int){
   super.draw(x,y,w,h)
   g.font=font()
   if(compoundDrawablePadding>0){
     for(i in 0..2){
      g.color=java.awt.Color(listOf(0xd75416,0xff8a32,0xffb048)[i])
      val v=y+h/2+12-i*12
      g.fillPolygon(intArrayOf(x+18,x+50,x+82,x+50),intArrayOf(v,v-16,v,v+16),4)
     }
     g.color=java.awt.Color.WHITE;g.fillOval(x+44,y+h/2-18,12,12)
   }
   if(!g.font.canDisplayUpTo(text).equals(-1))g.font=Font("Segoe UI Symbol",0,(textSize*2).toInt())
   val f=g.fontMetrics
   g.color=java.awt.Color(col)
   g.drawString(text,x+if(gravity==1)(w-f.stringWidth(text))/2 else left+if(compoundDrawablePadding>0)92 else 0,y+(h-f.height)/2+f.ascent)
 }
}
open class LinearLayout(c:Any):View(c){
 companion object{const val VERTICAL=1}
 class LayoutParams(val w:Int,val h:Int,val weight:Float=0f){
  var bottomMargin=0;var l=0;var r=0
  fun setMargins(a:Int,b:Int,c:Int,d:Int){l=a;r=c}
 }
 var orientation=0
 val kids=mutableListOf<View>()
 fun addView(v:View,p:LayoutParams=LayoutParams(if(orientation==1)-1 else -2,-2)){v.params=p;kids.add(v)}
 fun addView(v:View,w:Int,h:Int)=addView(v,LayoutParams(w,h))
 override fun all()=listOf(this)+kids.flatMap{it.all()}
 fun ht(v:View)=if(v.params.h<0)v.minH() else v.params.h
 override fun minH()=top+bottom+if(orientation==1)kids.sumOf{ht(it)+it.params.bottomMargin} else kids.maxOfOrNull{ht(it)}?:0
 override fun draw(x:Int,y:Int,w:Int,h:Int){
  super.draw(x,y,w,h)
  val W=w-left-right;val H=h-top-bottom
  val old=g.clip;g.clipRect(x,y,w,h)
  val vert=orientation==1
  fun size(v:View)=if(vert)ht(v)+v.params.bottomMargin else (if(v.params.w<0)v.minW() else v.params.w)+v.params.l+v.params.r
  val spare=(if(vert)H else W)-kids.filter{it.params.weight==0f}.sumOf{size(it)}
  val n=kids.count{it.params.weight>0}.coerceAtLeast(1)
  var pos=0
  for(v in kids){
    val p=v.params;val amount=if(p.weight>0)spare/n else size(v)
    val width=if(vert){if(p.w<0) W else p.w}else amount-p.l-p.r
    val height=if(vert)amount-p.bottomMargin else if(p.h == -1) H else ht(v)
    val dy=if(vert)pos else if(gravity==3)H-height else (H-height)/2
    val dx=if(vert)(W-width)/2 else pos+p.l
    v.draw(x+left+dx,y+top+dy,width,height)
    pos+=amount
  }
  g.clip=old
 }
}
class ScrollView(c:Any):LinearLayout(c){init{orientation=1}}
fun main(){
 g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON)
 val a=MainActivity()
 fun snap(name:String){a.root.draw(0,0,800,1770);ImageIO.write(image,"png",File("work/screens/$name.png"))}
 fun click(s:String){a.root.all().first{it is TextView && it.text==s}.tap!!.invoke()}
 fun game(i:Int){a.onCreate(null);a.root.all().filter{it.tap!=null}[i].tap!!.invoke()}
 a.onCreate(null);snap("home")
 game(0);Handler.jobs.first().second();snap("memory")
 game(1);snap("grid")
 for(n in 1..25){SystemClock.clock+=1200;click(n.toString())}
 snap("result")
 game(2);snap("wait");click("Жди…");snap("early")
 game(2);Handler.jobs.first().second();snap("signal");SystemClock.clock+=256;click("Нажми!")
 for(i in 0..7)Journal.data.add(Attempt(0,3+i%4,LocalDate.now().minusDays((i%6+1).toLong())))
 click("Моя статистика");snap("stats")
 println("8 previews OK")
}
