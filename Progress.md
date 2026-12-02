# 进度快照

## Current State
2026-12-02：项目初始化完成，算法内核 + JVM 单测 + 起课 MVP 界面已落地，正在打通首次 Gradle 构建（JDK21/Gradle 8.14.3 已装到项目局部 `.tools/`）。

## Recent Changes
- 2026-12-02 建库：Gradle 配置（AGP 8.13.0 / Kotlin 2.2.20 / Compose BOM 2026.11.01）、Manifest、自适应图标、墨黑鎏金主题
- 2026-12-02 算法内核：九宫 `step = (start + count − 1) % 9` 三步递推、十二时辰、子初/夜子时双流派、农历换算（lunar 1.7.8）
- 2026-12-02 单测：向量（5/5/7→小吉/天德/空亡、1/1/1→大安×3、12/30/12→速喜/小吉/病符）、时辰映射、春节与子时换日边界

## Next
1. 首次构建跑通 `testDebugUnitTest` + `assembleDebug`
2. 真机装包截图验收
3. 掌诀动画 / 历史记录 / 设置（换日开关）
