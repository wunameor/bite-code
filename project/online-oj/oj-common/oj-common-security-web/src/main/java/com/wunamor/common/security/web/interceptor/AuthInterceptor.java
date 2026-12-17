package com.wunamor.common.security.web.interceptor;

import com.alibaba.fastjson2.JSON;
import com.wunamor.common.core.domain.Result;
import com.wunamor.common.core.enums.ResultCodeEnum;
import com.wunamor.common.security.config.IgnoreWhiteProperties;
import com.wunamor.common.security.config.JwtProperties;
import com.wunamor.common.security.constant.SecurityConstants;
import com.wunamor.common.security.domain.LoginUser;
import com.wunamor.common.security.utils.JwtUtils;
import com.wunamor.common.security.web.annotation.RequireIdentity;
import com.wunamor.common.security.web.context.LoginUserContext;
import com.wunamor.common.security.web.service.TokenService;
import io.jsonwebtoken.Claims;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpMethod;
import org.springframework.util.AntPathMatcher;
import org.springframework.util.StringUtils;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

import java.io.IOException;
import java.util.List;

/**
 * Servlet 请求统一登录拦截器。
 *
 * <p>负责解析 {@code Authorization: Bearer <token>}、校验 JWT 和 Redis 登录态、
 * 按 {@link RequireIdentity} 校验身份、写入 {@link LoginUserContext} 并续期 Redis TTL。
 */
public class AuthInterceptor implements HandlerInterceptor {

    /** 路径匹配器 */
    private final AntPathMatcher pathMatcher = new AntPathMatcher();

    /** 登录令牌服务 */
    private final TokenService tokenService;

    /** JWT 配置 */
    private final JwtProperties jwtProperties;

    /** 白名单配置 */
    private final IgnoreWhiteProperties ignoreWhiteProperties;

    public AuthInterceptor(TokenService tokenService,
                           JwtProperties jwtProperties,
                           IgnoreWhiteProperties ignoreWhiteProperties) {
        this.tokenService = tokenService;
        this.jwtProperties = jwtProperties;
        this.ignoreWhiteProperties = ignoreWhiteProperties;
    }

    /**
     * 请求进入 Controller 前执行登录和身份校验。
     *
     * @param request  当前请求
     * @param response 当前响应
     * @param handler  目标处理器
     * @return true 放行；false 已写出错误响应
     * @throws IOException 写出响应失败
     */
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
            throws IOException {
        // 预检请求直接放行，避免跨域探测被拦截
        if (HttpMethod.OPTIONS.matches(request.getMethod())) {
            return true;
        }
        // 白名单请求无需登录
        if (isWhitelisted(request.getRequestURI())) {
            return true;
        }

        // 解析并校验 JWT
        String token = getToken(request);
        if (!StringUtils.hasText(token)) {
            return unauthorized(response, "令牌不能为空");
        }
        Claims claims;
        try {
            claims = JwtUtils.parseToken(token, jwtProperties.getSecret());
        } catch (Exception e) {
            return unauthorized(response, "令牌已过期或验证不正确");
        }

        // 以 Redis 登录态为准，支持退出登录和强制下线
        LoginUser loginUser = tokenService.getLoginUser(JwtUtils.getUserKey(claims));
        if (loginUser == null) {
            return unauthorized(response, "登录状态已过期");
        }
        if (!identityAllowed(handler, loginUser)) {
            return unauthorized(response, "令牌验证失败");
        }

        // 全部校验通过后再写上下文，避免失败请求留下脏数据
        LoginUserContext.set(loginUser);
        tokenService.refreshToken(loginUser);
        return true;
    }

    /**
     * 请求结束后清理 ThreadLocal，防止线程复用导致用户串号。
     *
     * @param request  当前请求
     * @param response 当前响应
     * @param handler  目标处理器
     * @param ex       请求处理过程中的异常
     */
    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response,
                                Object handler, Exception ex) {
        LoginUserContext.clear();
    }

    /**
     * 判断请求路径是否命中白名单。
     *
     * @param uri 请求路径
     * @return true 命中白名单
     */
    private boolean isWhitelisted(String uri) {
        List<String> whites = ignoreWhiteProperties.getWhites();
        if (whites == null || whites.isEmpty()) {
            return false;
        }
        for (String pattern : whites) {
            if (pathMatcher.match(pattern, uri)) {
                return true;
            }
        }
        return false;
    }

    /**
     * 从请求头中提取 Bearer 令牌。
     *
     * @param request 当前请求
     * @return 去掉前缀后的令牌；不存在返回 null
     */
    private String getToken(HttpServletRequest request) {
        String token = request.getHeader(SecurityConstants.AUTHENTICATION);
        if (!StringUtils.hasText(token)) {
            return null;
        }
        if (token.startsWith(SecurityConstants.PREFIX)) {
            return token.substring(SecurityConstants.PREFIX.length());
        }
        return token;
    }

    /**
     * 校验控制器或方法上标注的身份要求。
     *
     * @param handler   目标处理器
     * @param loginUser 当前登录用户
     * @return true 允许访问；未标注时默认允许已登录用户访问
     */
    private boolean identityAllowed(Object handler, LoginUser loginUser) {
        if (!(handler instanceof HandlerMethod handlerMethod)) {
            return true;
        }
        RequireIdentity annotation = handlerMethod.getMethodAnnotation(RequireIdentity.class);
        if (annotation == null) {
            annotation = handlerMethod.getBeanType().getAnnotation(RequireIdentity.class);
        }
        if (annotation == null) {
            return true;
        }
        return annotation.value().getValue().equals(loginUser.getIdentity());
    }

    /**
     * 写出统一未授权响应。
     *
     * @param response 当前响应
     * @param msg      错误消息
     * @return 固定返回 false，方便拦截器直接返回
     * @throws IOException 写出响应失败
     */
    private boolean unauthorized(HttpServletResponse response, String msg) throws IOException {
        response.setStatus(HttpServletResponse.SC_OK);
        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write(JSON.toJSONString(Result.fail(ResultCodeEnum.FAILED_UNAUTHORIZED.getCode(), msg)));
        return false;
    }
}
