## 安全认证复习问题

> 项目完成后用来回顾，只列问题，不附答案。

### 注解与拦截器

1. `@RequireIdentity` 本身会执行代码吗？它和 `AuthInterceptor` 是怎么联系起来的？
2. `@Retention(RetentionPolicy.RUNTIME)` 和 `@Target({TYPE, METHOD})` 各有什么作用？
3. `AuthInterceptor` 是在哪里注册的？`security.enabled` 不为 `true` 时，注解还会生效吗？

### 请求执行流程

1. 请求进入 Controller 前，Spring MVC、`DispatcherServlet`、`HandlerMethod` 和拦截器的完整调用顺序是什么？
2. `HandlerMethod` 里保存了哪些信息？为什么拦截器需要它？
3. `handler` 是谁传给 `preHandle` 的？为什么参数类型是 `Object`，参数名必须是 `handler` 吗？
4. Filter 与 Interceptor 在执行位置、作用范围和能获取的对象上有什么区别？
5. 为什么本项目用 Interceptor 做身份校验，而不是 Filter？哪些场景更适合用 Filter？

### 身份校验与登录态

1. `@RequireIdentity` 标在类上和方法上有什么区别？都没标时代表什么？
2. 白名单路径、未标注解的路径、标注解但身份不符，三者分别如何处理？
3. 拦截器如何拿到当前用户的 identity 并与注解要求比较？`/sysuser/login` 为什么不需要 token？
4. JWT 和 Redis 登录态各负责什么？为什么 JWT 不设 `exp`？`LoginUserContext` 为什么要在请求结束时清理？

### 后续权限设计

1. 以后增加 `@RequirePermission`，只写注解能生效吗？还需要改哪些代码？
2. 用户、角色、权限及关联关系存在哪里？登录时如何加载并缓存？
3. 权限编码为什么建议用常量集中管理？如何校验注解和数据库中的权限编码一致？
4. 权限变更后为什么需要清理或刷新 Redis 登录态？接口权限用注解、Nacos 配置还是数据库路径映射，各自有什么取舍？
