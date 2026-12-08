# JournalMod

## 支持目标

<table>
<thead>
<tr><th>Loader</th><th>Minecraft</th></tr>
</thead>
<tbody>
<tr><td><a href="forge/">Forge</a></td><td><a href="forge/1.20.1/">1.20.1</a></td></tr>
</tbody>
</table>

提供游戏日志书功能，以及相关日志内容、物品和界面。

## 发布资料

- [CurseForge 项目介绍（中英双语，v4.0.0）](docs/CURSEFORGE_DESCRIPTION_v4.0.0.md)
- [v4.0.0 配置指南（中英双语）](docs/CONFIGURATION_v4.0.0.md)
- [v4.0.0 更新日志](v4.0.0.md)

## Release Documentation

- [CurseForge project description (English and Chinese, v4.0.0)](docs/CURSEFORGE_DESCRIPTION_v4.0.0.md)
- [v4.0.0 configuration guide (English and Chinese)](docs/CONFIGURATION_v4.0.0.md)
- [v4.0.0 changelog](v4.0.0.md)

## 工程结构

可构建项目位于 [forge/1.20.1/](forge/1.20.1/)。仓库共享元数据保留在根目录。

## 构建

请进入目标目录并运行 Gradle Wrapper。

Windows PowerShell：

```powershell
cd forge/1.20.1
.\gradlew.bat clean build
```

Linux/macOS：

```sh
cd forge/1.20.1
./gradlew clean build
```
