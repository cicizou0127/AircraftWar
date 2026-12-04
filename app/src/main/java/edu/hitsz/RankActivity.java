package edu.hitsz;

import android.os.Bundle;
import android.view.View;
import android.widget.ListView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.List;

import edu.hitsz.adapter.RankAdapter;
import edu.hitsz.dao.DaoFactory;
import edu.hitsz.dao.ScoreDao;
import edu.hitsz.dao.ScoreRecord;
import edu.hitsz.util.DifficultyUtil;

/**
 * 排行榜页面：ListView + BaseAdapter 展示成绩，支持逐条删除。
 * 只展示"某一个难度"的排行榜，难度由 Intent 传进来。
 */
public class RankActivity extends AppCompatActivity {

    /** Intent 里带难度的 key */
    public static final String EXTRA_DIFFICULTY = "edu.hitsz.extra.RANK_DIFFICULTY";

    private ScoreDao scoreDao;
    private final List<ScoreRecord> records = new ArrayList<>();
    private RankAdapter adapter;
    private TextView tvEmpty;

    /** 当前页面展示哪个难度 */
    private String difficulty;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_rank);

        // ① 取难度：没传就默认简单模式
        difficulty = getIntent().getStringExtra(EXTRA_DIFFICULTY);
        if (difficulty == null) {
            difficulty = DifficultyUtil.EASY;
        }

        // ② 标题标明是哪个难度的排行榜
        TextView tvTitle = findViewById(R.id.tv_title);
        tvTitle.setText("排行榜 · " + DifficultyUtil.name(difficulty));

        scoreDao = DaoFactory.getScoreDao(this);
        tvEmpty = findViewById(R.id.tv_empty);

        ListView lvRank = findViewById(R.id.lv_rank);
        adapter = new RankAdapter(this, records);
        lvRank.setAdapter(adapter);

        adapter.setOnDeleteClickListener((position, record) -> {
            scoreDao.deleteRecord(record.getScore(), record.getTime(), difficulty);
            loadRecords();
        });

        findViewById(R.id.btn_back).setOnClickListener(v -> finish());

        loadRecords();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadRecords();
    }

    /** 重新读取"当前难度"的数据并刷新列表 */
    private void loadRecords() {
        records.clear();
        records.addAll(scoreDao.getSortedRecords(difficulty));

        adapter.notifyDataSetChanged();
        tvEmpty.setVisibility(records.isEmpty() ? View.VISIBLE : View.GONE);
    }
}