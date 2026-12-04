package edu.hitsz.adapter;

import android.content.Context;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.Button;
import android.widget.TextView;

import java.util.List;

import edu.hitsz.R;
import edu.hitsz.dao.ScoreRecord;

/**
 * 排行榜列表适配器。
 * 只负责“把数据画到行上”，不碰数据库；
 * 删除按钮通过回调交给 Activity 处理（数据集与视图分离）。
 */
public class RankAdapter extends BaseAdapter {

    /** 行内删除按钮的回调 */
    public interface OnDeleteClickListener {
        void onDelete(int position, ScoreRecord record);
    }

    private final LayoutInflater inflater;
    private final List<ScoreRecord> records;
    private OnDeleteClickListener deleteListener;

    public RankAdapter(Context context, List<ScoreRecord> records) {
        this.inflater = LayoutInflater.from(context);
        this.records = records;
    }

    public void setOnDeleteClickListener(OnDeleteClickListener listener) {
        this.deleteListener = listener;
    }

    @Override
    public int getCount() {
        return records.size(); //ListView靠他决定滚动范围，要创建多少行
    }

    @Override
    public ScoreRecord getItem(int position) {
        return records.get(position); //返回这一行的数据对象，在删除回调里直接传给activity用
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        ViewHolder holder;

        // 1. 视图复用：只在首次创建时加载布局、找控件
        if (convertView == null) {   //第一次用
            convertView = inflater.inflate(R.layout.item_rank, parent, false);

            holder = new ViewHolder();
            holder.tvRank = convertView.findViewById(R.id.tv_rank);
            holder.tvName = convertView.findViewById(R.id.tv_name);
            holder.tvScore = convertView.findViewById(R.id.tv_score);
            holder.btnDelete = convertView.findViewById(R.id.btn_delete);

            convertView.setTag(holder);    //把holder挂到view上
        } else {
            holder = (ViewHolder) convertView.getTag();  //复用
        }

        // 2. 数据绑定
        ScoreRecord record = records.get(position);
        holder.tvRank.setText(String.valueOf(position + 1));  //排名不是从数据库读的，而是用 position + 1 算出来的：这样删除任意一条后，后面的名次会自动往前补，不用维护“排名”字段。
        holder.tvName.setText(record.getUsername());
        holder.tvScore.setText(String.valueOf(record.getScore()));

        // 3. 第一名高亮
        if (position == 0) {
            convertView.setBackgroundColor(0x33FFC107);
            holder.tvRank.setTextColor(0xFFF57C00);
        } else {
            convertView.setBackgroundColor(Color.TRANSPARENT);
            holder.tvRank.setTextColor(0xFF9E9E9E);
        }

        // 4. 绑定事件：把点击交给 Activity
        holder.btnDelete.setOnClickListener(v -> {
            if (deleteListener != null) {
                deleteListener.onDelete(position, record);
            }
        });

        return convertView;
    }

    /** 缓存行内控件，避免每次 getView 都 findViewById */
    private static class ViewHolder {
        TextView tvRank;
        TextView tvName;
        TextView tvScore;
        Button btnDelete;
    }
}