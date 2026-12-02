# 九宫小六壬（XiaoLiuren）— 项目现状

## 这是什么
Android 单机 APP（Kotlin + Jetpack Compose），按**九宫掌诀**起课的「小六壬」占卜工具。全离线，不联网、不收集数据、无账号。

## 真实环境（2026-12-02 实测）
| 项 | 值 |
| --- | --- |
| 仓库 | `D:\Github\XiaoLiuren`（独立 git 库，尚未初始化远端） |
| JDK | 项目局部 `D:\Github\XiaoLiuren\.tools\jdk21\jdk-21.0.13.1+2`（Temurin 21 LTS，**不写全局 JAVA_HOME**） |
| Gradle | 项目局部 `.tools\gradle-8.14.3`，wrapper 指向腾讯镜像 |
| Android SDK | `D:\Android\Sdk`（platforms 36 / 36.1，build-tools 34–37，NDK，emulator） |
| 构建目标 | AGP 8.13.0 · Kotlin 2.2.20 · Compose BOM 2026.11.01 · compileSdk/targetSdk 36 · minSdk 26 |
| 真机 | `2201123C`（Android 13 / arm64-v8a），adb 已授权 |
| 农历库 | `cn.6tail:lunar:1.7.8`（MIT，离线换算） |

## 构建命令（必须带局部 JAVA_HOME）
```bash
cd D:/Github/XiaoLiuren
export JAVA_HOME=D:/Github/XiaoLiuren/.tools/jdk21/jdk-21.0.13.1+2
export ANDROID_HOME=D:/Android/Sdk
./gradlew :app:testDebugUnitTest      # 算法单测
./gradlew :app:assembleDebug          # 产出 app/build/outputs/apk/debug/app-debug.apk
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

## 代码结构
- `app/src/main/java/com/xiaoliuren/app/core/` — 纯 Kotlin 算法内核，无 Android 依赖：
  - `Palace.kt` 九宫元数据（宫名/掌位/五行/方位/吉凶/一句话象意）
  - `XiaoLiuRen.kt` 三数起课：`step(start, count) = (start + count - 1) % 9`，月→日→时递推
  - `Shichen.kt` 十二时辰（子=1 … 亥=12）
  - `LunarTime.kt` 公历→农历 + 子时换日（`ZI_CHU` / `YE_ZI` 两种流派）
- `core/Reading.kt` — 断语引擎：五行生克 + 三宫定位 + 总评/应期/建议 + 事类断语（自撰口径）
- `core/Topic.kt` — 问事类别（综合/财运/感情/事业/健康/出行/失物）
- `ui/Theme.kt` + `ui/Tokens.kt` — 墨黑 + 鎏金配色与设计令牌
- `ui/ShareCard.kt` — 1080×1520 竖版分享长图（离屏渲染 + FileProvider）
- `ui/PalmDiagram.kt` / `ui/MiniPalm.kt` — 掌诀九宫图与历史缩略图
- `app/src/main/java/com/xiaoliuren/app/MainActivity.kt` — 起课页（农历/报数/此刻三入口 + 三宫结果）
- `app/src/test/java/...` — JVM 单测（算法向量、时辰映射、换日边界）

## 已知问题 / 待办
- 掐指动画已实现（52ms/格），但无"落定"高亮收束动画；
- 历史记录、分享卡、断语体系（三宫联断/应期）未做；
- `小吉` 五行按用户指定改为「水」，方位随之为「北」（原表为木/东南），**待最终确认**；
- 闰月起课规则（按本月/按下月）尚未定案。

## 禁止事项
- 不新增网络权限；不引入 GPL/AGPL 依赖；不抄无 LICENSE 或「禁止商用」仓库的代码（如 qigua-android、zhangzhongjue），只参考规则与交互。
