# 菜谱系统免费部署指南

## 方案一：Render（推荐，一键部署）

### 1. 准备工作
- GitHub 账号
- 将代码推送到 GitHub 仓库

### 2. 部署步骤

#### 后端 + 数据库
1. 访问 https://dashboard.render.com/
2. 点击 "New" → "Blueprint"
3. 连接您的 GitHub 仓库
4. Render 会自动读取 `render.yaml` 配置
5. 点击 "Apply" 部署

部署完成后会获得：
- 后端 API 地址：`https://caipu-backend-xxxxx.onrender.com`
- PostgreSQL 数据库（免费）

#### 前端（后台管理）
1. 访问 https://vercel.com/
2. 导入 GitHub 仓库中的 `admin-frontend` 目录
3. 环境变量设置：
   - `VITE_API_BASE`: `https://your-backend-url.onrender.com/api`
4. 部署

#### 前端（小程序 H5）
1. 在 Vercel 再创建一个项目
2. 导入 `mini-app` 目录
3. 修改 `src/utils/request.ts` 中的 `BASE_URL` 为后端地址
4. 部署

---

## 方案二：Railway（数据库更稳定）

### 后端部署
1. 访问 https://railway.app/
2. 新建项目 → Deploy from GitHub repo
3. 添加 MySQL 数据库服务
4. 设置环境变量：
   - `SPRING_PROFILES_ACTIVE=prod`
   - `DATABASE_URL=mysql://...`
   - `DB_USER=...`
   - `DB_PASS=...`

### 前端部署
同方案一，使用 Vercel

---

## 方案三：腾讯云/阿里云（国内访问快）

### 免费资源
- 腾讯云：轻量应用服务器新用户免费试用 1 个月
- 阿里云：ECS 新用户免费试用 3 个月

### 部署步骤
1. 购买免费云服务器（1核2G即可）
2. 安装 Docker
3. 上传代码，运行：
   ```bash
   docker build -t caipu-backend .
   docker run -d -p 8080:8080 \
     -e DATABASE_URL=... \
     -e DB_USER=... \
     -e DB_PASS=... \
     caipu-backend
   ```

---

## 部署后配置

### 1. 数据库初始化
部署完成后，需要导入初始数据：
```bash
# 连接数据库后执行
mysql -u username -p database_name < backend/src/main/resources/sql/init.sql
```

### 2. 跨域配置
后端已配置允许所有跨域，如需限制，修改 `WebConfig.java`：
```java
.allowedOriginPatterns("https://your-frontend-domain.com")
```

### 3. 文件上传
Render 免费版有磁盘限制，建议：
- 使用 Cloudinary 等免费图床
- 或使用 AWS S3 免费额度

---

## 访问地址示例

部署完成后，您将拥有：
- 后台管理：`https://caipu-admin.vercel.app`
- 小程序 H5：`https://caipu-mini.vercel.app`
- 后端 API：`https://caipu-backend.onrender.com`

---

## 注意事项

1. **Render 免费版**：服务会在 15 分钟无访问后休眠，首次访问需等待 30 秒唤醒
2. **Vercel 免费版**： unlimited 带宽，适合前端部署
3. **数据库**：Render PostgreSQL 免费版 90 天后会暂停，需手动重启

建议生产环境使用付费方案或国内云服务。
