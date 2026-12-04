package edu.hitsz.util;

/**
 * 难度标识与中文名之间的转换。
 * 数据库里存的是 easy / normal / hard，界面上显示中文。
 */
public final class DifficultyUtil {

    public static final String EASY = "easy";
    public static final String NORMAL = "normal";
    public static final String HARD = "hard";

    /** 弹窗里的顺序，和下面的中文名一一对应 */
    public static final String[] ALL = {EASY, NORMAL, HARD};
    public static final String[] ALL_NAMES = {"简单模式", "普通模式", "困难模式"};

    private DifficultyUtil() {
    }

    public static String name(String difficulty) {
        if (NORMAL.equals(difficulty)) {
            return "普通模式";
        }
        if (HARD.equals(difficulty)) {
            return "困难模式";
        }
        return "简单模式";
    }
}