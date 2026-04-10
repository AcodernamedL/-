package com.industrial.gateway.filter;

import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.core.Ordered;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

/**
 * JwtAuthFilter 是一个全局过滤器，用于处理请求的鉴权逻辑。
 */
@Component
public class JwtAuthFilter implements GlobalFilter, Ordered {

    /**
     * 执行过滤逻辑。
     * @param exchange ServerWebExchange 对象，包含请求和响应信息。
     * @param chain GatewayFilterChain 对象，用于继续执行过滤链。
     * @return Mono<Void> 表示异步执行结果。
     */
    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        String path = exchange.getRequest().getURI().getPath();

        // 白名单路径直接放行
        if (path.contains("/auth/login") || path.contains("/auth/register") || path.contains("/auth/hello") || path.startsWith("/api/knowledge/")) {
            return chain.filter(exchange);
        }

        // 从请求头中获取 Authorization
        String authHeader = exchange.getRequest().getHeaders().getFirst("Authorization");

        // 鉴权逻辑：判断 Authorization 是否为空或是否以 "Bearer " 开头
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
            return exchange.getResponse().setComplete();
        }

        // 如果校验通过，继续执行过滤链
        return chain.filter(exchange);
    }

    /**
     * 设置过滤器的优先级.
     * @return 优先级值，值越小优先级越高.
     */
    @Override
    public int getOrder() {
        return -1;
    }
}