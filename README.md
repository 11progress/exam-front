# 前端（工程教育评估平台）

Vue 3 + Vite + TypeScript + Element Plus + Vue Router + Axios。

## 脚本

| 命令 | 说明 |
|------|------|
| `npm install` | 安装依赖 |
| `npm run dev` | 启动开发服务器（热更新） |
| `npm run build` | 类型检查（`vue-tsc`）+ 生产构建，输出 `dist/` |
| `npm run preview` | 本地预览构建结果 |

## 开发代理

`vite.config.ts` 中将 **`/api` 代理到 `http://localhost:8080`**。Axios 实例 `baseURL` 为空字符串，请求路径写成 `/api/...` 即可在开发时走同源代理，无需额外配置 CORS。

若后端端口变更，请同步修改 `vite.config.ts` 中的 `target`。

## 目录说明

| 路径 | 说明 |
|------|------|
| `src/api/http.ts` | Axios 实例、请求/响应拦截器（Bearer、`code === 400` 提示） |
| `src/api/*.ts` | 按领域拆分的接口方法 |
| `src/utils/auth.ts` | `localStorage` 中的 token、role、userId、realName |
| `src/utils/datetime.ts` | 解析后端 `LocalDateTime`、考试倒计时格式化 |
| `src/router/index.ts` | 路由表与登录、角色守卫 |
| `src/views/` | 页面组件（`login`、`student`、`teacher`、`admin`） |
| `src/types/models.ts` | 与后端实体对齐的 TS 类型 |

## 环境要求

建议使用 **Node.js LTS**（18+ 或 20+）。包管理器为 npm（与仓库锁文件策略一致即可）。

## 与后端的联调说明

统一响应、鉴权、登录 `id`、试卷题目 JSON 等约定见仓库根目录 **[../docs/api.md](../docs/api.md)**。

## 生产部署注意

`npm run build` 后的静态资源需由 Nginx 等托管；**必须**将浏览器的 `/api` 请求反向代理到真实后端地址，或改为构建时可注入的 `baseURL`，否则前端无法访问接口。
