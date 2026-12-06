# 青禾食光 · Qinghe Shiguang

<img src="wx_admin/src/assets/logo/qinghe.png" alt="青禾食光 Logo" width="96" />

青禾食光是一套健康饮食管理平台，包含微信小程序、Web 管理端与 Spring Boot 后端。以森林绿、暖白和食物图片为视觉基调，支持食物营养查询、饮食日记、推荐、收藏与食友圈。

## 项目结构

| 目录 | 内容 |
| --- | --- |
| `wx_admin/` | Vue 2、Element UI、ECharts 管理端 |
| `wx_healthy_diet/` | 微信原生小程序及页面回归测试 |
| `wx_serve/` | Spring Boot 2.5.15、RuoYi 3.8.6、MyBatis 后端 |
| `scripts/sql/schema-demo.sql` | 31 张表的结构、系统演示配置及食物素材数据 |
| `scripts/sql/001-food-categories.sql` | 食物分类字典修复 |
| `健康饮食/` | 初始化数据引用的图片源文件 |
| `assets/brand/` | 青禾食光 Logo 原稿 |
| `start.ps1` / `stop.ps1` | 本机开发服务启动与停止 |
| `preview-miniprogram.ps1` | 生成本机预览目录并打开微信开发者工具 |

## 环境准备

当前开发环境已使用 Windows、PowerShell 7、Node.js 24、JDK 21、Maven 3.6.2、MySQL 8 和 Redis 验证。将 `node`、`npm`、`java`、`mvn`、`mysql` 加入 PATH，先启动 MySQL 和 Redis。

默认端口：管理端 `8081`，后端 `8090`，MySQL `3306`，Redis `6379`。本机脚本使用 Redis 的 **1 号数据库**，后端与管理端绑定 `127.0.0.1`。

## 本机启动

1. 克隆仓库，进入仓库根目录，在 PowerShell 中执行：

   ```powershell
   New-Item -ItemType Directory -Path .local -Force
   Copy-Item dev.config.example.json .local/config.json
   ```

2. 在 `.local/config.json` 填写自己的 MySQL 账号与密码。默认数据库为 `wx_jkys_local`；可通过 `DB_NAME` 指定其他开发数据库。启动脚本会自动生成每个工作区独立的 `JWT_SECRET` 并存入这个本机配置文件。

3. 启动项目：

   ```powershell
   ./start.ps1
   ```

   脚本会创建缺失的开发数据库，仅在库为空时导入初始化数据，恢复图片、打包后端并安装管理端依赖。已有数据库缺表时会报错并保留已有数据，此时应改用新的 `DB_NAME`。

4. 打开 [Web 管理端](http://127.0.0.1:8081)。初始化管理员为 `admin` / `admin123`，登录时填写页面显示的验证码。

停止服务：

```powershell
./stop.ps1
```

修改 Java 代码后先停止再重新启动。仅在已经完成打包时使用 `./start.ps1 -SkipBuild`。运行日志保存在 `.local/`，上传文件保存在 `wx_serve/data/upload/`，两者均不提交到 Git。

## 微信小程序预览与登录

安装微信开发者工具，并在工具中开启服务端口。脚本默认 CLI 路径为 `D:\Program Files (x86)\Tencent\微信web开发者工具\cli.bat`，安装位置不同可修改脚本，或使用下方的手动导入方式。

```powershell
# 若有自己的小程序，先设置已获开发权限的 AppID；不设置则使用测试号。
$env:MINIPROGRAM_PREVIEW_APPID = '你的AppID'
./preview-miniprogram.ps1
```

脚本把源码同步到被 Git 忽略的 `.local/miniprogram-preview/`，保留已有预览 AppID，并生成本机调试配置。手动导入可执行 `./preview-miniprogram.ps1 -SyncOnly`，然后在开发者工具中导入这个目录。修改源码后执行同一同步命令，再在工具中编译。

小程序 API 地址集中在 `wx_healthy_diet/app.js`，默认 `http://127.0.0.1:8090`，适用于本机模拟器。真机调试需要另行配置可访问的服务地址。

- **本地体验登录**：先运行 `start.ps1`，在小程序“我的”页面点击“本地体验登录”。后端创建独立的“青禾体验同学”账号，重复登录复用账号和已有数据。入口仅在 `local` 配置、功能开关开启且请求来自本机时开放。
- **微信登录**：在 `.local/config.json` 填写同一小程序的 `WECHAT_APP_ID` 和 `WECHAT_APP_SECRET`，重启后端。预览项目的 AppID 必须与后端一致。客户端使用 `wx.login` 获取临时 code，服务端与微信交换身份，未配置或配置不匹配时显示明确错误。

初始化数据不包含历史用户资料、微信标识、个人饮食记录、发帖或操作日志。原始 `wx_jkys_v4.sql` 仅保留在原工作区，已被 Git 忽略；新成员直接使用仓库内的脱敏初始化数据即可启动。

## 验证与构建

```powershell
# 小程序页面与登录回归测试
npm --prefix wx_healthy_diet test

# 后端单元测试
mvn -B -f wx_serve/pom.xml test

# 管理端生产构建
npm --prefix wx_admin ci --no-audit --no-fund
npm --prefix wx_admin run build:prod
```

管理端部署输出为 `wx_admin/dist/`；后端打包命令为 `mvn -B -f wx_serve/pom.xml package`。数据库与 Redis 不参与现有单元测试。`.local/config.json`、微信私有配置、依赖目录和构建产物均不上传。

## 协作

`main` 保存可运行版本。成员从 `main` 创建 `feature/功能名称` 或 `fix/问题名称` 分支，完成验证后通过 Pull Request 合并。详细约定见 [CONTRIBUTING.md](CONTRIBUTING.md)。私有仓库的维护者可在 GitHub 的 **Settings → Collaborators** 邀请成员。

当前版本以本机开发和功能验证为主。小程序业务接口仍沿用原项目按昵称关联数据的方式；正式部署前需要完成服务端会话认证、按用户 ID 隔离数据、HTTPS 与生产密钥配置。本地体验入口和演示管理员用于开发。

## 来源与素材

管理端与后端基于 [RuoYi-Vue](https://github.com/yangzongzhuan/RuoYi-Vue)，原项目的 MIT 声明保留在 [licenses/RuoYi-Vue-MIT.txt](licenses/RuoYi-Vue-MIT.txt)。导航图标采用 [Lucide](https://lucide.dev/)，授权声明位于 `wx_healthy_diet/static/navigation/LICENSE.lucide.txt`。图片和文章沿用项目已有素材，本次仓库整理未对其另行授予开源许可。
