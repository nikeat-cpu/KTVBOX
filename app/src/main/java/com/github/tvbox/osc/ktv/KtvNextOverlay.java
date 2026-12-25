package com.github.tvbox.osc.ktv;

import android.app.Activity;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Handler;
import android.text.TextUtils;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.TextView;

/**
 * 电视端「下一首预告」浮层。
 * 当前歌快结束时（剩余 30 秒）出现在画面正上方、水平居中，
 * 展示「下一首：歌名 · 歌手」，约 20 秒后自动隐藏。
 *
 * 样式要求：**透明无背景**、白色字体；为避免白色字叠在亮画面上看不清，
 * 文字加一圈黑色描边（阴影 + 多层偏移），不使用任何 emoji（电视字体显示为方框）。
 */
public class KtvNextOverlay {

    private static final String TAG = "KTVLOG";

    /** 触发时机：当前歌剩余多少毫秒时开始显示 */
    private static final long TRIGGER_REMAIN_MS = 30_000;

    /** 显示时长：约 20 秒后自动隐藏 */
    private static final long SHOW_MS = 20_000;

    private final Activity activity;
    private TextView tv;
    private boolean shown = false;

    private KtvNextOverlay(Activity activity) {
        this.activity = activity;
    }

    /**
     * 创建并挂载浮层（初始隐藏）。找不到下一首时不显示，由调用方决定何时展示。
     * 返回实例；activity 已结束时返回 null。
     */
    public static KtvNextOverlay attach(Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return null;
        KtvNextOverlay overlay = new KtvNextOverlay(activity);
        if (!overlay.build()) return null;
        return overlay;
    }

    private boolean build() {
        FrameLayout content = activity.findViewById(android.R.id.content);
        if (content == null) return false;

        float density = activity.getResources().getDisplayMetrics().density;
        tv = new TextView(activity);
        tv.setTextColor(Color.WHITE);
        tv.setTextSize(30);
        tv.setTypeface(Typeface.DEFAULT_BOLD);
        tv.setGravity(Gravity.CENTER);
        tv.setSingleLine(false);
        tv.setMaxLines(2);
        // 黑色描边：4 个方向 + 两档半径，保证白字在亮画面上依然清晰
        int r = Math.max(1, (int) (1.6f * density + 0.5f));
        tv.setShadowLayer(r * 2f, 0f, 0f, Color.BLACK);
        tv.setPadding(r * 2, r, r * 2, r);
        // 完全透明，无任何背景
        tv.setBackground(null);

        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.WRAP_CONTENT);
        lp.gravity = Gravity.TOP | Gravity.CENTER_HORIZONTAL;
        lp.topMargin = (int) (28 * density + 0.5f);
        tv.setLayoutParams(lp);
        tv.setVisibility(View.GONE);
        content.addView(tv);
        return true;
    }

    /**
     * 剩余时间变化回调（由 PlayActivity 的进度轮询每 ~1 秒调用一次）。
     *
     * @param remainMs 当前歌剩余毫秒（<=0 表示未知/已结束）
     * @param next     队列里的下一首；null 表示没有下一首，不显示
     */
    public void onTick(long remainMs, Song next) {
        if (tv == null) return;
        if (shown) return; // 已展示过就不重复触发
        if (next == null) return;
        if (remainMs <= 0 || remainMs > TRIGGER_REMAIN_MS) return;

        String title = TextUtils.isEmpty(next.name) ? "" : next.name;
        String artist = TextUtils.isEmpty(next.artist) ? "" : next.artist;
        String text = "下一首：" + title + (TextUtils.isEmpty(artist) ? "" : " · " + artist);
        shown = true;
        tv.setText(text);
        tv.setVisibility(View.VISIBLE);
        Log.e(TAG, "NextOverlay show: " + text + " (remain=" + remainMs + "ms)");

        new Handler().postDelayed(new Runnable() {
            @Override
            public void run() {
                hide();
            }
        }, SHOW_MS);
    }

    /** 手动隐藏（换歌 / 退出播放页时调用） */
    public void hide() {
        if (tv != null && tv.getVisibility() == View.VISIBLE) tv.setVisibility(View.GONE);
    }

    public void detach() {
        if (tv != null) {
            ViewGroup parent = (ViewGroup) tv.getParent();
            if (parent != null) parent.removeView(tv);
            tv = null;
        }
    }
}
