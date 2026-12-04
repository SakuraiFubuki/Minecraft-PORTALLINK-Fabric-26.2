# Portal Link — Fabric 26.2 移植版

下界传送门链接预览模组：在客户端画出每个传送门的「链接范围」、对面传送门位置与编号，
并在链接不对称（会被送错门）时给出提示。

本仓库由 `portallink-26.3-fabric-1.16.4.jar` 反编译产物移植而来，目标 **Minecraft 26.2 / Fabric**。

## 目标版本（钉选）

| 项 | 值 |
|---|---|
| Minecraft | 26.2 |
| fabric-loader | 0.19.3 |
| fabric-loom | 1.17.19（26.x 原生 loom，无 `-remap`） |
| Fabric API | 0.157.0+26.2 |
| Gradle wrapper | 9.5.1 |
| Java | 25（toolchain 声明，foojay 自动 provision） |

26.x 起 Minecraft 不再混淆，构建脚本没有 mappings 行，依赖走 `implementation`。

## 构建

```sh
# Windows
gradlew.bat build

# Linux / macOS
./gradlew build
```

产物：`build/libs/portallink-1.17.0.jar`，丢进客户端 `mods/` 目录即可（`environment` 为 `client`）。

## 源码来源

1. 用 Vineflower 1.11.1 反编译原 jar（26.3 线），得到 36 个 `.java`；
2. 还原反编译痕迹：record 紧凑构造器、`varN` 局部变量名、迭代器展开的循环、多余的强转与别名三元式；
3. 修掉一处反编译产物级缺陷：`PortalI18n.tr(String)` 被还原成自我递归（原实现应为 `tr(key, new Object[0])`）；
4. 按 26.2 的真实 `InputConstants$Type` / `CycleButton` 签名重接两处 API（见下表）。

## 26.3 → 26.2 的实际差异（仅两处，均由 jar 内符号核实）

| 位置 | 26.3 原名 | 26.2 改法 | 依据 |
|---|---|---|---|
| `PortalLinkClient.registerKeyMappings` | `Type.KEYBOARD, 19` | `Type.KEYSYM, 80` | 26.3 把键盘输入统一到 SDL 扫描码（`Type.KEYBOARD`，a=4 … r=21，19 = P 键）；26.2 仍是 GLFW，`InputConstants$Type` 只有 `KEYSYM/SCANCODE/MOUSE`，其表里 `key.keyboard.p` = 80，且原版 26.2 全部按键绑定都用 `KEYSYM` |
| `PortalLinkConfigScreen` | `CycleButton.builder(...)` | `CycleButton.<String>builder(...)` | 26.2 同时存在 `builder(Function,Supplier)` 与 `builder(Function,T)` 两个重载，lambda 参数导致重载歧义；补类型见证即可 |

其余 API（`net.minecraft.resources.Identifier`、`net.minecraft.gizmos.*`、`GuiGraphicsExtractor`、
`SubmitNodeCollector`、`RenderTypes`、Fabric 的 `LevelRenderEvents` / `HudElementRegistry` /
`KeyMappingHelper` / `ClientCommands` 等）在 26.2 上签名一致，无需改动。

## 验证情况

- `gradlew build` 通过，无编译告警；
- 产物 jar 41 个 class，与原 jar 一一对应；
- 逐类 `javap` 对比：新旧 jar 成员签名集合各 617 行，**零差异**（没有反编译→重编译导致的丢失/改名）；
- `fabric.mod.json` 的 `${version}` 已展开为 `1.17.0`，`assets/portallink/**` 完整；
- **客户端实机冒烟（`gradlew runClient`）**：MC 26.2 + loader 0.19.3 下单模组正常载入，
  `[Portal Link] common init` / `PortalLink client initialised` 均输出，进世界后无异常；
- **端到端渲染验证**：用 datapack 在出生点旁搭出传送门后进世界，模组扫描到 3 个传送门、
  连续输出 `[ranges] columns=…`（范围网格与 gizmo 标签每帧提交，无异常），
  冲突检测在聊天栏打出本地化提示：
  `#9 传送门（-21, -58, 8）通向 #4（12, 67, 13），但那边回不来——可能会串门。`
  说明扫描 → 帧构建 → 链接解析 → 配色/范围规划 → 渲染 → HUD → i18n 全链路在 26.2 上跑通；
- 未覆盖（需真人交互）：`/portallink` 命令回显、设置界面里的控件操作、按键 `P` 的实际触发。

## 目录

```
src/main/java/com/heishan/portallink/
├── PortalLink.java / PortalLinkInit.java     常量、common 入口
├── client/                                   客户端入口、状态、配置读写、传送门编号
│   ├── command/  gui/  render/  scan/
├── config/PortalLinkConfig.java              config/portallink.json
├── core/                                     链接数学、解析、帧构建、范围规划（纯逻辑，可直接测）
└── i18n/PortalI18n.java                      自带 lang 表 + 游戏语言回退
src/main/resources/
├── fabric.mod.json
└── assets/portallink/{icon.png,lang/{en_us,zh_cn}.json}
```

## 使用

- 按键 `P`（可在「控制 → 按键绑定 → Portal Link」里改）：开关全部标记；
- `/portallink` 或 `/portallink list`：扫描并列出附近传送门链接状态；
- `/portallink toggle`：开关模组；`/portallink config`：打开设置界面；
- 配置文件：`config/portallink.json`（渲染开关、距离、范围高度等），
  `config/portallink-ids.json`（传送门编号表）。

## 许可

MIT，原作者 黑山大叔（heiheids），见 `LICENSE`。
