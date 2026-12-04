package edu.hitsz.dao;

import android.content.Context;

/**
 * DAO 工厂。
 * Activity 只依赖 ScoreDao 接口，想换存储方式（文件 / SQLite）只改这里一行。
 */
public final class DaoFactory {

    private DaoFactory() {
    }

    public static ScoreDao getScoreDao(Context context) {
        return new SQLiteScoreDao(context);   // 返回类型是接口 ScoreDao，调用方（RankActivity、GameActivity）只认接口，不认具体实现。
    }
}