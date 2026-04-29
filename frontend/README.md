# 前端运行说明（开发者速览）

简要说明如何在本地运行、构建和调试前端项目。

前置条件
- Node.js >= 16（建议使用 18+）
- npm

安装依赖
```bash
cd frontend
npm install
```

本地开发
```bash
cd frontend
npm run dev
```

构建生产包
```bash
cd frontend
npm run build
npm run preview   # 本地预览构建结果
```

环境变量
- 在 `Vite` 中使用 `VITE_` 前缀声明环境变量。
- 常用变量：
  - `VITE_API_BASE_URL`：后端 API 基础地址（默认 `/api`）。

主要文件说明
- `src/utils/request.ts`：统一的 axios 请求封装（鉴权、错误提示、401 跳转）。
- `src/stores/auth.ts`：Pinia 鉴权存储，负责 token 和当前用户信息。
- `src/router/index.ts`：路由中心，包含门户与管理后台路由及守卫。

调试建议
- 若遇到依赖二进制安装问题（如 esbuild），可尝试删除 `node_modules` 与 `package-lock.json` 后重装：
  ```bash
  rm -rf node_modules package-lock.json
  npm install --no-audit --no-fund
  ```
- 编辑器若提示 TypeScript 关于 `baseUrl` 的弃用警告，已在 `tsconfig.app.json` 中设置 `ignoreDeprecations` 来抑制编辑器提示。

联调要点
- 管理后台阅读量问题：使用 `GET /admin/posts/{id}`（adminDetail）不会增加阅读量，请在管理员编辑/查看时调用该接口。

如需我代为启动 dev 并联调后端接口，请回复“开始联调”。
