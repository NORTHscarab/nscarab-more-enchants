# 贡献指南

## 提交规范

提交信息遵循 Conventional Commits，格式：

```text
<type>(<scope>): <摘要>

<正文（可选）>

<脚注（可选）>
```

- 摘要使用中文和动宾结构，句末不加句号，建议不超过 50 个字符
- 一个提交只做一件独立的事，避免把无关改动混在一起
- 正文与摘要之间空一行，说明动机和主要改动
- 提交前运行 `./gradlew build`
- 不要提交 `build/`、`.gradle/`、`run/`、`.idea/` 等生成目录，它们已在 `.gitignore` 中

### 常用 type

| type | 说明 |
|------|------|
| `feat` | 新功能、新附魔 |
| `fix` | 修复缺陷 |
| `docs` | 文档、语言文本 |
| `refactor` | 不改变行为的重构 |
| `test` | 测试 |
| `build` | 构建脚本与依赖 |
| `ci` | CI 配置 |
| `chore` | 杂项维护 |
| `revert` | 回退提交 |

### scope

`scope` 可选，使用小写英文和连字符：`pressure`、`sleepy`、`playing-possum`、`scapegoat`、`enchants`、`build`、`docs`。跨多个范围时可省略 scope，例如 `docs: 微调 README 文案`。

### 提交模板

仓库根目录的 `.gitmessage` 是提交模板，可在本地启用：

```bash
git config commit.template .gitmessage
```

## 分支与版本

- 主要开发分支为 `master`
- 新功能和修复可以使用 `feat/<name>`、`fix/<name>` 分支开发，确保构建通过后再合并
- 版本标签使用 `vMAJOR.MINOR.PATCH`，例如 `v0.1.0`
- 重写已推送的历史前先做好备份并通知协作者；推送时使用 `--force-with-lease`
