package com.agripredict.auth.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Iterator;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Fixed-window rate limiter for the public authentication endpoints
 * (login and register), keyed by client IP. Slows credential stuffing and
 * password guessing without affecting authenticated API traffic.
 *
 * <p>Client IP prefers the first X-Forwarded-For entry (set by the edge
 * proxy in front of the app) and falls back to the socket address.</p>
 */
@Component
public class AuthRateLimitFilter extends OncePerRequestFilter {

    private static final String LOGIN_PATH = "/api/v1/auth/login";
    private static final String REGISTER_PATH = "/api/v1/auth/register";
    private static final Duration WINDOW = Duration.ofMinutes(1);
    private static final int PRUNE_THRESHOLD = 10_000;

    private final int limitPerMinute;
    private final Map<String, Window> counters = new ConcurrentHashMap<>();

    public AuthRateLimitFilter(
            @Value("${agripredict.auth.rate-limit-per-minute:15}") int limitPerMinute) {
        this.limitPerMinute = limitPerMinute;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        String path = request.getRequestURI();
        // CORS preflights are not authentication attempts.
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())
                || (!LOGIN_PATH.equals(path) && !REGISTER_PATH.equals(path))) {
            filterChain.doFilter(request, response);
            return;
        }

        long now = System.currentTimeMillis();
        prune(now);
        Window window = counters.compute(
                clientIp(request) + "|" + path,
                (key, existing) -> (existing == null || now - existing.start >= WINDOW.toMillis())
                        ? new Window(now)
                        : existing);

        if (window.count.incrementAndGet() > limitPerMinute) {
            response.setStatus(429);
            response.setContentType(MediaType.APPLICATION_PROBLEM_JSON_VALUE);
            response.setCharacterEncoding(StandardCharsets.UTF_8.name());
            response.getWriter().write(
                    "{\"type\":\"about:blank\",\"title\":\"Too Many Requests\","
                            + "\"status\":429,"
                            + "\"detail\":\"Too many attempts. Try again in a minute.\"}");
            return;
        }
        filterChain.doFilter(request, response);
    }

    /** Lazy pruning keeps the map bounded under address-scan traffic. */
    private void prune(long now) {
        if (counters.size() < PRUNE_THRESHOLD) {
            return;
        }
        long cutoff = now - WINDOW.toMillis();
        Iterator<Map.Entry<String, Window>> iterator = counters.entrySet().iterator();
        while (iterator.hasNext()) {
            if (iterator.next().getValue().start < cutoff) {
                iterator.remove();
            }
        }
    }

    private static String clientIp(HttpServletRequest request) {
        String forwarded = request.getHeader("X-Forwarded-For");
        if (forwarded != null && !forwarded.isBlank()) {
            int comma = forwarded.indexOf(',');
            String first = (comma > 0 ? forwarded.substring(0, comma) : forwarded).trim();
            if (!first.isEmpty()) {
                return first;
            }
        }
        return request.getRemoteAddr() == null ? "unknown" : request.getRemoteAddr();
    }

    private static final class Window {
        final long start;
        final AtomicInteger count = new AtomicInteger();

        Window(long start) {
            this.start = start;
        }
    }
}
