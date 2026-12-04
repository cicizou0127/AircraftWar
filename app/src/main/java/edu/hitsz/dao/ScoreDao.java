package edu.hitsz.dao;

import java.util.List;

public interface ScoreDao {

    void addRecord(ScoreRecord record);

    /** 删除一条：分数 + 时间 + 难度 三者共同定位 */
    void deleteRecord(int score, String time, String difficulty);

    List<ScoreRecord> getAllRecords();

    /** 按难度取该模式下的排行榜，已按分数倒序 */
    List<ScoreRecord> getSortedRecords(String difficulty);
}