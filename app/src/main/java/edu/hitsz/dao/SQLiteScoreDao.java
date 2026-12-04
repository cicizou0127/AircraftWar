package edu.hitsz.dao;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import java.util.ArrayList;
import java.util.List;

public class SQLiteScoreDao implements ScoreDao {

    private final ScoreDbHelper helper;

    public SQLiteScoreDao(Context context) {
        this.helper = ScoreDbHelper.getInstance(context);
    }

    @Override
    public void addRecord(ScoreRecord record) {
        SQLiteDatabase db = helper.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put("name", record.getUsername());
        values.put("score", record.getScore());
        values.put("time", record.getTime());
        values.put("difficulty", record.getDifficulty());

        db.insert(ScoreDbHelper.TABLE_NAME, null, values);
    }

    @Override
    public void deleteRecord(int score, String time, String difficulty) {
        SQLiteDatabase db = helper.getWritableDatabase();
        // 三个条件一起，只会删掉指定难度里的那一条
        db.delete(ScoreDbHelper.TABLE_NAME,
                "score=? AND time=? AND difficulty=?",
                new String[]{String.valueOf(score), time, difficulty});
    }

    @Override
    public List<ScoreRecord> getAllRecords() {
        return query(null, null, null);
    }

    @Override
    public List<ScoreRecord> getSortedRecords(String difficulty) {
        return query("difficulty=?", new String[]{difficulty}, "score DESC, time ASC");
    }

    private List<ScoreRecord> query(String selection, String[] selectionArgs, String orderBy) {
        List<ScoreRecord> list = new ArrayList<>();
        SQLiteDatabase db = helper.getReadableDatabase();

        Cursor cursor = db.query(ScoreDbHelper.TABLE_NAME,
                new String[]{"name", "score", "time", "difficulty"},
                selection, selectionArgs, null, null, orderBy);

        try {
            while (cursor.moveToNext()) {
                list.add(new ScoreRecord(
                        cursor.getString(0),
                        cursor.getInt(1),
                        cursor.getString(2),
                        cursor.getString(3)));
            }
        } finally {
            cursor.close();
        }
        return list;
    }
}