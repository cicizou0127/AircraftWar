package edu.hitsz.dao;
import java.util.List;

public interface ScoreDao {
    void addRecord(ScoreRecord record);
    void deleteRecord(int score, String time);
    List<ScoreRecord> getAllRecords();
    List<ScoreRecord> getSortedRecords();
}
