# Foundry Boot, **Keel 龙骨**（英文 **Keel**）

> 基于 **Spring Boot 4 + Spring Security 7 + Vue 3 / Element Plus** 的企业级后台管理脚手架，单 JAR 部署、开箱即用、MIT 开源。

| 项 | 值 |
|---|---|
| 坐标 | `com.foundry:foundry-boot:1.0.0` |
| 运行环境 | JDK 25+ / Maven 3.6+ / MySQL 8.0+（单机无需 Redis） |
| 前端 | Vue 3.5.48 + Element Plus 2.14.10（UMD 本地化，无需 Node 构建） |
| 许可 | [MIT License](LICENSE)，版权归 `moren781`（2026），详见 [NOTICE](NOTICE) |
| 仓库 | https://github.com/moren781/foundry-boot |

## 1. 系统简介

Foundry Boot 是一套面向二次开发的**单租户后台管理脚手架**，仅保留后台管理端，不内置 CMS / Portal。内置用户、角色、部门、菜单、字典、参数、通知公告、登录与操作日志、在线会话、服务/缓存/连接池监控等基础能力，提供细粒度权限控制、五级数据范围隔离与中英文国际化。

项目按多模块组织，依赖关系为 `foundry-app → foundry-manage → foundry-core`：

```
foundry-boot (父 POM)
├── foundry-core      核心底座：通用工具、Spring Security、AOP、i18n、缓存抽象、系统 domain/mapper/service
├── foundry-manage    后台管理：21 个 Controller、60 个 Thymeleaf 页面壳、Vue 3 前端资源
└── foundry-app       唯一启动入口：启动类、全局配置、Flyway 迁移脚本、单元测试
```

前端资源随 `foundry-manage` 打包进可执行 JAR，运行时不依赖 Node 或独立前端服务：

```
foundry-manage/src/main/resources/
├── templates/                    60 个 Vue 挂载壳 + include.html（上下文/权限/CSRF 注入）
└── static/
    ├── vendor/                   vue.global.prod.js、element-plus/index.full.min.js、index.css
    ├── vue/
    │   ├── foundry-core.js       fetch + CSRF、权限、i18n、Element Plus 中文语言包、配置驱动 CRUD 组件
    │   ├── foundry.css           布局与浅蓝/深蓝双主题
    │   ├── i18n-dict.js          682 条 Vue 页面中英词条
    │   └── pages/                configs.js / treeCrud.js / modals.js / shell.js / extra.js
    └── foundry/js/admin-i18n.js  历史 DOM 翻译层（已停用，仅保留词典源）
```

## 系统截图

| 登录页（验证码 + 中文） | 登录页（英文） |
|---|---|
| ![登录页](docs/screenshots/login.png) | ![英文登录页](docs/screenshots/login-en.png) |

| 首页仪表盘（浅色科技风） | 首页仪表盘（深色主题） |
|---|---|
| ![首页仪表盘](docs/screenshots/dashboard.png) | ![深色仪表盘](docs/screenshots/dashboard-dark.png) |

| 部门无限级树形管理 | 用户管理（导入 / 导出 / 角色授权） |
|---|---|
| ![部门树形管理](docs/screenshots/dept-tree.png) | ![用户管理](docs/screenshots/user-management.png) |

| 新增用户（部门树 + 角色多选） | 角色菜单权限授权 |
|---|---|
| ![新增用户](docs/screenshots/user-create.png) | ![角色菜单权限](docs/screenshots/role-menu-auth.png) |

| 标签右键菜单（关闭其他 / 关闭全部） | 用户分配角色（批量弹窗） |
|---|---|
| ![标签右键菜单](docs/screenshots/tabs-contextmenu.png) | ![分配角色](docs/screenshots/user-role-modal.png) |

| 角色分配用户（批量弹窗，已分配用户默认在右侧） | 角色数据权限（五级范围 + 自定义部门树） |
|---|---|
| ![分配用户](docs/screenshots/role-user-modal.png) | ![数据权限](docs/screenshots/data-scope-modal.png) |

| 登录页配置（中英文双语） | 操作日志详情（只读） |
|---|---|
| ![登录页配置](docs/screenshots/login-page-config.png) | ![操作日志详情](docs/screenshots/operlog-detail.png) |

## 2. 技术选型

| 层次 | 技术 |
|------|------|
| 核心框架 | Spring Boot 4.2.1（Spring Framework 7.1.1 / Tomcat 11 / Java 25） |
| 并发模型 | JDK 25 虚拟线程（`spring.threads.virtual.enabled=true`） |
| 安全框架 | Spring Security 7.2.1（Session + RememberMe + CSRF + `@PreAuthorize`） |
| 页面宿主 | Thymeleaf 3.1.7（仅页面片段与服务端上下文注入） |
| 前端 UI | Vue 3.5.48 + Element Plus 2.14.10（浏览器 UMD 版本地化，单 JAR 部署） |
| 持久层 | MyBatis 3.5.19（`mybatis-spring-boot-starter` 4.1.0）+ PageHelper 6.1.1（`pagehelper-spring-boot-starter` 4.1.1） |
| 连接池 | Druid 1.2.28（`druid-spring-boot-4-starter`） |
| 数据库 | MySQL 8.0+；Flyway 自动迁移 |
| 缓存 | Caffeine 3.3.1（单机）；Redis（多实例模式按需启用） |
| JSON / 对象映射 | Jackson 3.1.9（`tools.jackson`，GMT+8 统一时区）/ Lombok 1.18.48 |
| 可观测性 | Spring Boot Actuator、Logstash JSON 日志、`X-Request-Id` / `traceId` MDC |

## 3. 内置功能

1. 用户管理：账号维护、新增/编辑时分配部门与角色、Excel 导入/导出、导入模板下载、密码重置、**分配角色弹窗（批量勾选角色，回显当前已授权）**、个人信息与头像
2. 部门管理：无限级树形表格（新增下级、展开全部 / 折叠全部）、Excel 导入/导出、上级部门树选择，支撑数据权限
3. 菜单管理：无限级树形表格（新增下级、展开全部 / 折叠全部）、上级菜单树选择、操作权限与按钮权限标识配置，支持菜单多语言
4. 角色管理：新增/编辑时勾选无限级菜单权限树、**分配用户弹窗（穿梭框批量增删，已分配用户默认显示在右侧，与用户管理分配角色双向同步）**、**数据权限弹窗（五级数据范围 + 自定义部门树勾选）**
5. 字典管理：字典类型与字典数据维护
6. 参数管理：系统动态参数配置
7. 通知公告：公告发布与已读状态跟踪
8. 登录页配置：11 项文案的中英文双语编辑、恢复默认与在线预览
9. 操作日志 / 登录日志：只读审计（操作日志支持查看详情，界面不提供删除与清空）
10. 在线用户：活跃会话监控与强制下线
11. 服务监控、缓存监控、连接池监控：CPU / 内存 / 磁盘 / JVM、缓存与 Druid 状态

## 4. 快速开始

### 环境要求

- JDK 25+、Maven 3.6+、MySQL 8.0+
- 单机模式**无需 Redis**；多实例模式需 Redis 7+

### 配置与初始化

数据库口令通过环境变量注入，不写入配置文件。生产环境务必设置 `DB_PASSWORD`、`DRUID_PASSWORD`、`DRUID_ALLOW` 与固定 `FOUNDRY_REMEMBER_ME_KEY`，并开启 `FOUNDRY_REQUIRE_REMEMBER_ME_KEY=true` 实现启动 fail-fast；完整清单见 `.env.example`。

```bash
export DB_URL="jdbc:mysql://localhost:3306/foundry-boot?useUnicode=true&characterEncoding=utf8&zeroDateTimeBehavior=convertToNull&useSSL=false&serverTimezone=GMT%2B8&allowPublicKeyRetrieval=true"
export DB_USER=root
export DB_PASSWORD=your_strong_password

mysql -uroot -p -e "CREATE DATABASE \`foundry-boot\` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;"
mysql -uroot -p foundry-boot < sql/foundry_boot_schema.sql
mysql -uroot -p foundry-boot < sql/foundry_boot_data.sql
```

也可不手工执行脚本：应用启动时 Flyway 自动执行 `V1__init.sql`（15 张系统表与基础数据）、`V2__bcrypt_password.sql`（密码列扩容至 `varchar(100)`）与 `V3__dept_import_permission.sql`（部门导入/导出权限）；已有库配置 `baseline-on-migrate=true`、`baseline-version=1` 时仅补跑 V2、V3。手动脚本位于 `sql/`，其中 `sql/foundry_boot_schema_drop.sql` 仅用于开发环境重置，**切勿在生产执行**。

### 构建与启动

```bash
mvn clean verify                 # 构建并运行 8 个单元测试
java -jar foundry-app/target/foundry-app.jar
```

或在 IDEA 中运行 `com.foundry.FoundryApplication`。默认账号：`admin / 123456`（首次登录自动升级为 BCrypt，生产请立即修改）。

| 方式 | 入口 |
|------|------|
| 可执行 JAR | `java -jar foundry-app/target/foundry-app.jar` |
| Linux 脚本 | `./foundry.sh {start\|stop\|restart\|status}`（默认启动同目录 `foundry-app.jar`，预置 G1GC / 2G 堆 / OOM 退出） |
| Windows 脚本 | `foundry.bat` |
| Docker Compose | `./install.sh init` 或 `docker compose up -d --build`（`Dockerfile` 非 root 运行 + `/actuator/health` HEALTHCHECK） |

## 5. 前端架构（Vue 3 + Element Plus）

页面仍由 Thymeleaf 提供 URL 路由与服务端上下文，UI 完全由 Vue 3 + Element Plus 渲染，**不做前后分离**：

- `BaseController.@ModelAttribute` 为所有视图统一注入 `vuePermissions`、`vueRoles`、`vueLoginName`、`vueIsAdmin`、`vueLang`、`csrfToken`；`include.html` 将其输出为 `window.__FOUNDRY_CTX__`，并提供 `<meta name="csrf-token">`。
- `Foundry.mount(pageKey, props)` 创建 Vue 应用并注册 Element Plus；`Foundry.api()` 统一携带 `X-CSRF-Token`、解析 `{code,msg,data}` 与 `{total,rows}`、处理 `AjaxResult` 错误提示。
- `Foundry.createCrud(config)` 以配置驱动生成搜索栏、表格、分页、工具栏、新增/编辑/查看弹窗、Excel 导入/导出与权限按钮；支持 `tree-select`（无限级上级选择）、`multi-select`（角色多选）、`tree-check`（菜单权限树勾选）。11 个 CRUD 模块配置集中在 `static/vue/pages/configs.js`。
- `Foundry.createTreeCrud(config)` 基于 CRUD 生成器扩展无限级树形表格，内置「新增下级」「展开全部 / 折叠全部」，用于部门与菜单管理（`static/vue/pages/treeCrud.js`）。
- `shell.js` 负责登录、注册、后台外壳（侧栏菜单 + 顶栏 + 多标签页 iframe）、锁屏、皮肤、错误页与监控/配置页；多标签栏支持**右键点击任意标签**或点击右侧「⋯」菜单执行「关闭其他」（仅保留当前/右键标签）与「关闭全部」（回到首页）；`extra.js` 负责树形结构、授权、数据权限、重置密码与详情查看。
- Element Plus 中文语言包在 `Foundry.mount()` 注入，确认框、分页、下拉占位符在中文模式下显示中文；英文模式使用默认英文语言包。
- `pages/modals.js` 提供通用授权弹窗组件并注册到 `Foundry.modals`，`createCrud` 通过 `modal: 'userRole'` / `modal: 'roleUser'` 在行操作中直接打开；用户管理分配角色与角色管理分配用户共用 `sys_user_role`，且写入后即时清理授权缓存。
- 服务端 `@PreAuthorize` / `@DataScope` 仍是唯一安全边界；前端按钮显隐仅作体验优化。
- 新增页面：在 `pages/` 增加配置或组件，在对应 `templates/**/*.html` 中写 `<div id="app"></div>` 与 `Foundry.mount('pageKey', props)` 即可。

### 页面加载性能

后台采用「侧栏 + 多标签 iframe」隔离各业务页面，首版每次点击菜单都会重新下载约 2 MB 未压缩静态资源（Spring Security 默认向所有响应输出 `Cache-Control: no-store`），导致菜单打开明显卡顿。当前优化：

- **gzip 压缩**：`server.compression.enabled=true`，覆盖 `text/javascript`、`text/css`、`text/html`、`application/json` 等，静态资源传输体积下降约 70%。
- **版本化长缓存**：`include.html` 中全部静态脚本/样式带 `?v=20261231`，配合 `spring.web.resources.cache.period` 返回 `Cache-Control: max-age=31536000`；发布新版本时同步递增 `?v=` 即可。
- **动态响应禁缓存**：`SecurityConfig` 通过 `HeaderWriter` 单独为 `/manage/**` 及 `/druid/index.html`、`/druid/login.html` 写入 `Cache-Control: no-store`，避免用户/权限数据或旧的免登录 Druid 页面被浏览器缓存。
- 实测菜单点击由 **约 4.3 秒降至 0.8～1.0 秒**（首次冷加载约 1.6 秒，缓存命中后约 0.8 秒）。

### 登录页与启动加速

- **轻量登录/注册页**：`pages/auth.js` 仅依赖 Vue 3（约 250 KB 未压缩，约 80 KB gzip），不加载 Element Plus 的 1.1 MB JS 与 357 KB CSS；`include.html` 通过 `light=true` 跳过重型资源，并预加载 Vue 与首张验证码图片。
- **验证码预热**：`SysCaptchaController` 在应用就绪时同步预热 AWT 字体与 ImageIO JPEG 编码器，首张验证码由 **约 1.4 秒降至 0.1～0.3 秒**。
- **启动与编译**：Druid `initialSize` 默认 1、`minIdle` 5（可通过 `DRUID_INITIAL_SIZE` / `DRUID_MIN_IDLE` 调整）；`foundry.sh` / `foundry.bat` 采用自适应堆比例并支持 `FOUNDRY_JVM_OPTS`、`FOUNDRY_FAST_START=true`（C1 快速启动，仅本地开发）。日常迭代推荐增量执行 `mvn verify`（不 `clean`）或 `mvn -DskipTests package`，全量验证再执行 `mvn clean verify`。

## 6. 安全机制与配置项

| 加固项 | 实现 | 配置项 |
|--------|------|--------|
| 认证与会话 | Spring Security Session，Cookie `HttpOnly` + `SameSite=Lax`，登录后 `changeSessionId` 防会话固定 | `foundry.security.*` / `server.servlet.session.*` |
| 密码哈希 | BCrypt 存储；存量 MD5 首次登录成功后自动升级写回 | 自动生效（`V2` 扩容至 100 字符） |
| 方法级权限 | `@PreAuthorize("@ss.hasPermi('...')")`，管理员 `*:*:*` 通配 | 后端注解 |
| 数据权限 | `@DataScope` + AOP，表别名/字段白名单校验 | 后端注解 |
| CSRF | POST 校验 `X-CSRF-Token`（登录/注册除外，退出为 POST） | `csrf.enabled` / `csrf.whites` |
| 登录限流 | 账号失败 5 次锁定 10 分钟 + 单 IP 窗口限流 | `user.password.maxRetryCount` / `foundry.security.login-max-attempts-per-ip` |
| 验证码 | 数学/字符验证码，登录与注册接口校验 | `foundry.security.captcha-enabled`（`FOUNDRY_CAPTCHA_ENABLED`） |
| RememberMe | `TokenBasedRememberMeServices`，生产必须设固定密钥 | `FOUNDRY_REMEMBER_ME_KEY` / `FOUNDRY_REQUIRE_REMEMBER_ME_KEY` |
| XSS / 异常外泄 | 后台写入参数清洗；未知异常统一提示、堆栈仅写日志 | `xss.*` / `foundry.security.expose-exception-detail` |
| 安全响应头 | `X-Content-Type-Options`、`X-Frame-Options`、`Referrer-Policy`、`Permissions-Policy`、可选 HSTS | `FOUNDRY_HSTS_ENABLED` |
| Druid 监控台 | 默认仅 `127.0.0.1` 访问，独立账号口令（默认 `druid / 123456`，可在 `application-druid.yml` 或环境变量修改），禁用多语句执行 | `DRUID_ALLOW` / `DRUID_USERNAME` / `DRUID_PASSWORD` / `DRUID_STAT_VIEW_ENABLED` |
| 优雅停机 | 应用关闭时由 `ShutdownManager` 清理资源 | 内置 |

核心配置项（`application.yml` 的 `foundry.security`）：

| 配置项 | 说明 | 默认值 |
|--------|------|--------|
| `foundry.cluster.mode` | `single`（默认，无需 Redis）/ `cluster`（多实例，需 Redis） | `single` |
| `foundry.security.login-url` / `unauthorized-url` / `index-url` | 登录、无权限、首页地址 | `/manage/login` / `/manage/unauth` / `/manage/index` |
| `foundry.security.captcha-enabled` / `captcha-type` | 验证码开关与类型（`math` / `char`） | `true` / `math` |
| `foundry.security.remember-me-enabled` / `remember-me-key` / `remember-me-validity-days` | 记住我开关、签名密钥、有效期（天） | `true` / 空 / `30` |
| `foundry.security.max-session` | 同用户最大会话数，`1` 为单设备登录 | `-1` |
| `foundry.security.require-remember-me-key` | 生产强制检查固定密钥，缺失则启动失败 | `false` |
| `foundry.security.login-max-attempts-per-ip` | 单 IP 10 分钟最大登录失败次数 | `30` |
| `foundry.security.hsts-enabled` | HTTPS 环境开启 HSTS | `false` |

## 7. 部署模式：单机默认 / 多实例开关

通过 `foundry.cluster.mode` 与 `application-cluster.yml` 支持双模式，**默认单实例启动完全不连接 Redis**：

| 能力 | `single`（默认） | `cluster`（多实例） |
|------|------------------|---------------------|
| 会话存储 | 容器 HttpSession（内存） | Spring Session Redis（`foundry:session:*`） |
| 在线用户 / 并发会话 / 强退 | `SessionRegistryImpl` + `LocalOnlineUserProvider` | `SpringSessionBackedSessionRegistry` + `RedisOnlineUserProvider`（跨节点可见与强退） |
| 字典/参数/权限/重试计数/IP 限流 | `CaffeineCacheStore` | `RedisCacheStore`（`foundry:cache:*` 共享） |
| 文件上传 | 本地磁盘 `${FOUNDRY_UPLOAD_PATH}` | 需挂载共享卷（NFS / 云盘）或对接对象存储 |
| 外部依赖 | 仅 MySQL | MySQL + Redis |

单机模式通过 `spring.autoconfigure.exclude` 排除 Redis / Session Redis 自动配置类，业务侧以 `@ConditionalOnProperty(foundry.cluster.mode)` 选择本地实现；`docker-compose.yml` 中 Redis 位于 `profiles: [cluster]`，单机 `docker compose up -d` 不会拉起 Redis。

**切换为多实例**：
1. 启动 Redis（如 `docker compose --profile cluster up -d redis`）；
2. 每个实例同时激活 `cluster` profile 并设置 `FOUNDRY_CLUSTER_MODE=cluster`：
   ```bash
   FOUNDRY_CLUSTER_MODE=cluster REDIS_HOST=... REDIS_PORT=6379 \
     java -jar foundry-app.jar --spring.profiles.active=druid,cluster --foundry.cluster.mode=cluster
   ```
3. 所有实例指向同一 MySQL 与 Redis，`FOUNDRY_UPLOAD_PATH` 指向共享存储；
4. 负载均衡需透传 `X-Forwarded-For` 以便 IP 限流准确（会话已共享，无需强制会话保持）。

> 注意：`cluster` profile 与 `FOUNDRY_CLUSTER_MODE` 需保持一致，避免仅开启其中之一造成自动配置与业务实现不匹配。

## 8. 数据库迁移、日志与性能

- **Flyway**：`V1__init.sql`（完整表结构与基础数据）、`V2__bcrypt_password.sql`（密码列扩容）、`V3__dept_import_permission.sql`（部门导入/导出菜单权限），启动自动执行；生产如需手工管控迁移，可追加启动参数 `--spring.flyway.enabled=false`。
- **结构化日志**：`logback-spring.xml` 输出 JSON（含 `traceId`），写入 `${FOUNDRY_LOG_PATH:-./logs}/foundry-app.log` 并按天滚动；`TraceIdFilter` 写入 MDC 与响应头 `X-Request-Id`。
- **健康检查**：Actuator 暴露 `/actuator/health`、`/actuator/info`、`/actuator/metrics`（`show-details: never`）。
- **性能配置**：Tomcat `max-connections=10000`、`accept-count=1000`；Druid `maxActive=100`、`initialSize=5`、`minIdle=10`；虚拟线程开启；Docker JVM 采用 G1GC 与容器百分比堆（70%）、`ExitOnOutOfMemoryError`。

## 9. 多语言（国际化）

系统内置中英文双语（默认中文）：

- **识别优先级**：`?lang=zh|en` → Session/Cookie（`foundry_lang`）→ `Accept-Language` → 网关国家地区请求头 → 服务器默认 Locale → `zh`。
- **切换入口**：登录页与首页顶栏的语言下拉框；切换后写入 Session 与 Cookie。
- **翻译来源**：
  - 服务端校验/异常消息：`foundry-core/src/main/resources/i18n/messages.properties` 与 `messages_en.properties`。
  - 前端页面文案：Vue 页面中文文案统一通过 `Foundry.t()` 查 `static/vue/i18n-dict.js`（682 条中英词条）翻译；顶栏标签页、面包屑、菜单搜索、按钮与表格列在英文模式下同步显示英文，避免中英混杂。
  - 菜单名称：`sys_menu_i18n` 表按当前语言替换，未配置时回退中文。
  - 登录/注册页品牌文案：`sys_config` 的 `login.*.zh` / `login.*.en` 参数，可在「系统管理 → 登录页配置」的双语表格中分别编辑中文与英文文案并即时保存。

新增语言（如 `ja`）：在 `application.yml` 的 `foundry.i18n.locales` 追加一项、新增 `messages_ja.properties`、补充 `static/vue/i18n-dict.js` 词条、按需在 `sys_menu_i18n` 录入菜单翻译；无需改动表结构或 Java 代码。当前仅保留后台管理国际化，不含 CMS 多语言与多币种。

## 10. 数据权限

`@DataScope` 注解结合 AOP 切面实现五级数据范围：全部、自定义、本部门、本部门及以下、仅本人。超级管理员不受限制；表别名与字段名有正则白名单校验，防止 SQL 拼接注入。

## 11. 脚手架复用清单

基于本脚手架创建新项目时，按以下清单替换即可，无需调整代码结构：

| 位置 | 说明 |
|------|------|
| 根 `pom.xml` 与各子模块 `pom.xml` | `artifactId` / `name` / `description` / `<licenses>` / `<developers>` / `<scm>` / `parent` 坐标 |
| Java 包名 | 当前为 `com.foundry`，可按需重命名 |
| `application.yml` | `foundry.name`、`foundry.version`、`foundry.profile` |
| `banner.txt` | 启动 Banner 文案 |
| `application-druid.yml` | 数据库库名（默认 `foundry-boot`） |
| `sql/foundry_boot_schema.sql`、`sql/foundry_boot_data.sql` | 库表与初始化数据 |
| 登录页配置 | 「系统管理 → 登录页配置」维护 `login.title`、`login.brand`、`login.welcome`、`login.slogan`、`login.formTitle`、`login.username`、`login.password`、`login.captcha`、`login.remember`、`login.button`、`login.capabilities`（各含 `.en` 英文键） |
| `static/favicon.ico`、`static/img/profile.jpg` | 浏览器图标与默认头像 |
| `LICENSE` / `NOTICE` / `README.md` / `pom.xml` | 更换版权主体时需四处同步修改 |

## 12. 测试与验证

```bash
mvn clean verify
```

内置 6 个测试类、8 个单元测试，覆盖密码 MD5→BCrypt 平滑升级、权限通配、数据权限白名单、缓存存储、登录限流、LoginUser、JSON 日期与时区一致性。CI 可在流水线中直接执行 `mvn -B clean verify`。

已完成单机无 Redis 端到端回归：

- 后端：`mvn clean verify` 8/8 单元测试通过，Flyway V1→V3 迁移成功，健康检查 UP，零 Redis / ERROR 日志。
- 前端：35/35 Vue 模板编译通过；17 个侧栏菜单逐项点击无 JS 异常；用户新增/重复账号校验/删除、用户与部门 Excel 导入（含模板下载、updateSupport 与格式校验）、角色菜单权限树（64 节点）、部门/菜单无限级树形折叠展开、登录页配置中英文保存与恢复、英文模式标签与首页文案全部实测通过。
- 授权双向一致：用户管理「分配角色」弹窗批量勾选后，角色管理「分配用户」弹窗右侧立即显示已分配用户；批量添加/移除与「授权未变更」边界均通过。
- 视觉：浅色/暗色主题顶栏、侧栏、标签栏与仪表盘配色统一，Element Plus 中文语言包生效，17 个页面路由无 `el.select.placeholder` / `&nbsp;` 残留，表格撑满卡片。
- 性能：静态资源 gzip + 版本化长缓存，动态 `/manage/**` 保持 `no-store`，菜单点击耗时由 4.3s 降至 0.8～1.0s。

## 13. 环境变量速查

| 变量 | 默认值 | 说明 |
|------|--------|------|
| `SERVER_PORT` | `8080` | HTTP 端口 |
| `FOUNDRY_CLUSTER_MODE` | `single` | 部署模式：`single` / `cluster` |
| `FOUNDRY_UPLOAD_PATH` / `FOUNDRY_LOG_PATH` | `./uploadPath` / `./logs` | 上传与日志根目录 |
| `DB_URL` / `DB_USER` / `DB_PASSWORD` | 见 `application-druid.yml` | 数据库连接（生产必设强口令） |
| `DRUID_ALLOW` / `DRUID_USERNAME` / `DRUID_PASSWORD` | `127.0.0.1` / `druid` / `123456` | Druid 监控台白名单与登录凭据（可在 `application-druid.yml` 修改） |
| `FOUNDRY_REMEMBER_ME_KEY` | 空 | RememberMe 固定签名密钥（生产必设） |
| `FOUNDRY_REQUIRE_REMEMBER_ME_KEY` | `false` | 生产启动强制检查密钥 |
| `FOUNDRY_MAX_SESSION` | `-1` | 同用户最大会话数 |
| `FOUNDRY_LOGIN_MAX_ATTEMPTS` | `30` | 单 IP 10 分钟登录失败上限 |
| `FOUNDRY_CAPTCHA_ENABLED` | `true` | 验证码开关 |
| `FOUNDRY_HSTS_ENABLED` | `false` | HTTPS 环境 HSTS 开关 |
| `SERVER_COMPRESSION_ENABLED` | `true` | Tomcat gzip 压缩开关 |
| `STATIC_CACHE_SECONDS` | `31536000` | 带 `?v=` 版本号的静态资源缓存时长（秒） |
| `DRUID_INITIAL_SIZE` / `DRUID_MIN_IDLE` | `1` / `5` | Druid 初始与最小连接数（降低启动建连耗时） |
| `FOUNDRY_FAST_START` / `FOUNDRY_JVM_OPTS` | `false` / 空 | 启动脚本本地快速启动开关与自定义 JVM 参数 |
| `THYMELEAF_CACHE` | `true` | 模板缓存（开发可设 `false`） |
| `REDIS_HOST` / `REDIS_PORT` / `REDIS_PASSWORD` / `REDIS_DATABASE` | `localhost` / `6379` / 空 / `0` | 仅 `cluster` 模式使用 |

## 14. 许可

本项目采用 [MIT License](LICENSE) 开源，版权归 `moren781`（2026）所有；完整的归属说明、项目来源与第三方组件许可清单见 [NOTICE](NOTICE)。

- **授权范围**：可自由使用、复制、修改、合并、发布、分发、再授权及商业销售（包括闭源商业产品），无需支付许可费用。
- **分发义务**：分发本软件或其实质性部分（含修改后版本）时，须保留 `LICENSE` 中的版权声明与 MIT 许可正文，建议一并保留 `NOTICE`。
- **免责声明**：软件按「现状」提供，不附带任何明示或暗示担保；作者或版权持有人不承担由此产生的索赔与损害责任。
- **贡献许可**：向本项目提交的源码、文档、Issue 与 Pull Request，默认以相同 MIT 许可授权给项目及公众，除非另有书面声明。
- **商标与名称**：MIT 许可不授予使用项目名称、标识或作者姓名进行背书与宣传的权利。

项目来源：基于原 foundry 后台体系演进改造，当前采用 Spring Boot4、Spring Security 7 与 Vue 3 + Element Plus；Spring Boot、Spring Security、MyBatis、Druid、Caffeine、Vue 3、Element Plus、Thymeleaf、Flyway 等第三方依赖各自遵循原始许可（多为 Apache-2.0 / MIT），本项目 MIT 许可不覆盖第三方组件，详见 `NOTICE` 及各依赖随附许可。
