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
- `spring.application.name`、`server.port` 永远留在各服务本地 `application.yml`，不要进共享配置，否则会互相覆盖。

`spring.config.import` 中后导入的配置优先级更高，所以顺序固定为：

```yaml
spring:
  config:
    import:
      - optional:nacos:oj-common.yaml?group=DEFAULT_GROUP&refreshEnabled=true
      - optional:nacos:oj-datasource.yaml?group=DEFAULT_GROUP&refreshEnabled=false
      - optional:nacos:oj-system.yaml?group=DEFAULT_GROUP&refreshEnabled=true
```

数据源用 `refreshEnabled=false`，因为 `DataSource` 是单例 bean，Nacos 改完不会重建连接池，必须重启服务才生效。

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
curl.exe -i -X POST -d "userName=probe&password=x" http://127.0.0.1:8000/system/sysuser/login
curl.exe -i -X POST -d "userName=probe&password=x" http://127.0.0.1:8000/sysuser/login   # 期望 404
```

## 在 IDEA 中导入

只导入本项目，不要打开 `bite-code` 根目录（会把其他学习目录一起索引进来）：

```text
File -> Open -> 选择 project/online-oj/pom.xml -> Open as Project
```
