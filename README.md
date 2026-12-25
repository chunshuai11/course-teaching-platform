# 课程智慧教学平台

基于 **Spring Boot 2.7 + MyBatis-Plus + MySQL 5.7 + Vue 3 + Element Plus + ECharts** 开发的课程智慧教学平台，包含管理员、教师、学生三种角色和九大功能模块：

| 模块 | 说明 |
|---|---|
| 用户管理 | 教师/学生登录、教师注册、批量导入学生建号、个人信息、修改密码、账号管理(禁用即时生效、重置密码默认123456)、管理员操作日志 |
| 课程管理 | 课程列表/搜索/删除、详情(大纲/教师/班级/历史记录)、富文本创建编辑、状态管理 |
| 班级管理 | 按年级分组展示、班级创建(年级/专业/班主任)、学生手动添加/移除、批量导入名单 |
| 作业管理 | 按课程/班级/状态筛选、布置作业(富文本+关联知识点)、学生提交、教师打分评语 |
| AI助教 | 多会话聊天、作业一键AI解析、知识点讲解、题目检索；支持本地规则引擎与DeepSeek大模型(可配置) |
| 题型题库 | 课程题型管理、题目增删改查、客观题选项录入、难度标记、批量操作、知识点关联 |
| 考试管理 | 组卷(选题库/题型/分值)、定时开考、在线答题倒计时、客观题自动判分、主观题批改、成绩分析图表 |
| 知识图谱 | 章节/知识点管理、ECharts力导向图谱、知识点与题目/作业/实验关联、搜索 |
| 实验评测 | 实验创建(模板代码+测试用例)、学生在线写Java代码、服务端编译运行判题、评测结果与提交记录 |

## 技术栈

- 后端：Java 8 / Spring Boot 2.7.18 / MyBatis-Plus 3.5 / MySQL 5.7 / JWT / BCrypt
- 前端：Vue 3 / Vite 5 / Element Plus / Pinia / Vue Router / Axios / ECharts / wangEditor
- 判题：JDK 内置 JavaCompiler 编译 + 独立进程运行(限时限内存)

## 目录结构

```
01-源代码/
├── backend/          # Spring Boot 后端
│   ├── src/main/java/com/tpt/
│   │   ├── common/   # 统一响应/异常/JWT/鉴权注解
│   │   ├── config/   # 拦截器/MyBatis配置/演示数据初始化
│   │   ├── controller/ entity/ mapper/ service/
│   └── src/main/resources/
│       ├── application.yml   # 数据库连接等配置
│       ├── schema.sql        # 建表脚本(自动执行)
│       └── static/           # 前端打包产物(单端口部署)
├── frontend/         # Vue3 前端
├── start-backend.bat
└── start-frontend.bat
02-数据库/
└── teaching_platform完整备份.sql   # 含演示数据的完整备份
03-文档/
└── ...               # 需求/设计/测试/用户手册等
```

## 运行方式

### 环境要求

- JDK 8（`C:\Program Files\Java\jdk1.8.0_121`，脚本中已写死，可自行修改）
- Maven 3.x（已配置阿里云镜像更佳）
- MySQL 5.7 服务已启动，root 密码 `12345678`（在 `backend/src/main/resources/application.yml` 中修改）
- Node.js 16+（仅前端开发模式需要）

### 方式一：一键启动脚本

1. **推荐：双击 `start-all.bat`** —— 自动先后打开后端、前端两个服务窗口，并自动打开浏览器 http://localhost:5173
2. 或分别双击 `start-backend.bat`（后端 8080）和 `start-frontend.bat`（前端 5173）
3. 首次启动后端会自动建库建表并写入演示数据；脚本会自动检测端口占用（已在运行时会提示并打开对应地址）

### 方式二：单端口部署（生产模式）

后端已内置前端打包产物，只需启动后端：

```bat
cd backend
mvn package -DskipTests
java -jar target/teaching-platform-1.0.0.jar
```

浏览器访问 http://localhost:8080 即可。

## 演示账号

| 角色 | 账号 | 密码 |
|---|---|---|
| 管理员 | admin | admin123 |
| 教师 | teacher1 / teacher2 | 123456 |
| 学生 | 2024010101 ~ 2024010110 等 | 123456 |

## AI助教大模型配置（可选）

默认使用内置规则引擎（无需联网、无需密钥）。如需接入 DeepSeek 等 OpenAI 兼容大模型，编辑
`backend/src/main/resources/application.yml` 中 `tpt.ai` 配置：

```yaml
tpt:
  ai:
    enabled: true
    base-url: https://api.deepseek.com
    api-key: "sk-你的密钥"   # 留空则使用规则引擎
    model: deepseek-chat
```

## 实验评测说明

- 学生代码要求包含 `public class Main`；
- 评测流程：写入临时目录 → javac 编译 → 独立进程运行(最多128M内存、时限默认5秒) → 输出与期望比对；
- 结果类型：PASS 全部通过 / FAIL 部分通过 / COMPILE_ERROR 编译错误 / 运行超时；
- 本评测适用于课程实践环境，生产环境建议接入容器化沙箱。
