package edu.hitsz.dao;

public class ScoreRecord {
    private String username;
    private int score;
    private String time;
    private String difficulty;

    public ScoreRecord(String username, int score, String time, String difficulty) {
        this.username = username;
        this.score = score;
        this.time = time;
        this.difficulty = difficulty;
    }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public int getScore() { return score; }
    public void setScore(int score) { this.score = score; }
    public String getTime() { return time; }
    public void setTime(String time) { this.time = time; }
    public String getDifficulty() { return difficulty; }
    public void setDifficulty(String difficulty) { this.difficulty = difficulty; }
}
