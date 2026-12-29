# 更新说明 / Changelog

> 每次改代码后：在本文件**顶部**加一条 `vX.YZ` 条目 → `git commit -m "vX.YZ: 摘要"` → push → 另一台机器 `git pull` 后重新编译。
> 日期格式：YYYY-MM-DD。两台开发机：TaoPC (192.168.1.5) / X9311 (192.168.1.204)。

---

## v2.21 · 2026-12-26（TaoPC）

- 播放收尾体验：已点队列播空后（最后一首自然播完，或手机端把队列切空）不再停留在最后一首歌的详情页，自动回到点歌台主界面（扫码点歌页）——`PlayActivity` 新增 `ktvBackToLauncher()`，播完与切歌两条路径统一处理
- 构建修复：`pyramid/build.gradle` 把 `pyquery` 钉到 `==2.0.1`（PyPI 新发布的 2.1.0 声明依赖 `cssselect>=1.5.0`，而 cssselect 最高 1.2.0，导致 pip 解析失败、全量编译挂死）
- 构建增强：`app/build.gradle` release 增加 signingConfig（`ktv.keystore`），本机编译的 release APK 自动签名，与已发布版本同证书（SHA-256 bc66f012…）
- 本轮产物：`TVBox_release-armeabi-generic-java.apk`（电视）已在华为平板 SCM-AL09 真机验证安装与运行

---

## v2.20 · 2026-10-06（X9311，缓存清理版）

- 新增 `util/CacheCleaner.java`：App 启动与 KTV 主界面接入缓存清理
- 本轮产物：`KTVBOX_v2.20_20261006_builds.zip`（双架构 APK，已同步 GitHub Release）

## v2.18 ~ v2.19 slim / slim2 · 2026-10-02（X9311，功能瘦身）

- 移除未用模块：迅雷（thunder）、弹幕（DanmakuFlameMaster + danmu/Parser）、WebDAV/网盘（sardine 依赖 + DriveActivity + 4 个 DriveViewModel）、直播/推送/收藏/历史/快搜等 Activity 与配套 adapter/dialog/widget
- 依赖本地化：`lib-decoder-ffmpeg-release.aar`、`xwalk_shared_library-23.53.589.4.aar` 收进 `app/libs/`，不再依赖远端仓库
- Room 数据库 schema 快照入库（`app/schemas/`）
- KTV 层迭代：KtvActivity/ktv.html/SongQueue/KtvNextOverlay/VodController/PlayActivity 等 27 文件调整

## v2.16 ~ v2.17（X9311，细粒度条目已不可考）

- 说明：X9311 侧未保留逐版本提交历史，以上条目按 v2.15→v2.20 最终代码差异归类整理，v2.16~v2.17 的具体拆分无法还原

---

## v2.15 · 2026-10-31（GitHub 发布基线，TaoPC）

- 发布到 GitHub `nikeat-cpu/KTVBOX`（公开，单提交 4d6cc8a）
- 双语 README（README.md 英文 + README.zh-CN.md 中文）+ docs/screenshots 真机截图
- 仓库剔除上游 xwalk 4 个 zip（104MB，非编译依赖），pack 从 126MB 瘦身到 23.5MB
- 移除上游 `.github/` CI（避免 workflow scope 推送被拒）

## v2.14 · 2026-10-02（TaoPC）

- 电视端「下一首预告」：当前歌剩 30 秒时，顶部**无背景**显示「下一首：歌名 · 歌手」约 20 秒（不挡歌词、避开二维码；不用 emoji，电视字体显示方框）
- 已点列表移除「播放」按钮（无用）
- 搜索栏新增「清空」按钮，一键清空搜索结果
- 新增 `ktv/KtvNextOverlay.java`

## v2.13 · 2026-10-02（TaoPC）

- 手机页标题改为「KTVBox点歌台」
- 搜索结果新增「优先」按钮：新歌插到正在唱之后（走新接口 `/ktv/addNext`；歌已在队列则自动移过去）
- 点歌成功反馈：按钮变「已点」+ 黄底 + 禁用，无弹窗
- 已点列表新增「顶」按钮（`/ktv/top`，正在唱的歌不显示）

## v2.12 · 2026-10-01（TaoPC）

- 搜索结果**无上限**（删除 MAX_RESULT 截断；实测周杰伦 256 首/13 页）
- 应用全面改名 **KTVBOX**（strings.xml 中英文）
- 主界面 teal 霓虹主题（shape_ktv_focus/bar/input，取色自应用图标）

## v2.11 · 2026-10-01（TaoPC）

- 电视端歌手搜索修复：与手机端统一走 `searchSync()`（原先走单通道搜不到歌手）
- 双端搜索结果 20 首/页翻页（电视翻页栏 + 手机上下双翻页条）
- 搜索超时 12s→30s（大歌手结果包防超时）

## v2.10 · 2026-09-30（TaoPC）

- 已播列表「清空已播」按钮（电视 + 手机 + `/ktv/clearPlayed` 接口，带确认框）
- 主界面二维码每 30 秒在左下/右下随机换位
- 快捷搜索改为明星：周杰伦 / 邓紫棋 / 林俊杰 / 告五人

## v2.9 · 2026-09-20（TaoPC）

- 手机端新增「切歌」（`/ktv/skip`）
- 单声道保护：音轨数 <2 时不执行原唱/伴唱切换，防崩溃
- 播放页二维码每首歌 60 秒后自动隐藏
- 顺手修复：歌手名从 `vod_id` 第三段解析（队列旧条目 artist 为空属历史数据）

---

## 双机同步指南 / Sync Guide

GitHub 仓库是同步中枢：`https://github.com/nikeat-cpu/KTVBOX`

```bash
# ── 任何一台机器改完代码后 ──
# 1. 在本文件顶部加 vX.YZ 条目
# 2. 提交并推送
git add CHANGELOG.md <改动的文件>
git commit -m "vX.YZ: 一句话摘要"
git -c http.version=HTTP/1.1 push origin main   # ★ TaoPC 必须 HTTP/1.1，否则被重置
#    X9311 上普通 git push 即可

# ── 另一台机器拉取 ──
git -c http.version=HTTP/1.1 pull origin main   # 建议统一带上，无害
# 然后重新编译（产物不进 git，APK 各自本地产出）

# ── 在 X9311 补 v2.16~v2.19 条目 ──
git log --oneline -20     # 把输出发给任意一台的 WorkBuddy，自动整理进上面的占位区
```

注意事项：

- `local.properties`、`*.apk`、`xwalk/`、`Box-main/`、`*.log`、`.workbuddy/` 均已 gitignore，不会互相干扰
- 签名用各自机器的 `debug.keystore`——**换机器装机前先比对 md5**，不一致会导致覆盖安装失败（需先卸载）。统一签名的 keystore 在 NAS `Box_migration\user\.android\`
- 两边同时改了同一个文件会有冲突：先 `git pull` 再改，冲突时以 CHANGELOG 里的日期新者为准人工合并
