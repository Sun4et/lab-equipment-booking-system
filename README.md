# 实验室设备预约与管理系统

> Java 程序设计课程设计项目  
> 后端：Spring Boot 4.2.1 + MyBatis + MySQL + JWT（自定义过滤器认证鉴权）  
> 前端：Vue 3 + Vite + Element Plus + Pinia + Vue Router + Axios + ECharts

## 1. 项目简介

本系统面向高校实验室，提供设备在线预约、分级审批、使用归还、设备与用户管理、公告发布和数据统计等功能，解决实验室设备预约依赖线下登记、信息不透明、审批流程难追踪等问题。

系统包含三种角色：

| 角色 | 主要权限 |
| --- | --- |
| 学生 `STUDENT` | 浏览/搜索设备、查看时段余量、提交预约、取消预约、归还设备、查看公告、维护个人资料 |
| 教师 `TEACHER` | 学生全部权限 + 审批学生提交的预约（教师本人预约由管理员审批） |
| 管理员 `ADMIN` | 用户管理、实验室管理、设备分类、设备管理、预约审批（可审批全部角色）、公告管理、数据看板 |

### 核心业务规则

1. 学生预约需教师或管理员审批；教师预约需管理员审批；管理员提交的预约自动通过；任何人不能审批自己的预约。
2. 预约按“设备 + 时间段 + 数量”占用库存，使用 `SELECT ... FOR UPDATE` 锁定设备行，避免并发超卖。
3. 设备状态为 `AVAILABLE` 才能预约，`MAINTENANCE`（维护中）与 `DISABLED`（停用）不可预约。
4. 待审批预约可取消；已通过预约需在开始时间之前取消；已通过预约可归还，归还后状态变为 `COMPLETED` 并释放库存。
5. 设备总数不能小于当前有效预约数量；有业务数据的用户、设备、分类、实验室不允许直接删除。

## 2. 默认账号

密码均为 `123456`（数据库中使用 BCrypt 加密保存）。

| 角色 | 用户名 | 姓名 |
| --- | --- | --- |
| 管理员 | `admin` | 系统管理员 |
| 教师 | `teacher` | 张明远 |
| 学生 | `student` | 王小雨 |

另有 `teacher2`、`student2`（密码同为 `123456`）以及停用状态演示账号 `student3`。

## 3. 环境要求

- JDK 17 及以上（项目 `pom.xml` 中 `java.version=17`；IDEA 中请将 Project SDK 设为 JDK 17 或更高版本，Language level 设为 17；本机实际使用 JDK 21 构建与测试）
- Maven 3.9+
- MySQL 8.x，默认连接 `localhost:3306`，账号 `root`，密码 `123456`
- Node.js 20+（仅前端开发/重新构建时需要；仓库已包含构建后的静态资源）

## 4. 快速启动

### 4.1 初始化数据库

使用 Navicat、DataGrip 或 MySQL 命令行执行：

```bash
mysql -uroot -p123456 < sql/lab_equipment_booking.sql
```

脚本会自动创建数据库 `lab_equipment_booking`、全部数据表以及演示数据。重复执行脚本可重置演示数据。

> 也可以用项目启动参数覆盖数据库配置：设置环境变量 `DB_URL`、`DB_USERNAME`、`DB_PASSWORD`；JWT 密钥可用 `JWT_SECRET` 覆盖，生产环境请务必更换默认密钥。

### 4.2 启动后端（已包含前端构建产物）

在项目根目录执行：

```bash
mvn clean package
java -jar target/lab-equipment-booking-system-0.0.1-SNAPSHOT.jar
```

或者使用 Maven 插件：

```bash
mvn spring-boot:run
```

启动后访问：<http://localhost:8080>

登录页采用统一的用户名、密码登录入口，不显示默认密码，也不提供演示账号快捷登录区域。

### 4.3 前端开发模式（可选）

```bash
cd frontend
npm install
npm run dev
```

访问 <http://localhost:5173>，Vite 会将 `/api` 代理到 `http://localhost:8080`。

重新构建前端并集成到 Spring Boot：

```bash
cd frontend
npm run build
# 将 frontend/dist 下全部文件复制到 src/main/resources/static
```

Windows PowerShell 示例：

```powershell
Remove-Item -Recurse -Force ..\src\main\resources\static
Copy-Item -Recurse dist ..\src\main\resources\static
```

### 4.4 运行测试

```bash
mvn test
```

- `JwtUtilTest`：JWT 生成、解析与签名校验单元测试
- `ApprovalServiceTest`：审批权限、驳回理由校验单元测试
- `BookingServiceIntegrationTest`：基于真实 MySQL 的预约余量与库存释放集成测试（事务回滚，不污染演示数据）
- `LabEquipmentBookingSystemApplicationTests`：Spring Boot 上下文加载测试

> 集成测试依赖已初始化的 `lab_equipment_booking` 数据库。

## 5. 项目结构

```text
lab-equipment-booking-system
├─ frontend/                         Vue 3 前端工程
│  ├─ src/
│  │  ├─ api/                        接口封装
│  │  ├─ components/                 AuthShell、BookingDialog、StatCard 等
│  │  ├─ layout/MainLayout.vue       侧边栏 + 顶栏布局
│  │  ├─ router/index.js             路由与角色守卫
│  │  ├─ stores/auth.js              Pinia 登录状态
│  │  ├─ utils/                      请求拦截、格式化
│  │  └─ views/                      登录/注册/看板/预约/审批/管理页面
│  └─ vite.config.js
├─ sql/lab_equipment_booking.sql     建库建表与演示数据
├─ src/main/java/com/example/labequipmentbookingsystem/
│  ├─ common/                        统一响应、分页、异常处理、常量
│  ├─ config/                        CORS、BCrypt Bean
│  ├─ controller/                    REST 接口
│  ├─ dto/                           请求对象与分页查询对象
│  ├─ entity/                        数据库实体
│  ├─ mapper/                        MyBatis Mapper 接口
│  ├─ security/                      JWT 工具 + 认证过滤器 + 鉴权过滤器
│  ├─ service/                       业务逻辑
│  └─ vo/                            返回给前端的视图对象
├─ src/main/resources/
│  ├─ application.yml                数据源、MyBatis、JWT 配置
│  ├─ mapper/*.xml                   MyBatis 动态 SQL
│  └─ static/                        前端构建产物（由 Spring Boot 托管）
└─ src/test/java/                    JUnit 单元/集成测试
```

## 6. 认证与鉴权设计

系统没有引入完整的 Spring Security 过滤链，而是使用两个自定义 Servlet 过滤器（`@Order` 控制顺序）：

1. `JwtAuthenticationFilter`（Order=1，认证）
   - 放行 `/api/auth/login`、`/api/auth/register` 和非 `/api/**` 静态资源；
   - 从 `Authorization: Bearer <token>` 解析 JWT；
   - 使用 JJWT 0.11.5 验证签名、签发者与过期时间；
   - 根据 `uid` 查询数据库用户并校验启用状态，将当前用户写入 `ThreadLocal`；
   - 失败时返回统一 JSON：`{"code":401,"message":"...","data":null}`。

2. `RoleAuthorizationFilter`（Order=2，鉴权）
   - `/api/admin/**` 仅允许 `ADMIN`；
   - `/api/approvals/**` 仅允许 `TEACHER` 或 `ADMIN`；
   - 其余已认证接口登录用户均可访问；
   - 越权时返回 HTTP 403 与统一 JSON。

JWT 使用 HS256 签名，有效期默认 24 小时，Claims 包含 `iss`、`sub`（用户名）、`uid`、`role`、`iat`、`exp`。密码使用 BCrypt 加密。

## 7. 主要接口

所有接口前缀为 `/api`，除登录/注册外均需请求头 `Authorization: Bearer <token>`。

| 模块 | 方法与路径 | 说明 |
| --- | --- | --- |
| 认证 | `POST /auth/login`、`POST /auth/register`、`GET /auth/me` | 登录、学生注册、当前用户 |
| 个人中心 | `GET/PUT /profile`、`PUT /profile/password` | 资料维护与改密 |
| 设备 | `GET /equipment`、`GET /equipment/{id}/availability` | 分页查询、时段余量 |
| 预约 | `POST /bookings`、`GET /bookings/my`、`PUT /bookings/{id}/cancel`、`PUT /bookings/{id}/return` | 提交、我的预约、取消、归还 |
| 审批 | `GET /approvals/bookings`、`PUT /approvals/bookings/{id}` | 教师/管理员审批 |
| 公告 | `GET /announcements`、`GET /announcements/{id}` | 已发布公告 |
| 公共字典 | `GET /categories`、`GET /labs` | 分类、实验室列表 |
| 管理端 | `/admin/users/**`、`/admin/categories/**`、`/admin/labs/**`、`/admin/equipment/**`、`/admin/announcements/**`、`/admin/stats/overview` | 仅管理员 |

## 8. 数据库表

| 表 | 说明 |
| --- | --- |
| `sys_user` | 用户（角色、状态、学号/工号、院系、联系方式） |
| `equipment_category` | 设备分类 |
| `laboratory` | 实验室 |
| `equipment` | 设备（分类、实验室、总库存、状态） |
| `equipment_booking` | 预约记录（时间、数量、状态、审批信息、归还时间） |
| `announcement` | 公告（草稿/已发布） |

预约状态：`PENDING` 待审批、`APPROVED` 已通过、`REJECTED` 已驳回、`CANCELLED` 已取消、`COMPLETED` 已归还。  
设备状态：`AVAILABLE` 可预约、`MAINTENANCE` 维护中、`DISABLED` 停用。

## 9. 说明

- 本项目为课程设计演示项目，默认 JWT 密钥与数据库密码仅用于本地运行；部署到公网前请通过环境变量替换。
- 前端采用 Hash 路由（`/#/dashboard`），因此无需额外配置 Nginx `try_files`，Spring Boot 直接托管静态资源即可。
- 打包后的可执行 JAR 已包含前端页面，启动后直接访问 `http://localhost:8080` 即可演示完整系统。
