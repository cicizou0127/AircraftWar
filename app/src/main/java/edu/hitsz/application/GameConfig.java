package edu.hitsz.application;

/**
 * 全局配置：沿用 Windows 版 512x768 的设计坐标系。
 * 逻辑宽恒为 512，逻辑高由 BaseGame.surfaceChanged 按真实屏幕等比换算。
 */
public final class GameConfig {

    /** 设计稿宽度，所有逻辑坐标都基于它 */
    public static final int DESIGN_WIDTH = 512;
    /** 设计稿高度，仅作初值 */
    public static final int DESIGN_HEIGHT = 768;

    /** 逻辑宽：恒为 512 */
    public static int WINDOW_WIDTH = DESIGN_WIDTH;
    /** 逻辑高：surfaceChanged 里按真实屏幕比例算出，替代 Windows 版固定的 768 */
    public static int WINDOW_HEIGHT = DESIGN_HEIGHT;

    private GameConfig() {
    }
}