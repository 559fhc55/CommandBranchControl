# 实现与验证计划

## 已完成的源码工作

- 为 Minecraft 1.21.11 和 26.1.2 建立独立 Fabric 工程。
- 实现共享的不可变规则模型、命令节点匹配器和规则集合。
- 实现受支持 TOML 子集的配置解析、校验与原子重载存储。
- 添加 Fabric 初始化入口和 `/cbc reload`。
- 在 Brigadier 命令执行边界增加 Mixin 检查，运行时使用解析节点范围，而不是仅依赖原始命令字符串前缀。
- 适配 Minecraft PermissionSet / PermissionCheck 权限 API。
- 添加规则匹配与配置解析单元测试。
- 参数条件支持正向/否定匹配：规则内部多条件 AND，多条规则 OR；新增否定匹配与组合条件测试。
- README 已更新为中文，许可证为 MIT。

## CI 构建状态

提交 `e6c8c99dbfbb61d29e90877bea80ee1a8bfee745` 的 GitHub Actions 两个任务均成功：
- `fabric-1.21.11`：Gradle build 成功，JAR 已上传为 Actions artifact。
- `fabric-26.1.2`：Gradle build 成功，JAR 已上传为 Actions artifact。

这证明源码通过当前 CI 环境的构建流程，但不代表已经完成真实服务器运行验证。

## 仍需完成的验证

1. 在 Minecraft 1.21.11 专用服务器上安装模组并验证启动、命令放行与拦截。
2. 在 Minecraft 26.1.2 专用服务器上重复上述测试。
3. 验证嵌套 `execute run`、函数文件、命令方块、RCON 和控制台来源识别。
4. 验证别名/重定向命令和二次命令执行路径是否存在绕过。
5. 补充多规则优先级、参数谓词和边界条件测试。
6. 当前参数条件层已支持 AND（同一规则多个 matcher）、OR（多条规则任一命中）和 NOT（`NOT_` matcher）；仍需评估是否增加支持括号分组的任意嵌套布尔表达式。
7. 完成服务器验证后再发布正式 Release，并打包源代码归档。

## 匹配与配置说明

- 规则的 `path` 按 Brigadier 解析节点顺序匹配。
- `*` 表示匹配一个解析节点，不是任意长度通配符。
- `[rules.argument_matchers]` 的键是从 0 开始的解析 token 索引；例如 `1 = "PLAYER_NAME"` 用于匹配 `kill` 后面的目标参数。多个 matcher 是 AND 关系。支持 `PLAYER_NAME`、`SELECTOR`、`EXACT_TRUE`、`EXACT_FALSE`，以及 `NOT_PLAYER_NAME`、`NOT_SELECTOR`、`NOT_EXACT_TRUE`、`NOT_EXACT_FALSE`。多条规则之间是 OR 关系。
- 配置解析器只支持示例文件中使用的 TOML 子集。暂不支持完整 TOML 语法；不支持的语法会产生带行号的错误。
- 运行时命令检查基于 Brigadier 解析结果。独立 tokenizer 主要用于核心测试，不是运行时安全边界。
