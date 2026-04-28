# Knowquest 前端使用说明

## 快速开始

### 1. 启动后端服务

首先确保后端服务正在运行：

```bash
cd /workspace/knowquest-server
mvn exec:java -Dexec.mainClass="com.knowquest.config.KnowquestApplication"
```

等待看到以下日志表示服务已启动：
```
Knowquest Server started at http://localhost:8080/
```

### 2. 启动前端服务

有多种方式可以启动前端：

#### 方式一：使用 Python 内置服务器（推荐）

```bash
cd /workspace/knowquest-frontend
python3 -m http.server 3000
```

然后在浏览器中访问：http://localhost:3000

#### 方式二：使用 Node.js http-server

```bash
# 安装 http-server（如果尚未安装）
npm install -g http-server

# 启动服务
cd /workspace/knowquest-frontend
http-server -p 3000
```

然后在浏览器中访问：http://localhost:3000

#### 方式三：直接在浏览器中打开

直接双击 `index.html` 文件在浏览器中打开（某些功能可能受限于浏览器的安全策略）

## 功能说明

### 首页
- 显示平台统计数据（问题数、答案数、用户数、标签数）
- 展示最新问题列表

### 问题列表
- 浏览所有问题
- 搜索问题（支持标题和内容搜索）
- 点击问题查看详情

### 提问
- 填写问题标题和详情
- 添加标签（逗号分隔多个标签）
- 设置作者名
- 发布新问题

### 问题详情
- 查看问题完整内容
- 查看所有答案
- 提交新答案
- 采纳最佳答案

### 用户管理
- 浏览所有用户
- 创建新用户

### 标签管理
- 浏览所有标签
- 查看标签相关问题
- 创建新标签

## API 端点

前端应用调用以下后端 API：

| 功能 | API 端点 | 方法 |
|------|---------|------|
| 获取问题列表 | `/api/questions` | GET |
| 获取问题详情 | `/api/questions/{id}` | GET |
| 创建问题 | `/api/questions` | POST |
| 获取问题答案 | `/api/questions/{id}/answers` | GET |
| 获取答案列表 | `/api/answers` | GET |
| 创建答案 | `/api/answers` | POST |
| 采纳答案 | `/api/answers/{id}/accept` | POST |
| 获取用户列表 | `/api/users` | GET |
| 创建用户 | `/api/users` | POST |
| 获取标签列表 | `/api/tags` | GET |
| 创建标签 | `/api/tags` | POST |

## 技术栈

- **HTML5** - 页面结构
- **CSS3** - 样式设计（渐变背景、卡片布局、响应式设计）
- **原生 JavaScript** - 交互逻辑和 API 调用
- **Fetch API** - HTTP 请求

## 注意事项

1. **CORS 配置**：后端已配置 CORS 允许跨域请求，确保后端服务正常运行
2. **API 地址**：默认 API 地址为 `http://localhost:8080/api`，如需修改请编辑 `app.js` 中的 `API_BASE_URL`
3. **数据持久化**：当前后端使用内存数据库，重启服务后数据会丢失
4. **浏览器兼容性**：推荐使用 Chrome、Firefox、Edge 等现代浏览器

## 故障排除

### 无法连接到后端
- 确认后端服务已启动并监听 8080 端口
- 检查浏览器控制台是否有 CORS 错误
- 确认防火墙未阻止 8080 端口

### 页面显示空白
- 打开浏览器开发者工具查看控制台错误
- 确认所有文件（index.html, styles.css, app.js）都在同一目录
- 检查文件路径是否正确

### API 请求失败
- 确认后端服务正常运行
- 检查 API 端点是否正确
- 查看网络请求的详细信息

## 项目结构

```
knowquest-frontend/
├── index.html      # 主页面
├── styles.css      # 样式文件
├── app.js          # 应用逻辑
└── README.md       # 说明文档
```
