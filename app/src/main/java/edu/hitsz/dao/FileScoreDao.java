package edu.hitsz.dao;

import android.content.Context;
import android.util.Log;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/**
 * 文件存储版 DAO：把排行榜写到应用沙箱 files/rank.txt。
 * 一行一条记录，字段用 | 分隔：昵称|分数|时间|难度
 */
public class FileScoreDao implements ScoreDao {

    private static final String TAG = "FileScoreDao";
    private static final String FILE_NAME = "rank.txt";
    private static final String SEPARATOR = "|";

    private final File file;

    public FileScoreDao(Context context) {
        // 路径不要硬编码，用 getFilesDir() 拿沙箱目录
        this.file = new File(context.getFilesDir(), FILE_NAME);
    }

    @Override
    public void addRecord(ScoreRecord record) {
        List<ScoreRecord> all = getAllRecords();
        all.add(record);
        saveAll(all);
    }

    @Override
    public void deleteRecord(int score, String time, String difficulty) {
        List<ScoreRecord> all = getAllRecords();
        for (int i = 0; i < all.size(); i++) {
            ScoreRecord r = all.get(i);
            if (r.getScore() == score && r.getTime().equals(time)
                    && difficulty.equals(r.getDifficulty())) {
                all.remove(i);
                break;
            }
        }
        saveAll(all);
    }

    @Override
    public List<ScoreRecord> getAllRecords() {
        return readFile();
    }

    @Override
    public List<ScoreRecord> getSortedRecords(String difficulty) {
        // 文件里没有 SQL 的 WHERE，只能先全读出来，再自己按难度筛
        List<ScoreRecord> result = new ArrayList<>();
        for (ScoreRecord r : readFile()) {
            if (difficulty.equals(r.getDifficulty())) {
                result.add(r);
            }
        }
        // 分数高的在前；分数相同时，先创造的记录在前
        Collections.sort(result, new Comparator<ScoreRecord>() {
            @Override
            public int compare(ScoreRecord a, ScoreRecord b) {
                if (a.getScore() != b.getScore()) {
                    return b.getScore() - a.getScore();
                }
                return a.getTime().compareTo(b.getTime());
            }
        });
        return result;
    }

    /** 读整个文件；文件不存在、空行、格式不对的行都直接跳过 */
    private List<ScoreRecord> readFile() {
        List<ScoreRecord> list = new ArrayList<>();
        if (!file.exists()) {
            return list;
        }

        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8))) {

            String line;
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) {
                    continue;
                }
                String[] parts = line.split("\\|", -1);
                if (parts.length < 4) {
                    continue;
                }
                list.add(new ScoreRecord(parts[0],
                        Integer.parseInt(parts[1]),
                        parts[2],
                        parts[3]));
            }
        } catch (IOException | NumberFormatException e) {
            Log.e(TAG, "读取排行榜文件失败", e);
        }
        return list;
    }

    /** 整体写回：文件存储的典型做法——改一条也要把整个文件重写一遍 */
    private void saveAll(List<ScoreRecord> list) {
        try (BufferedWriter writer = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(file), StandardCharsets.UTF_8))) {

            for (ScoreRecord r : list) {
                writer.write(safe(r.getUsername()) + SEPARATOR
                        + r.getScore() + SEPARATOR
                        + safe(r.getTime()) + SEPARATOR
                        + safe(r.getDifficulty()));
                writer.newLine();
            }
        } catch (IOException e) {
            Log.e(TAG, "写入排行榜文件失败", e);
        }
    }

    /** 昵称里若混进 | 或换行，会把文件格式搞乱，先替换掉 */
    private String safe(String s) {
        if (s == null) {
            return "";
        }
        return s.replace("|", "/").replace("\n", " ").replace("\r", " ");
    }
}
