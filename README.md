# Panoramas Switcher

一个面向 **Minecraft Java Edition 26.2** 的 Fabric 模组：在主菜单添加标题背景切换按钮，通过带预览图的选择界面切换经典泥土背景与 Minecraft 历代官方标题全景图。

- 仓库地址：https://github.com/SakuraiFubuki/Minecraft-PanoramasSwitcher-Fabric-26.2
- 问题反馈：https://github.com/SakuraiFubuki/Minecraft-PanoramasSwitcher-Fabric-26.2/issues

## 功能

- 主菜单右下角新增切换按钮，点击后打开独立的背景选择界面，不再直接轮换。
- 顶层第一项固定为“原版（当前版本）”，其后按版本从高到低排列。
- 内置 25 套官方标题背景：经典泥土背景、Beta 1.8 至 1.12.2 的 5 套全景图，以及 1.13 至 26.4.1 的 19 套全景图。
- `26.4 / 26.4.1` 折叠为一张卡片，点击进入二级菜单分别选择 `26.4.1` 与 `26.4`。
- `Beta 1.8 - 1.12.2` 的 5 套不同全景图折叠为一张卡片，点击进入二级菜单选择对应版本区间。
- 每张预览图下方标注释义版本范围；有单一官方更新名称的版本会在版本号前显示名称，并随游戏语言切换中英文；跨多个更新的区间和热修复版本只显示版本号。
- 经典泥土背景使用官方 16×16 纹理，以 32px 平铺渲染，还原全景图时代之前的主菜单效果。
- 支持鼠标滚轮和拖动滚动条，当前选中的版本会高亮显示；二级菜单的返回按钮回到上一层选择界面。
- 选择会保存到 `config/panoramas-switcher.json`，下次启动自动恢复。
- 支持资源包或模组内置的自定义全景图与自定义泥土背景。

## 环境要求

| 项目 | 版本 |
| --- | --- |
| Minecraft Java Edition | 26.2 |
| Fabric Loader | 0.19.3 或更高 |
| Fabric API | 26.2 对应版本（开发环境使用 `0.157.0+26.2`） |
| Java | 25 |

## 安装

1. 为 Minecraft 26.2 安装 Fabric Loader。
2. 将 Fabric API 放入 `.minecraft/mods/`。
3. 将构建产物 `panoramas-switcher-1.0.3.jar` 放入 `.minecraft/mods/`。
4. 启动游戏，在主菜单右下角点击背景切换按钮。

## 使用说明

- 点击主菜单右下角的图标按钮打开背景选择界面。
- 点击具体版本卡片会立即应用背景并返回主菜单。
- 点击 `26.4 - 26.4.1` 或 `Beta 1.8 - 1.12.2` 折叠卡片进入二级菜单。
- 顶层界面的“返回”按钮或 `Esc` 回到主菜单；二级界面的“返回”按钮或 `Esc` 回到上一级选择界面。

## 版本覆盖

| 文件夹 | 版本范围 | 更新名称 / 说明 |
| --- | --- | --- |
| `classic-0.0.12a-b1.7.3` | 0.0.12a - b1.7.3 | 经典泥土背景（无单独版本名称） |
| `b1.8` | Beta 1.8 - Beta 1.8.1 | Adventure Update (Part 1) / 冒险更新（第一部分） |
| `1.0` | 1.0 - 1.4.7 | 跨多个更新（只显示版本号） |
| `1.5.1` | 1.5.1 - 1.8.9 | 跨多个更新（只显示版本号） |
| `1.9` | 1.9 - 1.10.2 | 跨多个更新（只显示版本号） |
| `1.11` | 1.11 - 1.12.2 | 跨多个更新（只显示版本号） |
| `1.13` | 1.13 - 1.13.2 | Update Aquatic / 水域更新 |
| `1.14` | 1.14 - 1.14.4 | Village & Pillage / 村庄与掠夺 |
| `1.15` | 1.15 - 1.15.2 | Buzzy Bees / 嗡嗡蜂群 |
| `1.16` | 1.16 - 1.16.5 | Nether Update / 下界更新 |
| `1.17` | 1.17 - 1.17.1 | Caves & Cliffs: Part I / 洞穴与山崖（第一部分） |
| `1.18` | 1.18 - 1.18.2 | Caves & Cliffs: Part II / 洞穴与山崖（第二部分） |
| `1.19` | 1.19 - 1.19.4 | The Wild Update / 荒野更新 |
| `1.20` | 1.20 - 1.20.6 | Trails & Tales / 足迹与故事 |
| `1.21` | 1.21 - 1.21.3 | Tricky Trials / 棘巧试炼 |
| `1.21.4` | 1.21.4 | The Garden Awakens / 苍园觉醒 |
| `1.21.5` | 1.21.5 | Spring to Life / 春意盎然 |
| `1.21.6` | 1.21.6 - 1.21.8 | Chase the Skies / 追逐天空 |
| `1.21.9` | 1.21.9 - 1.21.10 | The Copper Age / 铜器时代 |
| `1.21.11` | 1.21.11 | Mounts of Mayhem / 群骑纷争 |
| `26.1` | 26.1 - 26.1.2 | Tiny Takeover / 小鬼当家 |
| `26.2` | 26.2 | Chaos Cubed / 混沌立方 |
| `26.3` | 26.3 | Wilderness Bound / 奔赴荒野 |
| `26.4` | 26.4 | Deep Freeze / 至深寒意 |
| `26.4.1` | 26.4.1 | 热修复版本（无单独名称） |

说明：Beta 1.8 - 1.12.2 并不是同一张全景图，Mojang 官方客户端中实际包含 5 套不同全景图，因此全部保留并收纳到折叠分组中。所有正式版与 Beta 版本的标题背景均已对照 Mojang 版本清单与官方资源文件核对，无遗漏。

## 构建

需要 JDK 25，项目自带 Gradle Wrapper：

```bash
# Linux / macOS
./gradlew build

# Windows
gradlew.bat build
```

构建产物位于 `build/libs/panoramas-switcher-1.0.3.jar`。本地测试客户端可运行：

```bash
./gradlew runClient
```

`build/`、`.gradle/`、`run/` 等生成目录已加入 `.gitignore`，不会提交到仓库。

## 自定义背景

在资源包或模组的以下路径放置文件，即可自动出现在选择界面中：

```text
assets/panoramas-switcher/background/<name>/
├── panorama_0.png
├── panorama_1.png
├── panorama_2.png
├── panorama_3.png
├── panorama_4.png
├── panorama_5.png
└── panorama_overlay.png   # 可选，缺失时回退到原版叠加层
```

自定义泥土背景则放置单个 `dirt.png`，文件夹结构与上面相同。自定义条目没有内置翻译时会直接以文件夹名 `<name>` 作为标签。

## 贡献者与许可

- 作者：mmh1146
- 贡献者：SakuraiFubuki
- 许可证：CC0-1.0，详见 [LICENSE](LICENSE)
