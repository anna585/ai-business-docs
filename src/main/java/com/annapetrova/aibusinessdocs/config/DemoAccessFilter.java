package com.annapetrova.aibusinessdocs.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Set;

@Component
@Profile("demo")
public class DemoAccessFilter extends OncePerRequestFilter {

    private static final Set<String> READ_PATHS = Set.of(
            "/",
            "/index.html",
            "/login",
            "/api/health",
            "/api/csrf",
            "/api/documents"
    );

    private static final Set<String> POST_PATHS = Set.of(
            "/login",
            "/logout",
            "/api/chat/ask"
    );

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain)
            throws ServletException, IOException {

        String path = request.getServletPath();
        String method = request.getMethod();

        boolean allowed =
                ("GET".equals(method) && READ_PATHS.contains(path))
                        || ("POST".equals(method) && POST_PATHS.contains(path));

        if (!allowed) {
            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
            response.setContentType("application/json");
            response.getWriter().write(
                    "{\"message\":\"This action is disabled in demo mode.\"}"
            );
            return;
        }

        filterChain.doFilter(request, response);
    }
}
