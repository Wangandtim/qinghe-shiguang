# 协作约定

## 分支与提交

从最新 `main` 创建功能分支，避免多人直接修改 `main`：

```bash
git switch main
git pull --ff-only
git switch -c feature/your-feature
# 修改并完成验证后
git add <本次修改的文件>
git commit -m "feat: 描述具体功能"
git push -u origin feature/your-feature
```

修复问题使用 `fix/` 分支。提交说明可使用 `feat:`、`fix:`、`docs:`、`chore:` 前缀，一次提交围绕一个问题。推送后在 GitHub 创建 Pull Request，描述触发场景、行为变化和验证结果；界面修改附截图。

## 配置与数据

- 每人独立维护 `.local/config.json` 和自己的开发数据库；只修改配置示例，不提交真实密码、微信 AppSecret 或访问令牌。
- 不上传 `.local/`、原始数据库导出、日志、用户上传文件、微信私有项目配置、`node_modules/`、`target/` 和 `dist/`。
- `scripts/sql/schema-demo.sql` 用于空库初始化，不直接作用于已有数据库。表结构或字典变更通过单独的增量 SQL 交付，并在 PR 中说明执行条件。
- API 地址集中配置，避免在新页面中写入其他开发者的本机地址。
- 更新 npm 依赖时一并提交相应 `package-lock.json`，其他成员使用 `npm ci` 安装。

## 修改后的验证

- 小程序逻辑：运行 `npm --prefix wx_healthy_diet test`，并在微信开发者工具中验证相关页面。
- Java 逻辑：运行 `mvn -B -f wx_serve/pom.xml test`，涉及接口时再启动服务检查实际响应。
- 管理端界面：运行 `npm --prefix wx_admin run build:prod`，并在浏览器中检查相关流程。

提交 PR 前检查 `git diff --cached`，确认只包含本次改动和可共享的内容。提交者完成验证，另一位成员检查后再合并。
