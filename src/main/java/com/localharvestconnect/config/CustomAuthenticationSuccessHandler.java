package com.localharvestconnect.config;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;
import java.io.IOException;

/**
 *
 * @author S DYWILI
 */
@Component
public class CustomAuthenticationSuccessHandler implements AuthenticationSuccessHandler {

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response,
            Authentication authentication) throws IOException, ServletException {

        String redirectUrl = "/";

        // Loop through the user's roles and determine the destination
        for (GrantedAuthority auth : authentication.getAuthorities()) {
            String role = auth.getAuthority();
            if (role.equals("ROLE_ADMIN") || role.equals("ADMIN")) {
                redirectUrl = "/admin/dashboard";
                break;
            } else if (role.equals("ROLE_FARMER") || role.equals("FARMER")) {
                redirectUrl = "/farmer/listings";
                break;
            } else if (role.equals("ROLE_BUYER") || role.equals("BUYER")) {
                redirectUrl = "/marketplace";
                break;
            }
        }

        response.sendRedirect(request.getContextPath() + redirectUrl);
    }
}
