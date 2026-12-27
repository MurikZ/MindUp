package ru.mindup

import android.content.Context
import android.database.sqlite.*
import java.time.LocalDate

class Journal(context:Context):SQLiteOpenHelper(context,"training.db",null,2) {
    override fun onCreate(db:SQLiteDatabase) {
        db.execSQL("CREATE TABLE attempt(id INTEGER PRIMARY KEY,mode INTEGER NOT NULL,value INTEGER NOT NULL,day TEXT NOT NULL,level TEXT NOT NULL,errors INTEGER NOT NULL)")
    }
    override fun onUpgrade(db:SQLiteDatabase, oldVersion:Int, newVersion:Int) {
        if(oldVersion<2) {
            db.execSQL("ALTER TABLE attempt ADD COLUMN level TEXT NOT NULL DEFAULT 'MEDIUM'")
            db.execSQL("ALTER TABLE attempt ADD COLUMN errors INTEGER NOT NULL DEFAULT 0")
        }
    }
    fun save(a:Attempt) {
        writableDatabase.execSQL("INSERT INTO attempt(mode,value,day,level,errors) VALUES(?,?,?,?,?)",
            arrayOf(a.mode,a.value,a.date.toString(),a.level.name,a.errors))
    }
    fun history():List<Attempt> {
        val rows = mutableListOf<Attempt>()
        readableDatabase.rawQuery("SELECT mode,value,day,level,errors FROM attempt ORDER BY id DESC",null).use {
            while(it.moveToNext()) rows.add(Attempt(it.getInt(0),it.getInt(1),LocalDate.parse(it.getString(2)),
                Level.valueOf(it.getString(3)),it.getInt(4)))
        }
        return rows
    }
}
