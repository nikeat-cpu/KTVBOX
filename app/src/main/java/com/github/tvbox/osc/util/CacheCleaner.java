package com.github.tvbox.osc.util;

import android.util.Log;

import com.github.tvbox.osc.base.App;
import com.orhanobut.hawk.Hawk;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

/**
 * 应用缓存统一清理器。
 *
 * 覆盖的缓存来源：
 * - 内部缓存目录 cacheDir（dohcache、字幕 zimu、thunder 等）
 * - 外部缓存目录 externalCacheDir（ijkcaches 视频缓存、p2p 缓存、qjscache 脚本缓存等）
 * - WebView 嗅探页缓存 app_webview 下的 Cache / Code Cache（只删缓存子目录，保留 Cookies/LocalStorage）
 * - XWalkView 缓存 app_xwalk 下的 Cache / Code Cache（同上）
 *
 * 策略：
 * - 手动清理：KTV 主界面「缓存」按钮，点按清理并回显释放空间
 * - 自动清理：App 启动时后台检查，缓存超过 AUTO_CLEAN_LIMIT(1GB) 且开关打开时自动清一次
 *   （开关持久化在 HawkConfig.AUTO_CLEAN_CACHE，默认开；主界面长按「缓存」按钮切换）
 */
public class CacheCleaner {

    private static final String TAG = "KTVLOG";

    /** 自动清理阈值：1GB */
    public static final long AUTO_CLEAN_LIMIT = 1024L * 1024 * 1024;

    /** XWalk 运行组件安装包（清掉会导致下次用 XWalk 时重新下载，保留） */
    private static final String KEEP_FILE = "XWalkRuntimeLib.apk";

    private CacheCleaner() {
    }

    /** 自动清理开关（默认开） */
    public static boolean isAutoCleanEnabled() {
        return Hawk.get(HawkConfig.AUTO_CLEAN_CACHE, true);
    }

    public static void setAutoCleanEnabled(boolean enabled) {
        Hawk.put(HawkConfig.AUTO_CLEAN_CACHE, enabled);
    }

    // ------------------------------------------------------------------ 统计

    /** 当前缓存总字节数（内部缓存 + 外部缓存 + WebView/XWalk 缓存子目录） */
    public static long getCacheSizeBytes() {
        long total = 0;
        for (File dir : mainCacheDirs()) {
            total += dirSize(dir, true);
        }
        for (File dir : webCacheDirs()) {
            total += dirSize(dir, false);
        }
        return total;
    }

    // ------------------------------------------------------------------ 清理

    /**
     * 清理全部缓存。返回释放的字节数（清理前-清理后）。
     * 删除失败（文件被播放器占用等）会跳过，不影响其他文件。
     */
    public static long cleanAll() {
        long before = getCacheSizeBytes();
        for (File dir : mainCacheDirs()) {
            cleanChildren(dir);
        }
        for (File dir : webCacheDirs()) {
            cleanChildren(dir);
        }
        long freed = before - getCacheSizeBytes();
        Log.d(TAG, "CacheCleaner: cleaned, freed=" + (freed / 1024 / 1024) + "MB");
        return Math.max(freed, 0);
    }

    /**
     * 启动时自动清理：开关打开且缓存超过 1GB 时清一次。
     * 调用方须放在后台线程（遍历/删除文件耗时）。
     */
    public static void autoCleanIfNeeded() {
        try {
            if (!isAutoCleanEnabled()) return;
            long size = getCacheSizeBytes();
            if (size <= AUTO_CLEAN_LIMIT) {
                Log.d(TAG, "CacheCleaner: auto clean skipped, size=" + (size / 1024 / 1024) + "MB <= limit "
                        + (AUTO_CLEAN_LIMIT / 1024 / 1024) + "MB");
                return;
            }
            long freed = cleanAll();
            Log.d(TAG, "CacheCleaner: auto cleaned, size=" + (size / 1024 / 1024)
                    + "MB freed=" + (freed / 1024 / 1024) + "MB");
        } catch (Throwable th) {
            Log.d(TAG, "CacheCleaner: autoClean error " + th);
        }
    }

    // ------------------------------------------------------------------ 目录收集

    /** 内部 + 外部缓存目录（P2P/ijk/字幕/脚本等缓存都在这两棵树里） */
    private static List<File> mainCacheDirs() {
        List<File> dirs = new ArrayList<>();
        try {
            File internal = App.getInstance().getCacheDir();
            if (internal != null) dirs.add(internal);
            File external = App.getInstance().getExternalCacheDir();
            if (external != null) dirs.add(external);
        } catch (Throwable ignored) {
        }
        return dirs;
    }

    /**
     * WebView / XWalk 的缓存子目录（只收集名字为 Cache / Code Cache 的目录，
     * 不碰 Cookies、Local Storage 等会丢登录态的文件）。
     */
    private static List<File> webCacheDirs() {
        List<File> out = new ArrayList<>();
        try {
            File filesDir = App.getInstance().getFilesDir();
            File dataDir = filesDir != null ? filesDir.getParentFile() : null;
            if (dataDir == null || !dataDir.isDirectory()) return out;
            String[] names = {"app_webview", "app_xwalk"};
            for (String name : names) {
                collectWebCacheDirs(new File(dataDir, name), out);
            }
        } catch (Throwable ignored) {
        }
        return out;
    }

    private static void collectWebCacheDirs(File dir, List<File> out) {
        if (dir == null || !dir.isDirectory()) return;
        String name = dir.getName();
        if ("Cache".equalsIgnoreCase(name) || "Code Cache".equalsIgnoreCase(name)) {
            out.add(dir);
            return;
        }
        File[] children = dir.listFiles();
        if (children != null) {
            for (File child : children) {
                if (child.isDirectory()) collectWebCacheDirs(child, out);
            }
        }
    }

    // ------------------------------------------------------------------ 文件操作

    /** 递归统计目录大小；skipKeep=true 时忽略 XWalkRuntimeLib.apk */
    private static long dirSize(File dir, boolean skipKeep) {
        if (dir == null || !dir.exists()) return 0;
        if (dir.isFile()) return dir.length();
        long total = 0;
        File[] children = dir.listFiles();
        if (children != null) {
            for (File child : children) {
                if (skipKeep && child.isFile() && KEEP_FILE.equals(child.getName())) continue;
                if (child.isDirectory()) {
                    total += dirSize(child, false);
                } else {
                    total += child.length();
                }
            }
        }
        return total;
    }

    /** 删除目录下所有内容（保留目录本身）；被占用的文件删除失败自动跳过 */
    private static void cleanChildren(File dir) {
        if (dir == null || !dir.isDirectory()) return;
        File[] children = dir.listFiles();
        if (children == null) return;
        for (File child : children) {
            if (child.isFile() && KEEP_FILE.equals(child.getName())) continue;
            deleteRecursively(child);
        }
    }

    private static void deleteRecursively(File file) {
        try {
            if (!file.exists()) return;
            if (file.isDirectory()) {
                File[] children = file.listFiles();
                if (children != null) {
                    for (File child : children) {
                        deleteRecursively(child);
                    }
                }
            }
            file.delete(); // 占用中的文件返回 false，直接跳过
        } catch (Throwable ignored) {
        }
    }

    /** 字节数转可读文本（KB/MB/GB） */
    public static String formatSize(long bytes) {
        if (bytes >= AUTO_CLEAN_LIMIT) {
            return String.format(java.util.Locale.US, "%.1fG", bytes / 1024f / 1024f / 1024f);
        }
        if (bytes >= 1024L * 1024) {
            return String.format(java.util.Locale.US, "%.0fM", bytes / 1024f / 1024f);
        }
        return String.format(java.util.Locale.US, "%.0fK", bytes / 1024f);
    }
}
