# online-oj 在线判题系统

`online-oj` 位于 `bite-code` 仓库的 `project/online-oj` 目录下，是仓库内的一个子项目，不是独立仓库。

## 只检出本项目（稀疏检出）

仓库是学习合集，`online-oj` 只是其中一个子目录。只想拿到这个项目时，用稀疏检出（sparse-checkout）只拉取 `project/online-oj`，不下载其他目录。

全新克隆，只检出本项目：

```bash
git clone --sparse git@gitee.com:wunameor/bite-code.git
cd bite-code
git sparse-checkout set project/online-oj
```

GitHub 镜像：

```bash
git clone --sparse git@github.com:wunameor/bite-code.git
cd bite-code
git sparse-checkout set project/online-oj
```

已经有完整克隆时，切换为只保留本项目：

```bash
git sparse-checkout set project/online-oj
```

需要重新看到仓库的全部目录时：

```bash
git sparse-checkout disable
```

查看当前稀疏检出范围：

```bash
git sparse-checkout list
```

## Nacos 本地环境

Nacos Server 使用 `3.0.3`，外置 MySQL 存储。服务端版本必须和 SCA 2025.0.0.0 管理的 `nacos-client 3.0.3` 对齐，不能用课件里的 `2.2.3`。

| 项目 | 值 |
| --- | --- |
| 镜像 | `nacos/nacos-server:v3.0.3` |
| 数据库 | `bitoj_nacos_local` |
| 命名空间 | `biteoj` |
| 控制台 | `http://127.0.0.1:8080` |
| 端口 | `8848` / `9848` / `9849` / `8080` |

初始化数据库：

```powershell
docker cp deploy/nacos-mysql.sql oj-mysql:/tmp/nacos-mysql.sql
docker exec -it oj-mysql mysql -uroot -p
```

在 MySQL 中执行：

```sql
source /tmp/nacos-mysql.sql;
create user if not exists 'nacos'@'%' identified by 'nacos';
grant all privileges on bitoj_nacos_local.* to 'nacos'@'%';
flush privileges;
```

注意：`deploy/nacos-mysql.sql` 是 Nacos 3.0.3 的 schema，不要换成 2.x 的 `mysql-schema.sql`，两者的表结构不兼容。

启动 Nacos：

```powershell
$token = [Convert]::ToBase64String([Text.Encoding]::UTF8.GetBytes('nacos-local-dev-secret-key-0123456789'))
docker run -d --name oj-nacos -p 8848:8848 -p 9848:9848 -p 9849:9849 -p 8080:8080 -e MODE=standalone -e JVM_XMS=256m -e JVM_XMX=256m -e SPRING_DATASOURCE_PLATFORM=mysql -e MYSQL_SERVICE_HOST=host.docker.internal -e MYSQL_SERVICE_PORT=3306 -e MYSQL_SERVICE_DB_NAME=bitoj_nacos_local -e MYSQL_SERVICE_USER=nacos -e MYSQL_SERVICE_PASSWORD=nacos -e MYSQL_SERVICE_DB_PARAM="characterEncoding=utf8&connectTimeout=1000&socketTimeout=3000&autoReconnect=true&useUnicode=true&useSSL=false&serverTimezone=Asia/Shanghai&allowPublicKeyRetrieval=true" -e NACOS_AUTH_ENABLE=false -e NACOS_AUTH_CONSOLE_ENABLE=false -e NACOS_AUTH_ADMIN_ENABLE=false -e NACOS_AUTH_TOKEN=$token -e NACOS_AUTH_IDENTITY_KEY=nacos -e NACOS_AUTH_IDENTITY_VALUE=nacos nacos/nacos-server:v3.0.3
```

本地为了免登录，关闭了控制台和 Admin API 鉴权；如果以后要开启鉴权，去掉 `NACOS_AUTH_*` 这几个开关，并初始化 `nacos` 管理员密码。

Docker 重启后，重新启动两个容器：

```powershell
docker start oj-mysql oj-nacos
```

Windows 下启动服务时需要加 JVM 参数：

```text
-Dfile.encoding=UTF-8 -Dsun.jnu.encoding=UTF-8
```

否则 Nacos 配置里只要有中文，`SnakeYAML` 就可能报 `MalformedInputException`。IDEA 里在 `Run/Debug Configurations -> VM options` 中加上即可；命令行启动时放在 `-cp` 前面。

配置数据放在 `biteoj` 命名空间、`DEFAULT_GROUP` 组下：

```text
oj-common.yaml       所有服务都 import：日志、Jackson、优雅停机等
oj-datasource.yaml   只有引入 JDBC 依赖的服务 import：数据源 + MyBatis-Plus
oj-redis.yaml        只有引入 oj-common-redis 的服务 import：Redis 连接配置
oj-security.yaml     启用鉴权的服务 import：JWT 密钥、有效期、鉴权白名单
oj-system.yaml       oj-system 专属
oj-judge.yaml        oj-judge 专属
oj-job.yaml          oj-job 专属
oj-friend.yaml       oj-friend 专属
oj-gateway.yaml      网关路由表，只有 oj-gateway import
```

### 配置拆分规则

判断标准是「谁真的需要」：

- `oj-common.yaml` 只放所有服务都需要、值又完全相同的配置，不要放 `spring.datasource`。
- `oj-datasource.yaml` 只给 `pom.xml` 里有 `mybatis-plus-spring-boot3-starter` 和 `mysql-connector-j` 的服务 import。没有 JDBC 依赖的服务即使 import 也不生效，反而容易误判。
- `oj-redis.yaml` 只给引入 `oj-common-redis` 的服务 import，不要放进 `oj-common.yaml`；连接地址和密码只在 Nacos 维护，不进仓库。
- `oj-security.yaml` 只给启用鉴权的服务 import，且必须同时配置 `security.enabled: true`；未配置的模块只带依赖，不注册拦截器。`jwt.secret` 只在 Nacos 维护，不进仓库。
- `spring.application.name`、`server.port` 永远留在各服务本地 `application.yml`，不要进共享配置，否则会互相覆盖。

`spring.config.import` 中后导入的配置优先级更高，所以顺序固定为：

```yaml
spring:
  config:
    import:
      - optional:nacos:oj-common.yaml?group=DEFAULT_GROUP&refreshEnabled=true
      - optional:nacos:oj-datasource.yaml?group=DEFAULT_GROUP&refreshEnabled=false
      - optional:nacos:oj-redis.yaml?group=DEFAULT_GROUP&refreshEnabled=false
      - optional:nacos:oj-security.yaml?group=DEFAULT_GROUP&refreshEnabled=true
      - optional:nacos:oj-system.yaml?group=DEFAULT_GROUP&refreshEnabled=true
```

数据源和 Redis 都用 `refreshEnabled=false`，因为 `DataSource`、`LettuceConnectionFactory` 都是单例 bean，Nacos 改完不会重建连接，必须重启服务才生效。

新增需要数据库的服务时，除了加这两行 import，还要在它自己的 `pom.xml` 里加 `mybatis-plus-spring-boot3-starter` 和 `mysql-connector-j`。

Mapper XML 放在 `src/main/resources` 下与包名一致的目录（如 `resources/com/wunamor/system/mapper/SysUserMapper.xml`），由 `oj-datasource.yaml` 里的 `mybatis-plus.mapper-locations` 扫描。

`oj-datasource.yaml` 里有数据库账号密码，**只放在 Nacos 里，不要提交到仓库**。换机器或重建 Nacos 后，在控制台按上面的结构重新建一份即可。

### 日志配置

日志模板只有一份，放在 `oj-common-core` 的 `src/main/resources/logback-oj.xml`，各服务通过自己的 `logback-spring.xml` 引入：

```xml
<configuration>
    <include resource="logback-oj.xml"/>
</configuration>
```

模板放在 `oj-common-core` 而不是 `oj-common-web`，是因为网关也必须用它，而网关不能引 `oj-common-web`（见下面的网关章节）。`oj-common-web` 依赖 `oj-common-core`，所以 MVC 服务不用额外加依赖。

模板可以不动，日常调整都走配置：

| 想改什么 | 改哪里 |
| --- | --- |
| 日志目录 | `logging.file.path`，默认 `logs/${spring.application.name}` |
| 日志级别 | `logging.level.root` / `logging.level.com.wunamor` |
| 日志格式、分几个文件 | 改模板，需要重新打包 |

模板曾用名 `logback.xml` 已删除。旧的写法用 `LevelFilter` 精确匹配级别，导致 WARN 只进控制台、不落任何文件；现在 `info.log` 用 `ThresholdFilter` 记 INFO 及以上，`error.log` 只记 ERROR。

两个占位符需要注意：

- `${LOG_PATH:-logs/app}` 来自 Boot 把 `logging.file.path` 映射成的系统属性。
- `${ROOT_LEVEL:-INFO}` 来自 `logging.level.root`。**必须带 `:-INFO` 兜底**，因为 logback 的 `<root level>` 遇到非法值会静默降级成 DEBUG，没解析出来会直接刷满 debug 日志。

## Redis 本地环境

Redis 只做缓存，容器不挂数据卷，容器重建后数据清空。

```powershell
docker run -d --name oj-redis -p 6379:6379 --restart unless-stopped redis:7.4-alpine redis-server --requirepass <redis-password> --maxmemory 256mb --maxmemory-policy allkeys-lru
```

镜像用 `redis:7.4-alpine`，实际版本是 Redis 7.4.x（实测 `7.4.12`），不是课件里的 7.1。`<redis-password>` 自己替换，并和 Nacos 的 `oj-redis.yaml` 保持一致，不要把真实密码写进仓库。

自检：

```powershell
docker exec oj-redis redis-server --version
docker exec oj-redis redis-cli -a <redis-password> ping
```

期望返回 `PONG`。Docker 重启后，如果三个容器都已创建：

```powershell
docker start oj-mysql oj-nacos oj-redis
```

### Redis 公共配置

配置放在 Nacos 的 `oj-redis.yaml`，命名空间 `biteoj`，分组 `DEFAULT_GROUP`：

```yaml
spring:
  data:
    redis:
      host: 127.0.0.1
      port: 6379
      password: "<redis-password>"
      database: 0
      timeout: 3s
      connect-timeout: 3s
```

- Spring Boot 3 的前缀是 `spring.data.redis`，旧教程的 `spring.redis` 不会绑定。
- 没有引入 `commons-pool2`，所以不配置 `lettuce.pool.*`。
- 只有引入 `oj-common-redis` 的服务才 import 它，并且用 `refreshEnabled=false`。连接地址和密码只放 Nacos，不要提交到仓库。
- 网关限流等 WebFlux 场景应使用 `spring-boot-starter-data-redis-reactive`，不要复用这个阻塞式模块；业务服务目前通过 `oj-common-security-web` 使用它保存登录态。

## Redis 封装（oj-common-redis）

模块已注册到 `oj-common`，依赖 `spring-boot-starter-data-redis` 和 `fastjson2 2.0.43`。实现按课程方案：**一个 `OjRedisService` 集中放所有方法**，类内用注释按 key、String/对象、List、Hash 分段，不拆分类，也不使用 `value()` / `hash()` 这种门面。

服务引入后直接注入 `OjRedisService`，不需要自己配置序列化：

```java
@Autowired
private OjRedisService redisService;

redisService.setCacheObject("oj:system:user:1", user, 30L, TimeUnit.SECONDS);
User cached = redisService.getCacheObject("oj:system:user:1", User.class);
redisService.setCacheMapValue("oj:system:user:1:profile", "nickname", "张三");
```

自动配置由 `AutoConfiguration.imports` 注册 `RedisConfig` 和 `OjRedisService`：

- `JsonRedisSerializer<T>`：基于 Fastjson2 的 `JSON.toJSONString` / `JSON.parseObject` 实现，值以 JSON 字符串存储。
- `RedisConfig`：使用 `@AutoConfigureBefore(RedisAutoConfiguration.class)` 排在 Boot 的 Redis 自动配置之前；`redisTemplate` 的 key/hashKey 用 `StringRedisSerializer`，value/hashValue 用 `JsonRedisSerializer(Object.class)`。
- `OjRedisService`：标 `@Component`，注入 `RedisTemplate<String, Object>`，方法内部直接调用 `opsForValue()`、`opsForList()`、`opsForHash()`。

| 分块 | 主要方法 | 说明 |
| --- | --- | --- |
| key | `hasKey`、`expire(key, timeout)`、`expire(key, timeout, unit)`、`deleteObject` | 存在性、过期时间（默认秒）、删除 |
| String/对象 | `setCacheObject`、`setCacheObject(..., timeout, timeUnit)`、`getCacheObject(key, clazz)` | 缓存普通值或实体，支持带过期时间写入 |
| List | `getListSize`、`getCacheListByRange`、`rightPushAll`、`leftPushForList`、`removeForList` | 长度、范围读取、右侧批量入队、左侧单条入队、删除一次指定元素 |
| Hash | `getCacheMapValue`、`getMultiCacheMapValue`、`setCacheMapValue`、`setCacheMap`、`deleteCacheMapValue` | 单字段/多字段读取、单字段/整个 Map 写入、删除字段 |

使用注意：

- 业务 key 统一写成 `oj:{服务}:{业务}:{id}`，封装层不自动加前缀。
- `getCacheObject`、`getCacheMapValue` 在 key 或字段不存在时返回 `null`；`getCacheListByRange` 在范围为空时返回 `null`。
- `getMultiCacheMapValue` 按传入的 Hash 字段顺序返回结果；缺失字段对应位置为 `null`。
- `removeForList` 只删除一个匹配元素；`deleteCacheMapValue` 返回实际删除的字段数；`setCacheMap` 传入 null 不做操作。
- 缓存对象使用 Fastjson2 序列化，实体需要可被 Fastjson2 正常读写（保留无参构造和 getter/setter）。
- key/hashKey 存的是字符串原文，value/hashValue 存的是 JSON 文本，不含 Jackson 的 `@class` 类型字段。

## 安全认证（阶段一）

安全模块拆成两块：

| 模块 | 内容 | 说明 |
| --- | --- | --- |
| `oj-common-security` | JWT、BCrypt、`LoginUser`、`UserIdentity`、`JwtProperties`、`IgnoreWhiteProperties` | 纯内核，无 Servlet 依赖；以后网关鉴权也只能引这个模块 |
| `oj-common-security-web` | `TokenService`、`AuthInterceptor`、`@RequireIdentity`、`LoginUserContext` | Servlet 专用，依赖 `oj-common-redis` |

`oj-common-security-web` 的拦截器默认不启用。只有配置了 `security.enabled: true` 才注册 `TokenService`、拦截器和 MVC 配置器。`oj-friend`、`oj-judge`、`oj-job` 目前只引入依赖，没有 import `oj-security.yaml`，也不会拦截现有接口。

Nacos 新增 `oj-security.yaml`（命名空间 `biteoj`、分组 `DEFAULT_GROUP`）：

```yaml
jwt:
  secret: "<至少 32 个字符的随机密钥>"
  expire-minutes: 720

security:
  enabled: true
  ignore:
    whites:
      - /**/login
      - /**/test/**
      - /error
      - /actuator/**
      - /v3/api-docs/**
      - /**/v3/api-docs/**
      - /swagger-ui/**
      - /**/swagger-ui/**
      - /webjars/**
```

`jwt.secret` 只放本地 Nacos，不要提交到仓库。

当前 `oj-system` 提供：

- `POST /sysuser/login`：JSON 请求体 `{"userName":"admin","password":"..."}`，校验管理员状态和 BCrypt 密码后签发 JWT。
- `GET /sysuser/me`：需要 `Authorization: Bearer <token>`，返回当前登录管理员信息。

登录流程：JWT 只携带 `user_key`、`user_id`、`user_name`、`identity`，不设置 `exp`；完整 `LoginUser` 存在 Redis `login_tokens:{userKey}`，TTL 为 `jwt.expire-minutes`，每次通过拦截器自动续期。删除该 key 即可强制下线。

未登录、令牌无效或身份不符统一返回 HTTP 200 和业务码 `3001`：

```json
{
  "code": 3001,
  "msg": "令牌不能为空"
}
```

管理员和普通用户后续共用同一套 `TokenService`，接口用 `@RequireIdentity(UserIdentity.ADMIN)` 或 `ORDINARY` 标注所需身份。网关鉴权、普通用户登录、`oj-judge`、`oj-job` 鉴权尚未实现。

本地验证前先启动 `oj-redis`、`oj-mysql`、`oj-nacos`，并在 `tb_sys_user` 插入一条管理员记录（`password` 存 BCrypt 哈希，不要提交到仓库）。

## 网关（oj-gateway）

网关端口 `8000`。`8080` 是 Nacos 控制台，不要占用。

本地 `application.yml` 只留端口、服务名和 Nacos 连接信息：

```yaml
server:
  port: 8000

spring:
  application:
    name: oj-gateway
  config:
    import:
      - optional:nacos:oj-common.yaml?group=DEFAULT_GROUP&refreshEnabled=true
      - nacos:oj-gateway.yaml?group=DEFAULT_GROUP&refreshEnabled=true
  cloud:
    nacos:
      server-addr: 127.0.0.1:8848
      config:
        namespace: biteoj
        group: DEFAULT_GROUP
        file-extension: yaml
      discovery:
        namespace: biteoj
        group: DEFAULT_GROUP
```

`oj-gateway.yaml` 故意**不加 `optional:`**：路由只在 Nacos 里，配置丢了宁可启动失败，也不要启动成功然后所有请求 404。

路由全部在 Nacos 的 `oj-gateway.yaml`：

```yaml
spring:
  cloud:
    gateway:
      server:
        webflux:
          routes:
            - id: oj-system
              uri: lb://oj-system
              predicates:
                - Path=/system/**
              filters:
                - StripPrefix=1
            - id: oj-judge
              uri: lb://oj-judge
              predicates:
                - Path=/judge/**
              filters:
                - StripPrefix=1
            - id: oj-job
              uri: lb://oj-job
              predicates:
                - Path=/job/**
              filters:
                - StripPrefix=1
            - id: oj-friend
              uri: lb://oj-friend
              predicates:
                - Path=/friend/**
              filters:
                - StripPrefix=1
```

| 网关入口 | 转发到 | 目标服务收到 |
| --- | --- | --- |
| `POST /system/sysuser/login` | `lb://oj-system` | `/sysuser/login` |
| `GET /judge/**` | `lb://oj-judge` | 去掉 `/judge` 后的路径 |
| `GET /job/**` | `lb://oj-job` | 去掉 `/job` 后的路径 |
| `GET /friend/**` | `lb://oj-friend` | 去掉 `/friend` 后的路径 |

`StripPrefix=1` 去掉路径第一段。`oj-system` 的 controller 是 `@RequestMapping("/sysuser")`，所以必须剥掉 `/system`，否则 404。

几个容易踩的坑：

- 配置前缀必须是 **`spring.cloud.gateway.server.webflux.routes`**。Gateway 4.3.5（Spring Cloud 2025.0.3）里 `GatewayProperties` 的前缀已经是这个了；课件和旧文档写的 `spring.cloud.gateway.routes` 只是靠「属性改名监听」兼容，**启动能读到，但 Nacos 里改完不会热更新**——日志会打 `configuration keys that have been renamed`，`RefreshEventListener` 报的差异键也是老键名，绑定器匹配不到就不重建路由。实测换成新键名后，新增/删除路由 2 秒内生效。
- `spring-cloud-starter-alibaba-nacos-discovery` 里的 `spring-cloud-loadbalancer` 是 `<optional>true</optional>`，不会传递。用 `lb://` 就必须显式加 `spring-cloud-starter-loadbalancer`。
- 网关**不能**依赖 `spring-boot-starter-web`，也**不能**依赖 `oj-common-web`。网关是 WebFlux，classpath 上同时有 MVC 会让 Boot 判定成 Servlet 应用，网关直接失效。
- 网关里的统一异常处理不能复用 `oj-common-web` 的 `@RestControllerAdvice`，要单独实现 `ErrorWebExceptionHandler`（尚未实现）。
- 路由指向的服务没启动时返回 `503`，不是 `404`。`404` 表示前缀没匹配上，`503` 表示路由匹配了但 `lb://` 找不到实例，两者能区分是路由配错还是服务没起。

启动后的自检：

```powershell
curl.exe -i -X POST -H "Content-Type: application/json" -d '{\"userName\":\"probe\",\"password\":\"x\"}' http://127.0.0.1:8000/system/sysuser/login
curl.exe -i -X POST -H "Content-Type: application/json" -d '{\"userName\":\"probe\",\"password\":\"x\"}' http://127.0.0.1:8000/sysuser/login   # 期望 404
```

## 在 IDEA 中导入

只导入本项目，不要打开 `bite-code` 根目录（会把其他学习目录一起索引进来）：

```text
File -> Open -> 选择 project/online-oj/pom.xml -> Open as Project
```
