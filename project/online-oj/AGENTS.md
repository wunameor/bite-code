# AGENTS.md

`project/online-oj` 的工程规则。仓库通用规则见根 `AGENTS.md`，本文件补充本项目约定。

## 模块边界

- `oj-gateway`：WebFlux 网关，禁止引入 `spring-boot-starter-web`、Servlet、`oj-common-web`、阻塞式 Redis。
- `oj-modules/*`：Servlet 业务服务。
- `oj-common-core`：通用响应、异常、常量，无 Web 依赖。
- `oj-common-web`：Servlet 全局异常处理等，只给 MVC 服务用，网关不可引。
- `oj-common-security`：JWT、密码哈希、登录用户模型、身份枚举和配置属性，无 Servlet 依赖；网关以后做鉴权只能用这个模块，Redis 用响应式。
- `oj-common-security-web`：Servlet 拦截器、`TokenService`、`@RequireIdentity`、`LoginUserContext`，依赖 `oj-common-redis`，不得被网关或 WebFlux 服务引入。
- 公共模块自动配置写入 `META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports`。

## 安全认证约定

- 鉴权默认关闭：只有 import `oj-security.yaml` 且 `security.enabled=true` 的服务才注册 `TokenService`、`AuthInterceptor`，未配置的模块不拦截请求。
- `oj-security.yaml` 放 `jwt.secret`（HS256 至少 32 字符）、`jwt.expire-minutes`（默认 720）、`security.enabled`、`security.ignore.whites`。`jwt.secret` 只在 Nacos 本地配置，禁止进仓库或示例。
- JWT 只放 `user_key`、`user_id`、`user_name`、`identity` 等非敏感标识，不设 `exp`；登录有效期由 Redis `login_tokens:{userKey}` TTL 控制，请求通过拦截器时续期，删除该 key 即可强制下线。
- 管理员和普通用户共用 `TokenService`；接口用 `@RequireIdentity(UserIdentity.ADMIN/ORDINARY)` 标注所需身份，Controller 通过 `LoginUserContext` 获取当前用户，拦截器 `afterCompletion` 清理 ThreadLocal。
- 未登录、令牌无效或身份不符统一返回 HTTP 200 + `{"code":3001,"msg":"..."}`。
- 密码仅存 BCrypt 哈希，使用 `BCryptUtils`；登录请求参数用 `@RequestBody` + `@Valid`。
- 阶段范围：`oj-system` 已启用管理员登录和拦截；`oj-friend`、`oj-judge`、`oj-job` 仅引入依赖，未启用鉴权；`oj-gateway` 尚未做鉴权。

## 后续待补充：用户/角色/权限

- 当前只区分 `UserIdentity.ORDINARY` 和 `UserIdentity.ADMIN`，不实现角色和权限，先不改现有 `@RequireIdentity` 逻辑。
- 全部功能完成后再补 RBAC：用户、角色、权限及关联关系存 MySQL，登录时加载到 `LoginUser` 并缓存 Redis；接口用 `@RequirePermission` + 权限常量，拦截器统一校验；权限变更后清理或刷新相关登录态。
- 权限编码优先用常量集中管理，避免在注解和数据库里散落重复字符串；是否增加“接口路径 → 权限”的动态映射，到时再定。

## Nacos 配置

- 本地 Nacos 3.0.3，命名空间 `biteoj`，分组 `DEFAULT_GROUP`，配置格式 YAML。
- `application.yml` 用 `spring.config.import` 导入，禁止使用 `bootstrap.yml`。后导入的优先，顺序固定：
  `oj-common.yaml` → `oj-datasource.yaml` → `oj-redis.yaml` → `oj-security.yaml` → `oj-{service}.yaml`。
- `refreshEnabled`：普通可热更新配置 `true`；`oj-datasource.yaml`、`oj-redis.yaml` 不热更新，必须 `false`。
- 新增共享配置时先确认哪些服务真正需要，避免放进 `oj-common.yaml`。
- 配置只存本地 Nacos 或部署环境 Nacos，密码、JWT 密钥不得提交。

## MySQL 与 Redis

- 本地数据库 `bitoj_dev`，表结构初始化脚本 `deploy/init.sql`（只放结构，不放真实账号密码或测试哈希）。
- 只有引入 JDBC 依赖的服务才 import `oj-datasource.yaml`；Mapper XML 放在 `src/main/resources` 与包名一致目录。
- Redis 公共封装 `oj-common-redis` 的 `OjRedisService` 仅用于 Servlet 服务；WebFlux/网关使用响应式 Redis。
- 业务缓存 key 约定 `oj:{服务}:{业务}:{id}`；登录态 key 固定 `login_tokens:{userKey}`。

## 环境隔离

- 本地开发使用命名空间 `biteoj`，测试/生产必须使用各自独立的 Nacos 命名空间和数据库，禁止共用本地账号、密码与 JWT 密钥。
- 各环境 dataId、group、导入结构保持一致，只替换连接信息和密钥；配置差异通过 Nacos 命名空间或环境变量控制，不写多份进仓库。
- 生产敏感配置放部署环境 Nacos 或 Secret 管理，仓库只保留占位符和说明。

## 构建、测试与编码

- Java 17、Spring Boot 3.5.16、Spring Cloud 2025.0.3、SCA 2025.0.0.0。
- 构建：`mvn -B -DskipTests clean install`。
- JUnit 5 单测：`mvn -B -pl oj-common/oj-common-security test-compile org.apache.maven.plugins:maven-surefire-plugin:3.5.4:test`；测试不要依赖真实 Redis/MySQL/Nacos。
- Windows 启动服务加 `-Dfile.encoding=UTF-8 -Dsun.jnu.encoding=UTF-8`。
- 源码与文档统一 UTF-8；修改含中文文件用 `write/edit`，避免 PowerShell 按 GBK 重写。
- 不提交 `target/`、日志、上传目录、IDE 配置、真实凭据；提交前跑构建和相关测试并检查 `git diff --check`。
