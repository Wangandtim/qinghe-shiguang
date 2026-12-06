# 青禾食光管理端

完整环境配置和一键启动方式见仓库根目录的 [README](../README.md)。

独立开发时，在本目录执行：

```bash
npm ci --no-audit --no-fund
npm run dev
```

默认访问 `http://127.0.0.1:8081`，API 代理目标为 `http://127.0.0.1:8090`，可通过 `VUE_APP_PROXY_TARGET` 修改。先按根目录说明启动后端。

生产构建：`npm run build:prod`，输出到 `dist/`。
