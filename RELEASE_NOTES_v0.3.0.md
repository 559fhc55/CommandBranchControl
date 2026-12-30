# CommandBranchControl v0.3.0（预发布版）

这是 CBC 的首个双版本测试预发布包，供服务器管理员安装试用并反馈问题。

## 支持版本

- Minecraft Java 1.21.11（Fabric）
- Minecraft Java 26.1.2（Fabric）

请按服务器的 Minecraft 版本选择对应 JAR，不要混用。

## 当前功能

- 按 Brigadier 命令分支配置限制，而不是简单封禁整个根命令。
- 支持多层命令路径与单层通配符 *。
- 参数匹配支持 PLAYER_NAME、SELECTOR、EXACT_TRUE、EXACT_FALSE 及其 NOT_ 否定形式。
- 同一条规则中的参数条件按 AND 组合；多条规则按 OR 组合。
- 支持权限等级 1–4 的规则阈值与控制台绕过设置。
- 提供配置热重载命令 /cbc reload。
- 配置解析失败时保留当前生效配置。

## 安装与初次测试

1. 在服务端安装与 Minecraft 版本匹配的 Fabric Loader 和 Fabric API。
2. 将对应版本的 CommandBranchControl-*.jar 放入服务端 mods 文件夹。
3. 启动一次服务器，让模组生成配置文件。
4. 编辑 config/commandbranchcontrol.toml，按需配置规则。
5. 从控制台执行 cbc reload（或按命令要求执行 /cbc reload），再用测试账号验证规则。

## 预发布说明

- 该版本已通过 GitHub Actions 中两个版本的 Gradle 构建和单元测试。
- 尚未完成所有目标版本的真实专用服务器集成验证。
- execute run、函数、命令方块、RCON、控制台身份识别、重定向别名等路径仍需在实际服务器环境中继续测试。
- 当前 AND/OR/NOT 是参数条件与规则层面的基础组合，不支持任意嵌套括号布尔表达式。
- 建议先在备份过的测试服务器上安装，不要直接用于关键生产服务器。

## 校验

同一 Release 中提供 SHA256SUMS.txt，可用于检查下载的 JAR 文件完整性。

## 许可证

MIT License。
