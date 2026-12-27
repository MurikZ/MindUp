package ru.mindup

import android.content.Context
import android.database.sqlite.*
import java.time.LocalDate

class Journal(context:Context):SQLiteOpenHelper(context,"training.db",null,1) {
    override fun onCreate(db:SQLiteDatabase) {
        db.execSQL("CREATE TABLE attempt(id INTEGER PRIMARY KEY,mode INTEGER NOT NULL,value INTEGER NOT NULL,day TEXT NOT NULL)")
    }
    override fun onUpgrade(db:SQLiteDatabase, oldVersion:Int, newVersion:Int) = Unit
    fun save(a:Attempt) {
        writableDatabase.execSQL("INSERT INTO attempt(mode,value,day) VALUES(?,?,?)",
            arrayOf(a.mode,a.value,a.date.toString()))
    }
    fun history():List<Attempt> {
        val rows = mutableListOf<Attempt>()
        readableDatabase.rawQuery("SELECT mode,value,day FROM attempt ORDER BY id DESC",null).use {
            while(it.moveToNext()) rows.add(Attempt(it.getInt(0),it.getInt(1),LocalDate.parse(it.getString(2))))
        }
        return rows
    }
}
