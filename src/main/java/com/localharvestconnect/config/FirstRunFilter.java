package com.localharvestconnect.config;

import com.localharvestconnect.repositories.UserRepository;
import jakarta.servlet.*;
import jakarta.servlet.http.*;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.io.IOException;

/**
 * FirstRunFilter — redirects to /setup on first startup when no users exist.
 * Any request to /login is redirected to /setup until the first admin is created.
 */
@Component
@Order(1)
public class FirstRunFilter implements Filter {

    private final UserRepository userRepository;

    public FirstRunFilter(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest  request  = (HttpServletRequest)  req;
        HttpServletResponse response = (HttpServletResponse) res;

        String path = request.getRequestURI();

        // Only intercept GET /login — let /setup, static, and POST through
        if ("GET".equalsIgnoreCase(request.getMethod())
                && path.equals("/login")
                && userRepository.count() == 0) {
            response.sendRedirect(request.getContextPath() + "/setup");
            return;
        }
        chain.doFilter(req, res);
    }
}
