package edu.hitsz.dao;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

/**
 * 排行榜数据库：rank.db，表名 rank，字段 _id / name / score / time / difficulty
 * 用单例，避免同一个数据库被打开多个 Helper 实例。
 */
public class ScoreDbHelper extends SQLiteOpenHelper {

    private static final String DB_NAME = "rank.db";
    private static final int DB_VERSION = 1;

    public static final String TABLE_NAME = "rank";

    private static ScoreDbHelper instance;

    private ScoreDbHelper(Context context) {
        super(context.getApplicationContext(), DB_NAME, null, DB_VERSION);
    }

    //单例：整个 App 只保留一个 Helper。多次 new 会打开多个数据库连接，容易出锁冲突
    public static synchronized ScoreDbHelper getInstance(Context context) {
        if (instance == null) {
            instance = new ScoreDbHelper(context);
        }
        return instance;
    }

    /** 数据库第一次创建时调用（建表） */
    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE " + TABLE_NAME + " ("
                + "_id INTEGER PRIMARY KEY AUTOINCREMENT,"
                + "name TEXT NOT NULL,"
                + "score INTEGER NOT NULL,"
                + "time TEXT NOT NULL,"
                + "difficulty TEXT)");
    }

    /** 版本号升高时调用（这里简单重建表） */
    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_NAME);
        onCreate(db);
    }
}