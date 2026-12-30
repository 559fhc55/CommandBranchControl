# CommandBranchControl（CBC）

CommandBranchControl 是一个面向 Minecraft Java 专用服务器的 Fabric 服务端模组，用于按**命令分支**配置权限限制，而不是简单地封禁整个命令根节点。

> 当前状态：两个目标版本均已通过 GitHub Actions 的 Gradle 构建并上传构建产物；仍处于开发验证阶段。尚未完成真实专用服务器上的完整运行测试，因此暂不标记为正式稳定版。

## 支持的 Minecraft 版本

| 版本 | Java 编译目标 | Gradle 构建环境 |
|---|---:|---:|
| 1.21.11 | Java 21 | Java 25 |
| 26.1.2 | Java 25 | Java 25 |

两个版本使用独立的 Gradle 子项目，因为不同版本的映射和权限 API 存在差异。

## 当前已实现

- 两个版本独立的 Fabric 模组工程，以及共享的规则核心。
- 不可变命令规则模型、命令节点匹配器和规则集合。
- 配置子集解析与输入校验；解析失败时不会覆盖当前生效配置。
- Fabric 初始化入口与 `/cbc reload` 重载命令。
- 在 Brigadier 命令执行边界检查解析结果，基于解析节点范围匹配，而不是只检查原始命令字符串前缀。
- 基于 Minecraft PermissionSet / PermissionCheck API 的权限级别判断。
- 参数条件支持正向与否定匹配；同一规则中的多个参数条件按 AND 组合，不同规则按 OR 组合（命中任一阻止规则即拒绝）。
- 核心规则匹配和配置解析的单元测试。
- MIT 开源许可证。

## 尚待完成的验证与功能

以下项目不能仅凭成功编译视为已验证：

- 在 1.21.11 和 26.1.2 的真实专用服务器上分别安装、启动和执行测试。
- 验证嵌套的 `execute run`、函数文件、命令方块、RCON 与控制台来源识别。
- 验证重定向/别名命令在运行时的拦截行为，以及所有可能的二次命令执行路径。
- 目前 AND / OR / NOT 已在参数条件层实现基础组合语义；更复杂的嵌套布尔表达式（例如任意括号分组）仍未实现。
- 完成上述验证后，再发布正式 Release。

## 构建

当前 CI 使用 JDK 25 和 Gradle 9.9.4。请在本机安装 JDK 25 与 Gradle 9.9.4，然后在仓库根目录执行：

```sh
gradle -p fabric-1.21.11 build
gradle -p fabric-26.1.2 build
```

构建成功后，分别在对应子项目的 `build/libs/` 目录查找 JAR。请注意：CI 产物是临时构建附件，不等同于经过完整服务器测试的正式发行版。

## 配置与重载

首次启动后，模组会创建：

```
config/commandbranchcontrol.toml
```

编辑配置后，可从服务器控制台或符合权限要求的服主级操作员执行：

```
/cbc reload
```

配置解析器目前只支持项目示例文件所定义的 TOML 子集，包含 `[general]`、`[[rules]]` 和 `[rules.argument_matchers]` 等结构；它不是完整 TOML 实现。未知或不支持的语法会报出带行号的错误。参数匹配器可使用 `PLAYER_NAME`、`SELECTOR`、`EXACT_TRUE`、`EXACT_FALSE` 及对应的 `NOT_` 否定形式。一个规则内配置的多个参数匹配器必须全部成立（AND）；多条规则之间按任意一条命中（OR）处理。

## 构建状态

[查看 GitHub Actions 构建记录与 JAR 附件](https://github.com/559fhc55/CommandBranchControl/actions)

[查看实现计划](docs/IMPLEMENTATION_PLAN.md)

## 许可证

本项目采用 [MIT License](LICENSE)。
