package com.thanhnguyen.programservice.web;

import com.thanhnguyen.programservice.exception.ProgramExceptions.AccessDeniedException;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Component;

import java.util.Set;

@Component
public class RoleGuard {

    private static final String ROLE_ADMIN = "ROLE_ADMIN";

    @SuppressWarnings("unchecked")
    public void requireAdmin(HttpServletRequest request) {
        Set<String> roles = (Set<String>) request.getAttribute(RoleHeaderFilter.ATTR_ROLES);
        if (roles == null || !roles.contains(ROLE_ADMIN)) {
            throw new AccessDeniedException("Chi ROLE_ADMIN duoc phep thao tac chuong trinh tuyen sinh");
        }
    }
}
