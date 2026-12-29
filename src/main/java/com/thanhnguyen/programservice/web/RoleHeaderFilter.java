package com.thanhnguyen.programservice.web;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Set;

@Component
public class RoleHeaderFilter extends OncePerRequestFilter {

    public static final String HEADER_USER_ROLES = "X-User-Roles";
    public static final String ATTR_ROLES = "callerRoles";

    @Override
    protected void doFilterInternal(
            @NonNull HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull FilterChain filterChain
    ) throws ServletException, IOException {
        String rolesHeader = request.getHeader(HEADER_USER_ROLES);
        Set<String> roles = (rolesHeader == null || rolesHeader.isBlank())
                ? Set.of()
                : Set.of(rolesHeader.split(","));
        request.setAttribute(ATTR_ROLES, roles);
        filterChain.doFilter(request, response);
    }
}
