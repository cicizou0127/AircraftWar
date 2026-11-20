package edu.hitsz.application;

import android.content.Context;
import android.content.res.Resources;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;

import java.util.HashMap;
import java.util.Map;

import edu.hitsz.R;
import edu.hitsz.aircraft.AceEnemy;
import edu.hitsz.aircraft.AdvancedEnemy;
import edu.hitsz.aircraft.BossEnemy;
import edu.hitsz.aircraft.EliteEnemy;
import edu.hitsz.aircraft.HeroAircraft;
import edu.hitsz.aircraft.MobEnemy;
import edu.hitsz.bullet.EnemyBullet;
import edu.hitsz.bullet.HeroBullet;
import edu.hitsz.prop.BloodProp;
import edu.hitsz.prop.BombProp;
import edu.hitsz.prop.FirePlusProp;
import edu.hitsz.prop.FireProp;
import edu.hitsz.prop.FreezeProp;

/**
 * 图片加载与访问（Android 版）
 * 与原 Windows 版的差异只有“怎么把图片读进内存”，对外接口保持不变。
 */
public class ImageManager {

    /** 类名 → 图片，和 Windows 版一致，用于按对象类型取图 */
    private static final Map<String, Bitmap> CLASSNAME_IMAGE_MAP = new HashMap<>();

    public static Bitmap BACKGROUND_EASY;
    public static Bitmap BACKGROUND_NORMAL;
    public static Bitmap BACKGROUND_HARD;

    public static Bitmap HERO_IMAGE;

    public static Bitmap HERO_BULLET_IMAGE;
    public static Bitmap ENEMY_BULLET_IMAGE;

    public static Bitmap MOB_ENEMY_IMAGE;
    public static Bitmap ELITE_ENEMY_IMAGE;
    public static Bitmap ADVANCED_ENEMY_IMAGE;
    public static Bitmap ACE_ENEMY_IMAGE;
    public static Bitmap BOSS_ENEMY_IMAGE;

    public static Bitmap BLOOD_PROP_IMAGE;
    public static Bitmap FIRE_PROP_IMAGE;
    public static Bitmap FIRE_PLUS_PROP_IMAGE;
    public static Bitmap BOMB_PROP_IMAGE;
    public static Bitmap FREEZE_PROP_IMAGE;

    /** 防止重复解码，整个进程只解一次 */
    private static boolean inited = false;

    /**
     * 按图片原始像素解码，禁止系统按屏幕密度放大。
     * res/drawable 是 mdpi(160dpi) 基准目录，若不关掉 inScaled，
     * 在 480dpi 的手机上 Bitmap 会被放大 3 倍，导致背景只显示一小块、
     * 飞机过大，并且碰撞判定框随 Bitmap 尺寸一起变大。
     */
    private static Bitmap load(Resources res, int id) {
        BitmapFactory.Options opts = new BitmapFactory.Options();
        opts.inScaled = false;
        return BitmapFactory.decodeResource(res, id, opts);
    }

    public static synchronized void init(Context context) {
        if (inited) {
            return;
        }
        Resources res = context.getApplicationContext().getResources();

        BACKGROUND_EASY   = load(res, R.drawable.bg);
        BACKGROUND_NORMAL = load(res, R.drawable.bg2);
        BACKGROUND_HARD   = load(res, R.drawable.bg3);

        HERO_IMAGE           = load(res, R.drawable.hero);
        MOB_ENEMY_IMAGE      = load(res, R.drawable.mob);
        ELITE_ENEMY_IMAGE    = load(res, R.drawable.elite);
        ADVANCED_ENEMY_IMAGE = load(res, R.drawable.elite_plus);
        ACE_ENEMY_IMAGE      = load(res, R.drawable.elite_pro);
        BOSS_ENEMY_IMAGE     = load(res, R.drawable.boss);

        BLOOD_PROP_IMAGE     = load(res, R.drawable.prop_blood);
        FIRE_PROP_IMAGE      = load(res, R.drawable.prop_bullet);
        FIRE_PLUS_PROP_IMAGE = load(res, R.drawable.prop_bullet_plus);
        BOMB_PROP_IMAGE      = load(res, R.drawable.prop_bomb);
        FREEZE_PROP_IMAGE    = load(res, R.drawable.prop_freeze);

        HERO_BULLET_IMAGE  = load(res, R.drawable.bullet_hero);
        ENEMY_BULLET_IMAGE = load(res, R.drawable.bullet_enemy);

        CLASSNAME_IMAGE_MAP.put(HeroAircraft.class.getName(), HERO_IMAGE);
        CLASSNAME_IMAGE_MAP.put(MobEnemy.class.getName(), MOB_ENEMY_IMAGE);
        CLASSNAME_IMAGE_MAP.put(EliteEnemy.class.getName(), ELITE_ENEMY_IMAGE);
        CLASSNAME_IMAGE_MAP.put(AdvancedEnemy.class.getName(), ADVANCED_ENEMY_IMAGE);
        CLASSNAME_IMAGE_MAP.put(AceEnemy.class.getName(), ACE_ENEMY_IMAGE);
        CLASSNAME_IMAGE_MAP.put(BossEnemy.class.getName(), BOSS_ENEMY_IMAGE);

        CLASSNAME_IMAGE_MAP.put(BloodProp.class.getName(), BLOOD_PROP_IMAGE);
        CLASSNAME_IMAGE_MAP.put(FireProp.class.getName(), FIRE_PROP_IMAGE);
        CLASSNAME_IMAGE_MAP.put(FirePlusProp.class.getName(), FIRE_PLUS_PROP_IMAGE);
        CLASSNAME_IMAGE_MAP.put(BombProp.class.getName(), BOMB_PROP_IMAGE);
        CLASSNAME_IMAGE_MAP.put(FreezeProp.class.getName(), FREEZE_PROP_IMAGE);

        CLASSNAME_IMAGE_MAP.put(HeroBullet.class.getName(), HERO_BULLET_IMAGE);
        CLASSNAME_IMAGE_MAP.put(EnemyBullet.class.getName(), ENEMY_BULLET_IMAGE);

        inited = true;
    }

    public static Bitmap get(String className) {
        return CLASSNAME_IMAGE_MAP.get(className);
    }

    public static Bitmap get(Object obj) {
        if (obj == null) {
            return null;
        }
        return get(obj.getClass().getName());
    }
}
