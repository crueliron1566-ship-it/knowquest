# Knowquest 问答平台

## 项目概述

Knowquest 是一个基于 RESTful 架构设计的问答服务平台，提供知识资源的发布、检索、链接和反馈功能。本项目采用 Jersey 框架实现资源服务，支持通过 HTTP 接口进行资源操作。

---

## 服务场景设计

### 1. 服务资源搜集与整理

Knowquest 平台主要处理以下类型的知识资源：

- **问题（Question）**：用户提出的各种问题
- **答案（Answer）**：对问题的回答内容
- **用户（User）**：平台注册用户
- **标签（Tag）**：用于分类和检索的关键词
- **评论（Comment）**：对答案的评论和讨论
- **投票（Vote）**：用户对答案的评分

### 2. 规划数据资源

#### 核心资源模型

| 资源类型 | 描述 | 主要属性 |
|---------|------|---------|
| Question | 问题资源 | id, title, content, author, createdAt, tags, status |
| Answer | 答案资源 | id, questionId, content, author, createdAt, votes, isAccepted |
| User | 用户资源 | id, username, email, reputation, createdAt |
| Tag | 标签资源 | id, name, description, questionCount |
| Comment | 评论资源 | id, targetType, targetId, content, author, createdAt |
| Vote | 投票资源 | id, targetType, targetId, userId, value, createdAt |

### 3. 设计资源 URI

采用 RESTful 风格的 URI 设计：

```
# 问题资源
GET    /api/questions              # 获取问题列表
POST   /api/questions              # 创建新问题
GET    /api/questions/{id}         # 获取特定问题
PUT    /api/questions/{id}         # 更新问题
DELETE /api/questions/{id}         # 删除问题
GET    /api/questions/{id}/answers # 获取问题的所有答案

# 答案资源
GET    /api/answers                # 获取答案列表
POST   /api/answers                # 创建新答案
GET    /api/answers/{id}           # 获取特定答案
PUT    /api/answers/{id}           # 更新答案
DELETE /api/answers/{id}           # 删除答案

# 用户资源
GET    /api/users                  # 获取用户列表
POST   /api/users                  # 创建新用户
GET    /api/users/{id}             # 获取特定用户
GET    /api/users/{id}/questions   # 获取用户提出的问题
GET    /api/users/{id}/answers     # 获取用户提供的答案

# 标签资源
GET    /api/tags                   # 获取标签列表
POST   /api/tags                   # 创建新标签
GET    /api/tags/{id}              # 获取特定标签
GET    /api/tags/{name}/questions  # 获取带有特定标签的问题

# 投票资源
POST   /api/votes                  # 创建投票
GET    /api/votes/{targetType}/{targetId} # 获取目标的投票情况

# 评论资源
POST   /api/comments               # 创建评论
GET    /api/comments/{targetType}/{targetId} # 获取目标的评论
```

### 4. 设计资源表述

资源采用 JSON 格式进行表述：

#### 问题资源表述示例
```json
{
  "id": "q001",
  "title": "如何在 Java 中实现多线程？",
  "content": "我想了解 Java 中实现多线程的几种方式及其区别...",
  "author": {
    "id": "u001",
    "username": "java_learner",
    "reputation": 150
  },
  "createdAt": "2024-01-15T10:30:00Z",
  "tags": [
    {"id": "t001", "name": "java"},
    {"id": "t002", "name": "multithreading"}
  ],
  "status": "open",
  "answerCount": 3,
  "viewCount": 1250,
  "_links": {
    "self": "/api/questions/q001",
    "answers": "/api/questions/q001/answers",
    "author": "/api/users/u001"
  }
}
```

#### 答案资源表述示例
```json
{
  "id": "a001",
  "questionId": "q001",
  "content": "在 Java 中实现多线程主要有以下几种方式：\n1. 继承 Thread 类\n2. 实现 Runnable 接口\n3. 使用 Executor 框架...",
  "author": {
    "id": "u002",
    "username": "java_expert",
    "reputation": 2500
  },
  "createdAt": "2024-01-15T11:00:00Z",
  "votes": 15,
  "isAccepted": true,
  "_links": {
    "self": "/api/answers/a001",
    "question": "/api/questions/q001",
    "author": "/api/users/u002",
    "comments": "/api/comments/answer/a001"
  }
}
```

### 5. 设计资源接口

#### 问题服务接口
```java
public interface QuestionService {
    List<Question> getAllQuestions(int page, int size);
    Question getQuestionById(String id);
    Question createQuestion(Question question);
    Question updateQuestion(String id, Question question);
    void deleteQuestion(String id);
    List<Answer> getAnswersByQuestionId(String questionId);
}
```

#### 答案服务接口
```java
public interface AnswerService {
    List<Answer> getAllAnswers(int page, int size);
    Answer getAnswerById(String id);
    Answer createAnswer(Answer answer);
    Answer updateAnswer(String id, Answer answer);
    void deleteAnswer(String id);
    void acceptAnswer(String id);
}
```

#### 用户服务接口
```java
public interface UserService {
    List<User> getAllUsers(int page, int size);
    User getUserById(String id);
    User createUser(User user);
    User updateUser(String id, User user);
    List<Question> getUserQuestions(String userId);
    List<Answer> getUserAnswers(String userId);
}
```

### 6. 规划资源之间的链接

资源之间通过 HATEOAS 原则建立链接关系：

```
Question (1) ----<contains>---- (N) Answer
    |                              |
    |<askedBy>                     |<providedBy>
    v                              v
   User                          User
    |                              |
    |<tagged>                      |<voted>
    v                              v
   Tag                           Vote
    |
    |<commented>
    v
  Comment
```

### 7. 设计资源服务的反馈

服务响应包含适当的 HTTP 状态码和反馈信息：

| 状态码 | 含义 | 使用场景 |
|-------|------|---------|
| 200 OK | 成功 | GET、PUT 请求成功 |
| 201 Created | 已创建 | POST 请求成功创建资源 |
| 204 No Content | 无内容 | DELETE 请求成功 |
| 400 Bad Request | 错误请求 | 请求参数无效 |
| 404 Not Found | 未找到 | 请求的资源不存在 |
| 409 Conflict | 冲突 | 资源已存在或版本冲突 |
| 500 Internal Server Error | 服务器错误 | 服务器内部错误 |

响应体包含操作结果信息：
```json
{
  "success": true,
  "message": "操作成功",
  "data": { ... },
  "timestamp": "2024-01-15T10:30:00Z"
}
```

---

## 技术栈

- **后端框架**: Jersey (JAX-RS 实现)
- **服务器**: Grizzly HTTP 服务器
- **数据库**: H2 内存数据库 (可扩展为 MySQL/PostgreSQL)
- **JSON 处理**: Jackson
- **构建工具**: Maven
- **API 文档**: OpenAPI 3.0

---

## 项目结构

```
knowquest/
├── knowquest-server/          # 服务端代码
│   ├── src/main/java/com/knowquest/
│   │   ├── config/           # 配置类
│   │   ├── controller/       # REST 控制器
│   │   ├── model/            # 数据模型
│   │   ├── resource/         # 资源类
│   │   └── database/         # 数据库相关
│   └── src/main/resources/   # 配置文件
├── knowquest-client/          # 客户端代码
│   └── src/main/java/com/knowquest/client/
├── docs/                      # 文档
└── README.md                  # 项目说明
```

---

## 快速开始

### 前置要求

- JDK 11 或更高版本
- Maven 3.6+
- Postman (用于 API 测试)

### 构建项目

```bash
cd knowquest-server
mvn clean package
```

### 运行服务

```bash
cd knowquest-server
mvn exec:java -Dexec.mainClass="com.knowquest.config.KnowquestApplication"
```

服务将在 `http://localhost:8080` 启动。

### 使用 Postman 测试

导入 `docs/knowquest.postman_collection.json` 到 Postman，即可测试所有 API 端点。

### 运行客户端

```bash
cd knowquest-client
mvn exec:java -Dexec.mainClass="com.knowquest.client.KnowquestClient"
```

---

## API 文档

完整的 OpenAPI 规范文档见 `docs/openapi.yaml`。

在线查看可使用 Swagger UI 访问：`http://localhost:8080/api/swagger-ui`

---

## 数据库设计

### ER 图

```
+----------+       +----------+       +----------+
|  User    |       | Question |       |  Answer  |
+----------+       +----------+       +----------+
| id       |<------| authorId |       | questionId|----->| Question |
| username |       | id       |<------| id       |       +----------+
| email    |       | title    |       | authorId |----->| User     |
| reputation|      | content  |       | content  |
+----------+       | status   |       | votes    |
      ^            | createdAt|       | isAccepted|
      |            +----------+       +----------+
      |                  |                  |
      |                  |                  |
      v                  v                  v
+----------+       +----------+       +----------+
|  Vote    |       |   Tag    |       | Comment  |
+----------+       +----------+       +----------+
| id       |       | id       |       | id       |
| targetType|      | name     |       | targetType|
| targetId |       | description|     | targetId |
| userId   |----->| questionCount|   | content  |
| value    |       +----------+       | authorId |
+----------+            ^             | createdAt|
                      |               +----------+
                      |
               +-------------+
               | QuestionTag |
               +-------------+
               | questionId  |
               | tagId       |
               +-------------+
```

### SQL 建表语句

详见 `src/main/resources/schema.sql`

---

## 许可证

MIT License

---

## 联系方式

如有问题或建议，请提交 Issue 或联系开发团队。
