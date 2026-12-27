# 雪谷寻星 · 平安夜的最后一封信

平安夜，小禾在等山那边的灯塔。灯亮一下，爸爸报平安。亮两下，他就会回家。

你是一只背着邮包的兔子。和狐狸一起，从钟楼驿站的红邮筒取信，穿过白桦旧林与极光冰湖，把信送到灯塔，再把回信带到圣诞树下。

**[下载 Windows 免安装版](https://github.com/MavorX/SnowValley/releases/latest/download/SnowValley-Windows-x64.zip)** · [下载 Java 版](https://github.com/MavorX/SnowValley/releases/latest/download/SnowValley.jar) · [查看发行说明](https://github.com/MavorX/SnowValley/releases/latest)

![钟楼驿站的雪地上，兔子和狐狸正准备去红邮筒取信](docs/town.png)

## 开始游戏

- **Windows 64 位**　完整解压压缩包，双击 `雪谷寻星.exe`。已包含运行环境。想玩文字版可双击 `控制台版.cmd`。
- **Java 版**　需要 Java 8 或更高版本。下载 `SnowValley.jar`，在所在目录运行 `java -jar SnowValley.jar`。文字版使用 `java -jar SnowValley.jar --console`。

图形版会自动保存进度、最高分和解谜记录。存档位于用户目录下的 `.snowvalley/snowtrail.properties`。文字版只保留本次运行的进度。游戏全程离线，声音默认关闭，可在封面开启。

## 第一次送信

点红邮筒取信，照着信里的两张照片去雪地找车票。到白桦旧林后，你可以选择修哪座桥。这会决定你在冰湖上遇到的是一排引灯，还是三面雪旗。

三站共有 36 个探索地点。每站都藏着一片遗失的合影，集齐后把回信送到小禾手里，就能解锁隐藏画面。想单独解谜，可以从主菜单进入「谜题挑战」，或在「解谜手记」里按站点挑选 40 道谜题。

| 操作 | 鼠标或键盘 |
| --- | --- |
| 移动与互动 | 点击地面或景物，也可用方向键或 WASD 移动，靠近后按 E 或空格 |
| 加速、缩放 | 按住 Shift 加速，滚轮缩放 |
| 请狐狸找线索 | 按 Q 或点击狐狸 |
| 查看地图、地名 | M 打开地图，V 切换地名 |
| 查看行囊、恢复状态 | B 打开行囊，H 喝热可可，R 回营恢复体力 |
| 查看指南、暂停 | F1 查看指南，Esc 暂停或返回 |

## 从源码运行

项目使用 Java Swing，无第三方 Java 依赖。安装 JDK 后，在 Windows 下双击 `run.cmd` 启动图形版，或双击 `console.cmd` 启动文字版。运行 `.\run.cmd test` 可以检查游戏规则、存档、寻路和界面操作。

也可将项目作为现有 Java 项目导入 Eclipse，运行 `snowvalley.ChristmasAdventure`。源码位于 `src/`，游戏画面、音效、字体和谜题位于 `resources/`，回归测试位于 `test/`。

## 字体与素材

场景、角色与题字使用图像生成工具制作，音乐和音效由 Sound 生成并剪辑。游戏内使用[霞鹜文楷屏幕阅读版](https://github.com/lxgw/LxgwWenKai-Screen/releases/tag/v1.530)和 [Bree Serif](https://github.com/google/fonts/tree/main/ofl/breeserif)。两款字体的 SIL Open Font License 随字体保存在 [resources/fonts](resources/fonts)。
