# GTL AE2 UI

为 GregTech Leisure 和 GTCEu Modern 的机器界面提供 AE2 风格的布局。适用于 **Minecraft 1.21.1 · NeoForge**。

[下载最新版本](https://github.com/yoshino-s/gtl-ae2-ui/releases/latest) · [报告问题](https://github.com/yoshino-s/gtl-ae2-ui/issues)

## 安装

1. 准备 Java 21 和 NeoForge 1.21.1 实例，安装 GTCEu Modern、LDLib、Applied Energistics 2 及其所需依赖。
2. 在 [GitHub Releases](https://github.com/yoshino-s/gtl-ae2-ui/releases) 下载以 `-1.21.1-neoforge.jar` 结尾的文件，放入 `mods/`。升级时移除旧版 JAR。
3. 多人游戏请在**客户端和服务端安装同一版本**，然后重启游戏和服务端。单人游戏只需安装一次。

| 组件 | 测试版本 |
| --- | --- |
| Minecraft | 1.21.1 |
| NeoForge | 21.1.268 |
| GTCEu Modern | 7.0.2 |
| LDLib | 1.0.35.a |
| Applied Energistics 2 | 19.2.20 |

GTLCore 和 GTMThings 为可选兼容模组。本项目不包含整合包或其他模组的 JAR。

## 界面

- 从顶部标签切换机器主页、编程电路、六面 I/O 和多方块结构诊断。可用标签随机器而变。
- 在编程电路页直接选择 0–32，也可以步进调整或清空设置。
- 左侧放置快捷按钮，右侧抽屉展开辅助配置，标题栏显示机器状态和返回按钮。
- 结构诊断页列出成型状态、主控坐标和已绑定的仓口。

## 从源码构建

需要 JDK 21、Bash、curl，以及 `sha256sum` 或 `shasum`。请将 `JAVA_HOME` 指向 JDK 21，或确保它位于 `PATH` 中。

```bash
git clone https://github.com/yoshino-s/gtl-ae2-ui.git
cd gtl-ae2-ui
./build-all.sh
```

脚本下载并校验三个仅用于编译的模组依赖，再通过 Gradle Wrapper 构建。已有相同版本的 JAR 可以直接放在 `neoforge-1.21.1/libs/`。首次构建还需要联网获取 Gradle 和 NeoForge 工具链。

构建结果和 `SHA256SUMS.txt` 位于 `dist/`。在该目录执行 `sha256sum -c SHA256SUMS.txt` 可以校验文件。

## 发布版本

维护者更新 `neoforge-1.21.1/gradle.properties` 的 `mod_version` 并提交后，推送与版本一致的 `vX.Y.Z` 标签。GitHub Actions 会检查版本、构建模组并将 JAR 和 SHA-256 校验文件上传到 GitHub Releases。

## 反馈

遇到切页卡顿或显示异常时，请附上机器名称、切换顺序、模组版本、单人或多人环境，以及 `latest.log` 中对应时段的错误。提交日志前请移除个人路径、用户名和服务器地址。

## 许可证

[MIT](LICENSE)
