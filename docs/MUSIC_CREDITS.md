# FRAME RADIO · 音乐署名与许可证

FRAME 的常驻背景电台目前收录 4 首来自 [FreeVibeVault](https://freevibevault.com) 的纯音乐，全部以 [Creative Commons Attribution 4.0 International（CC BY 4.0）](https://creativecommons.org/licenses/by/4.0/) 授权。

- **统一署名文案**：`Music by FreeVibeVault via FreeVibeVault (https://freevibevault.com)`
- **许可证**：https://creativecommons.org/licenses/by/4.0/
- **来源站点的许可证说明**：https://freevibevault.com/license （2026-12-26 核对；页面写明“Every FreeVibeVault track is released under the Creative Commons BY 4.0 license”）
- **核对方式**：逐首曲目页的 `MusicRecording` 结构化数据中，`byArtist.name` 为 `FreeVibeVault`、`license` 为 `https://creativecommons.org/licenses/by/4.0/`；播放器“完整署名文本”里也原样保存了这些信息。
- **改动说明**：为离线 / 站内播放，我们将原始 MP3 与封面下载到 `static/audio/`、`static/images/music/`，**音频与封面内容未作修改**。代码没有重新分发为独立音乐库；若未来公开运营，仍请保留本页与播放器中的署名。

## 曲目列表（按播放顺序）

| # | 曲名 | 作者 | 时长 | 原始发布页 | 站内文件 |
| --- | --- | --- | --- | --- | --- |
| 1 | Quiet Reflections from a Taxi Window | FreeVibeVault | 2:57 | https://freevibevault.com/track/o3dlwvg0dx3rvigd5daupnnm | `audio/quiet-reflections.mp3` / `images/music/quiet-reflections.jpg` |
| 2 | Underneath the Stars on a Tokyo Rooftop | FreeVibeVault | 3:44 | https://freevibevault.com/track/o3s0kkkaw7v9kj3s49a3rguz | `audio/tokyo-rooftop.mp3` / `images/music/tokyo-rooftop.jpg` |
| 3 | Taxi Drifts | FreeVibeVault | 2:48 | https://freevibevault.com/track/ybryq5xd7umnwp7w41ov71t4 | `audio/taxi-drifts.mp3` / `images/music/taxi-drifts.jpg` |
| 4 | Receipt in the Slot | FreeVibeVault | 3:27 | https://freevibevault.com/track/p345hryxj8fttzr74a3yja7c | `audio/receipt-in-the-slot.mp3` / `images/music/receipt-in-the-slot.jpg` |

这张表与 MySQL 的 `music_track` 表、`/api/v1/music/tracks` 返回值一致；`source_url`、`license_url`、`attribution` 三个字段是页面版权面板的数据源，后续增删曲目请一起维护。

## 逐首完整署名

### 1. Quiet Reflections from a Taxi Window

> "Quiet Reflections from a Taxi Window" by FreeVibeVault via FreeVibeVault (https://freevibevault.com), licensed under CC BY 4.0 (https://creativecommons.org/licenses/by/4.0/).

- 氛围注脚：雨夜出租车 · 钢琴与大提琴
- 乐器：爵士钢琴 / 大提琴 / 颤音琴 / 刷鼓
- BPM：67　调性：D Major　Released: 2026-05-12

### 2. Underneath the Stars on a Tokyo Rooftop

> "Underneath the Stars on a Tokyo Rooftop" by FreeVibeVault via FreeVibeVault (https://freevibevault.com), licensed under CC BY 4.0 (https://creativecommons.org/licenses/by/4.0/).

- 氛围注脚：东京屋顶 · 星空与钢琴
- 乐器：爵士钢琴 / 大提琴 / 刷鼓
- BPM：67　调性：D Major　Released: 2026-05-12

### 3. Taxi Drifts

> "Taxi Drifts" by FreeVibeVault via FreeVibeVault (https://freevibevault.com), licensed under CC BY 4.0 (https://creativecommons.org/licenses/by/4.0/).

- 氛围注脚：天亮前的出租车 · 长笛与尼龙弦
- 乐器：爵士钢琴 / 长笛 / 尼龙弦吉他 / 低音提琴 / 刷鼓
- BPM：71　调性：D# Minor　Released: 2026-05-16

### 4. Receipt in the Slot

> "Receipt in the Slot" by FreeVibeVault via FreeVibeVault (https://freevibevault.com), licensed under CC BY 4.0 (https://creativecommons.org/licenses/by/4.0/).

- 氛围注脚：深夜街角 · 口琴与钢片琴
- 乐器：爵士钢琴 / 口琴 / 钢片琴 / 低音提琴 / 刷鼓
- BPM：70　调性：C Major　Released: 2026-06-24

## CC BY 4.0 要点（便于以后维护）

- 允许复制、分发、改编和商业使用；
- **必须**以合理方式署名作者、保留许可证链接并说明是否修改；本项目未修改音频；
- 不得暗示作者为本项目背书；
- 不应将原始音频单独作为音乐素材再分发或转售；
- 完整条款以 https://creativecommons.org/licenses/by/4.0/legalcode 为准。
