<div align="center">

# ScheduleCopilot

**AI 智能日程管理助手 · AI-Powered Smart Schedule Assistant**

[![Java](https://img.shields.io/badge/Java-17-blue)](https://adoptium.net/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.2.5-green)](https://spring.io/projects/spring-boot)
[![Vue 3](https://img.shields.io/badge/Vue-3.4-4FC08D)](https://vuejs.org/)
[![MySQL](https://img.shields.io/badge/MySQL-8.0-orange)](https://www.mysql.com/)
[![License](https://img.shields.io/badge/License-MIT-yellow)](LICENSE)

</div>

---

## 一、项目介绍

### 开发背景与目的

## 开发背景
在日常学习、工作与生活中，个人日程规划是高频需求，但传统记事工具存在明显短板：
1. 纯手动记录效率低：需要手动逐条填写待办事项、拆分时间节点，繁杂规划耗费大量时间；
2. 视图单一，数据无统计：多数记事本仅支持简单列表，缺少日历可视化、任务完成度统计，无法直观复盘时间分配；
3. 缺少智能辅助：无法根据自然语言需求自动生成合理日程安排，不具备智能规划能力。

同时，当下大语言模型技术成熟，能够解析人类自然语言、自动拆分任务、分配合理时段，刚好可以解决人工规划繁琐的痛点。基于此，我开发了一套前后端分离的轻量化AI日程管理系统 ScheduleCopilot，将大模型对话能力与传统日程管理工具结合，兼顾智能生成、多视图管理、数据统计三大核心需求。

## 开发目的
1. **解决个人日程规划痛点**
依托大模型对话功能，输入碎片化需求即可自动生成结构化日程，省去手动编排时间的流程；同时提供列表、日历双视图，搭配数据仪表盘直观查看任务完成情况，优化时间管理体验。
2. **技术实践学习**
以真实业务场景完成前后端分离全流程开发，实践前端可视化页面搭建、后端大模型接口转发、数据库持久化存储、接口统一封装等技术，完整落地AI应用开发流程，沉淀可复用的项目模板。
3. **轻量化本地部署，降低使用门槛**
项目无需依赖线上云服务，本地启动前后端即可完整运行，数据本地存储，无需担心隐私日程数据上传第三方平台；代码已完成隐私脱敏，开源后其他开发者可快速替换自有API密钥进行二次使用、二次开发。
4. **开源分享交流**
整理干净无冗余提交记录的完整工程，开源供在校学生、开发人员参考学习，支持他人提交建议与代码优化，共同完善AI日程类工具的功能设计。

### 整体功能概述

| 功能模块 | 描述 |
|---------|------|
| AI 智能对话 | 自然语言交互，AI 自动解析意图并执行日程 CRUD |
| 日历视图 | 月历展示，每日日程标签 + 详情时间线弹窗 |
| 日程列表 | 表格视图，支持搜索、筛选、排序、批量操作 |
| 数据仪表盘 | 完成率、类型分布、周趋势、热力图、AI 采纳率统计 |
| 通知系统 | 当日提醒、逾期告警、冲突检测、AI 建议推送 |
| 用户系统 | 注册/登录、Token 认证、资料编辑 |

---

## 二、项目目录结构

```
ScheduleCopilot/
│
├── backend/                              # 后端 Spring Boot 服务
│   ├── pom.xml                           # Maven 项目配置与依赖声明
│   └── src/main/
│       ├── java/com/schedule/assistant/
│       │   ├── AiScheduleAssistantApplication.java  # 应用启动入口
│       │   ├── common/                   # 统一响应结果封装 Result.java
│       │   ├── config/                   # 安全配置、Token 服务、MyBatis 自动填充
│       │   ├── controller/               # REST 控制器层（4 个 API 控制器）
│       │   ├── dto/                      # 数据传输对象（请求/响应 DTO）
│       │   ├── entity/                   # 数据实体（5 个数据库表映射）
│       │   ├── exception/               # 业务异常 + 全局异常处理器
│       │   ├── mapper/                   # MyBatis-Plus 数据访问层（5 个 Mapper）
│       │   └── service/                  # 业务逻辑层（7 个 Service）
│       └── resources/
│           ├── application.yml           # 主配置文件
│           └── db/                       # SQL 初始化脚本
│
├── frontend/                             # 前端 Vue 3 项目
│   ├── index.html                        # HTML 入口
│   ├── package.json                      # 前端依赖声明
│   ├── vite.config.ts                    # Vite 构建配置（含 API 代理）
│   ├── tsconfig.json                     # TypeScript 编译配置
│   └── src/
│       ├── main.ts                       # Vue 应用入口
│       ├── App.vue                       # 根组件
│       ├── api/                          # 后端 API 封装（auth / event / notification）
│       ├── components/                   # 公共组件（NotificationPopover 通知弹窗）
│       ├── router/                       # 路由配置与登录守卫
│       ├── stores/                       # Pinia 状态管理（user / event / notification）
│       ├── types/                        # TypeScript 类型定义
│       ├── utils/                        # Axios 请求封装（拦截器 + 错误处理）
│       └── views/                        # 页面视图组件（8 个 Vue 文件）
│
├── db/
│   └── init.sql                          # 数据库完整初始化脚本（5 张表 + 示例数据）
│
├── screenshots/                          # 系统效果演示截图（4 张）
│   ├── dashboard.png                     # 数据仪表盘 - 统计概览与可视化图表
│   ├── schedule-list.png                 # 日程列表 - 表格管理与批量操作
│   ├── calendar.png                      # 日历视图 - 月历展示与日程详情
│   └── ai-chat.png                       # AI 对话 - 自然语言交互生成日程
│
├── .gitignore                            # Git 忽略规则配置
└── README.md                             # 项目说明文档（本文件）
```

---

## 三、技术栈

| 层级 | 技术 | 版本 | 用途说明 |
|------|------|------|----------|
| **后端框架** | Spring Boot | 3.2.5 | RESTful API 服务，自动配置与依赖管理 |
| **后端安全** | Spring Security | 6.x | CORS 配置、CSRF 禁用、无状态会话管理 |
| **后端认证** | JWT (jjwt) | 0.12.5 | 用户 Token 签发与验证，无状态认证方案 |
| **后端加密** | BCryptPasswordEncoder | Spring Security 内置 | 用户密码哈希加密存储 |
| **数据访问** | MyBatis-Plus | 3.5.7 | 动态条件查询、分页、逻辑删除、自动填充 |
| **数据访问** | JPA (Hibernate) | 6.4 | 实体自动建表（ddl-auto: update） |
| **数据库** | MySQL | 8.0 | 关系型数据库，持久化用户与日程数据 |
| **缓存** | Redis + Lettuce | 7.3 | 可选会话缓存或热点数据缓存 |
| **AI 接口** | 通义千问 Qwen-Turbo | Dashscope API | 自然语言解析与日程意图识别 |
| **前端框架** | Vue 3 + TypeScript | 3.4 | 组合式 API + 类型安全的组件化开发 |
| **前端构建** | Vite | 5.2 | 快速开发服务器与生产构建 |
| **UI 组件库** | Element Plus | 2.7 | 桌面级 UI 组件（表格、表单、日历、对话框） |
| **数据可视化** | ECharts | 5.5 | 饼图、折线图、热力图仪表盘展示 |
| **状态管理** | Pinia | 2.1 | 用户、日程、通知三模块状态管理 |
| **HTTP 客户端** | Axios | 1.7 | 请求拦截（自动带 Token）、响应拦截（统一错误处理） |
| **日期处理** | dayjs | 1.11 | 日历视图日期格式化与计算 |
| **项目构建** | Maven | 3.x | 后端依赖管理与构建打包 |

---

## 四、系统效果预览

### 4.1 数据仪表盘

![数据仪表盘](./screenshots/dashboard.png)

仪表盘是用户登录后的首页，提供全局数据概览。页面顶部为四个统计卡片，分别展示总日程数、已完成数、完成率百分比和逾期事件数，每个卡片配有渐变色图标。中部左侧为日程类型分布饼图，按 meeting（会议）、task（任务）、personal（个人）、work（工作）、reminder（提醒）、ai_suggested（AI 建议）六类分组统计，鼠标悬停显示具体数值和占比。中部右侧为每周完成趋势折线图，横轴为 ISO 标准工作周（如 2026-W28），双线对比"总事件数"与"已完成数"，帮助用户掌握节奏。底部为时间热力图，横轴为小时段（如 09:00-10:00），纵轴为周一至周日，色块深浅代表该时段的事件密集程度，蓝色越深越繁忙。右上角显示 AI 建议采纳率百分比，辅助评估 AI 推荐的有效性。

### 4.2 日程列表管理

![日程列表](./screenshots/schedule-list.png)

日程列表页面以表格形式展示所有事件，支持多维度的数据筛选和操作。顶部搜索栏包含关键字输入（模糊匹配标题和描述）、类型下拉选择、优先级下拉选择和日期范围选择器，四个条件可组合筛选。搜索栏右侧为"新建日程"按钮，点击弹出抽屉式表单。表格每行展示标题、类型标签（彩色 Tag）、日期时间、优先级标签（低/中/高/紧急）和完成状态开关（Switch 组件），支持直接点击切换完成状态。表格支持单行编辑（铅笔图标按钮）、删除（垃圾桶图标按钮）和快捷完成（绿色勾按钮）。多选复选框配合顶部批量操作栏，可一键标记多条事件为已完成。表格支持按日期或优先级排序，底部分页器支持每页 10/20/50 条切换。

### 4.3 日历视图

![日历视图](./screenshots/calendar.png)

日历页面左侧为 Element Plus Calendar 组件渲染的月历视图，顶部自定义工具栏包含"上个月"/"今天"/"下个月"三个按钮和当前月份标题，右侧跳转到日程列表的新建页面。每个日期格内按时间顺序显示当天前两条日程标签（溢出显示 +N 余量提示），标签颜色随事件类型自动变化。点击任意日期弹出右侧详情面板，以时间线组件按时间顺序展示当日全部事件的标题、描述和类型标签。点击日期格会同时触发对话框弹窗，展示当日完整日程详情，包含优先级标签。月份切换时自动拉取当月数据，支持通过 URL 参数 `?eventId=` 定位并高亮特定事件。

### 4.4 AI 智能对话

![AI对话](./screenshots/ai-chat.png)

AI 对话页面是系统的核心交互界面。页面主区域为对话消息列表，左侧浮动 AI 头像（渐变色圆形），右侧浮动用户头像（蓝色），消息气泡区分用户（蓝色底色白色文字）和 AI（白色底色深色文字）。对话区支持骨架屏加载动画。输入框上方提供四个快捷操作标签，点击自动填充并发送。底部文本域支持 Enter 快捷发送、Shift+Enter 换行。输入内容后，后端调用通义千问 API 解析用户意图（支持 CREATE / UPDATE / DELETE / QUERY / ASK 五种操作），自动执行对应的日程数据库操作。AI 回复格式化展示日程建议信息（标题、日期、时间、理由、效率评分），下方提供"采纳"和"重新生成"两个操作按钮。采纳后自动将建议日程写入数据库并刷新日历。时间冲突时 AI 会主动告警并提供备选时间段建议。

---

## 五、本地部署教程

### 5.1 前置环境准备

安装以下软件并确认版本：

```bash
# 检查 Java 版本（需 17+）
java -version

# 检查 Node.js 版本（需 18+）
node -v

# 检查 npm 版本
npm -v

# 检查 MySQL 版本（需 8.0）
mysql --version

# 检查 Maven 版本（可选）
mvn -v
```

### 5.2 数据库初始化

```bash
# 第一步：创建数据库
mysql -u root -p -e "CREATE DATABASE IF NOT EXISTS schedule_db DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;"

# 第二步：导入表结构与示例数据
mysql -u root -p schedule_db < db/init.sql

# 验证：确认 5 张表创建成功
mysql -u root -p -e "USE schedule_db; SHOW TABLES;"
```

执行后数据库将包含以下 5 张表：

| 表名 | 作用 |
|------|------|
| `sys_user` | 系统用户（含示例账户 admin） |
| `schedule_event` | 日程事件（含 3 条示例日程） |
| `ai_analysis_record` | AI 分析记录 |
| `chat_history` | 用户对话历史 |
| `user_preferences` | 用户偏好设置 |

### 5.3 后端启动

```bash
# 进入后端目录
cd backend

# 编译并启动（自动下载依赖、编译源码、启动内嵌 Tomcat）
mvn spring-boot:run

# 启动成功后终端显示类似输出：
# Tomcat started on port(s): 8080 (http)
# Started AiScheduleAssistantApplication in X.XXX seconds
```

后端服务默认运行在 `http://localhost:8080`，所有 API 路径以 `/api/` 开头。Vite 前端开发服务器已配置代理，将 `/api` 请求转发到后端 8080 端口，开发者无需手动配置跨域。

### 5.4 前端启动

```bash
# 进入前端目录
cd frontend

# 安装项目依赖（首次运行执行）
npm install

# 启动 Vite 开发服务器（支持热更新）
npm run dev

# 启动成功后终端显示：
# VITE v5.X.XX  ready in XXX ms
# ➜  Local:   http://localhost:5173/
```

在浏览器中打开 `http://localhost:5173/` 即可访问。默认演示账号：

- 用户名：`admin`
- 密码：`123456`

### 5.5 环境变量配置说明

项目部署前编辑 `backend/src/main/resources/application.yml`，将以下配置项替换为你的个人凭证：

```yaml
# ====================  数据库配置  ====================
spring:
  datasource:
    # 数据库连接地址（默认本地 3306 端口）
    url: jdbc:mysql://localhost:3306/schedule_db?useUnicode=true&characterEncoding=utf-8&serverTimezone=Asia/Shanghai&useSSL=false&allowPublicKeyRetrieval=true
    # 数据库用户名，替换为你的 MySQL 用户名
    username: DB_USER
    # 数据库密码，替换为你的 MySQL 登录密码
    password: ${DB_PASSWORD:DB_PWD}

# ====================  JWT 密钥配置  ====================
jwt:
  # JWT 签名密钥（Base64 编码，建议使用 256 位 / 32 字节密钥）
  # 生成命令：echo -n "your-32-byte-secret-key-here" | base64
  secret: ${JWT_SECRET:JWT_SECRET_PLACEHOLDER}
  # Token 过期时间（毫秒），默认 24 小时
  expiration: 86400000

# ====================  通义千问 API 配置  ====================
qwen:
  # 通义千问 API Key
  # 获取方式：登录阿里云百炼平台 https://bailian.console.aliyun.com/
  # 进入"API-KEY 管理"页面创建并复制
  api-key: ${QWEN_API_KEY:QWEN_API_KEY_PLACEHOLDER}
  # 模型名称（默认 qwen-turbo）
  model: qwen-turbo
  # API 接口地址（无需修改）
  url: https://dashscope.aliyuncs.com/api/v1/services/aigc/text-generation/generation
```

你也可以通过设置系统环境变量来覆盖这些值（优先级高于配置文件中的占位符）：

```bash
# Windows PowerShell
$env:DB_PASSWORD="你的数据库密码"
$env:JWT_SECRET="你的Base64编码密钥"
$env:QWEN_API_KEY="你的通义千问APIKey"

# macOS / Linux
export DB_PASSWORD="你的数据库密码"
export JWT_SECRET="你的Base64编码密钥"
export QWEN_API_KEY="你的通义千问APIKey"
```

配置验证：启动后端后访问 `http://localhost:8080/api/auth/login`，如果返回 `{"code":200}` 则数据库连接正常。在 AI 对话页面发送一条消息，如果收到 AI 正常回复则 API Key 配置正确。

---

## 六、核心功能亮点

### 6.1 AI 对话智能生成日程

接入通义千问大模型，用户使用自然语言与 AI 助手交流即可完成日程管理，无需手动填写表单。AI 能够识别的指令类型：

- **创建日程**："下周三下午 3 点安排团队会议，需要 1 小时"
- **查询日程**："查看我今天的日程安排"
- **修改日程**："把明天下午的会议改到 3 点"
- **删除日程**："删除后天上午 10 点的会议"
- **智能问答**：信息不足时主动追问用户获取更多细节

AI 在创建和修改日程前会自动检测时间冲突，若检测到重叠时段，会返回冲突事件详情并推荐前后 3 天内的空闲时段作为备选。每次对话结果自动保存到历史记录，方便回溯。

### 6.2 双视图管理：日历 + 列表

**日历视图**：以月度日历为载体，每日格内显示前两条事件标签（超量显示 +N 余量）。点击日期触发右侧详情面板，按时间线展示当日全部事件。支持上/下月切换与一键跳回今日。

**列表视图**：以 Element Plus 表格组件为载体，支持多维筛选（关键字、类型、优先级、日期范围）、排序（日期、优先级）和批量操作。每行显示完整字段，状态切换使用 Switch 组件提供即时反馈。

两种视图数据同步，在任意视图操作后切换页面数据实时更新。

### 6.3 数据仪表盘统计

仪表盘整合 ECharts 可视化图表库，提供四维数据分析：

| 图表 | 类型 | 解读方式 |
|------|------|----------|
| 类型分布饼图 | 环形饼图 | 各类日程占比，悬停显示数值与百分比 |
| 每周趋势折线图 | 双线折线图 | 总事件数 vs 已完成数，对比掌握节奏 |
| 时间段热力图 | 色块矩阵 | 横轴小时段 × 纵轴星期，颜色深浅代表忙碌度 |
| 完成率卡片 | 数字卡片 | 顶部概览，含总事件、已完成、完成率、逾期数 |

AI 采纳率百分比同步展示在看板右上角，反映 AI 推荐被用户采纳的比例。

### 6.4 通知系统

系统内置四类实时通知，通过顶部铃铛图标弹窗展示：

| 通知类型 | 触发条件 | 交互行为 |
|----------|----------|----------|
| 日程提醒 | 当前日期有待办日程 | 点击跳转日历视图并定位到该事件 |
| 逾期告警 | 事件日期已过且未完成 | 显示逾期天数，点击定位查看 |
| 冲突告警 | 当日存在时间重叠事件 | 列出冲突双方事件名称，点击跳转列表 |
| AI 建议 | AI 最近有分析记录 | 展示输入摘要，点击跳转 AI 对话页 |

通知按未读/已读排序，支持全部标记已读和单条删除。

### 6.5 前后端分离架构

前端 Vue 3 + Vite 独立部署运行，通过 Axios 与后端 REST API 通信。Vite 开发服务器配置 `/api` 路径代理，将请求自动转发到后端 8080 端口，开发期无需配置跨域。后端 Spring Boot 提供标准 RESTful 接口，统一使用 `Result<T>` 类封装响应（code + message + data + timestamp），前端拦截器统一处理认证失效（401 跳转登录页）和服务端错误（弹窗提示）。

### 6.6 用户认证与会话管理

系统使用用户名 + 密码注册登录，密码经 BCrypt 加密存储。登录成功后后端签发 UUID Token，前端存入 localStorage 并在每次请求的 Authorization 请求头中携带。路由守卫拦截未登录请求跳转到登录页，保留原始路径用于登录后回跳。Token 在服务端以内存 Map 维护，支持主动登出失效。

---

## 七、隐私安全提醒

### 密钥替换规范

本项目已对所有敏感信息完成脱敏清洗，**代码中不存在任何真实的 API 密钥、数据库密码或 Token 密钥**。部署前请严格按以下步骤操作：

**第一步：替换数据库账号密码**

```yaml
spring:
  datasource:
    username: 你的MySQL用户名    # 不要使用默认的 root，建议创建专用数据库用户
    password: 你的数据库密码      # 不要使用弱口令，建议 16 位以上随机密码
```

**第二步：生成并替换 JWT 密钥**

```bash
# 生成 256 位 Base64 编码密钥（Linux / macOS）
echo -n "your-32-byte-secret-string" | base64

# 替换 application.yml 中的占位符
# secret: JWT_SECRET_PLACEHOLDER → secret: 你生成的Base64字符串
```

**第三步：替换通义千问 API Key**

1. 登录阿里云百炼平台：https://bailian.console.aliyun.com/
2. 进入"API-KEY 管理" → 创建 API Key
3. 将生成的 Key 替换 `application.yml` 中的占位符

### 禁止提交真实凭证

**请务必遵守以下规则，避免隐私泄露：**

- `.gitignore` 已配置排除 `application-local.yml`、`application-*.yml`、`.env`、`.env.local`、`*.log`、`logs/`、`.idea/` 等敏感文件路径
- 从仓库克隆后编辑配置时，**不要直接修改 `application.yml` 中的占位符**，而是在同目录下创建 `application-local.yml` 覆盖配置，或在环境变量中设置
- 检查 `git status` 确保没有意外将含真实凭证的文件加入暂存区
- 示例数据库脚本中的示例密码（admin/123456）仅限本地开发测试使用，生产环境部署前必须修改

### 默认测试账户说明

数据库初始化脚本中包含一个默认测试账户：

| 用户名 | 密码 | 权限 |
|--------|------|------|
| `admin` | `123456` | 管理员（所有功能可用） |
| `test` | `123456` | 测试账户（所有功能可用） |

**生产环境部署前请务必执行以下操作：**

1. 登录系统后进入个人中心修改默认密码
2. 或手动执行 SQL：`UPDATE sys_user SET password = '新密码的BCrypt哈希' WHERE username = 'admin';`
3. 删除测试用户：`DELETE FROM sys_user WHERE username = 'test';`

---

## 八、开源说明

本项目基于 MIT 协议开源，仅供学习交流与技术参考。你可以自由使用、修改和分发本代码，但需保留原始版权声明。


---

<div align="center">

**ScheduleCopilot** · Made with Hoy


</div>