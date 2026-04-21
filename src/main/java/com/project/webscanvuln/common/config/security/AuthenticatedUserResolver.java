package com.project.webscanvuln.common.config.security;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

@Component
public class AuthenticatedUserResolver {

    public String resolveUserId(Authentication authentication) {
        if (authentication == null || authentication.getPrincipal() == null) {
            return null;
        }
        if (authentication.getPrincipal() instanceof CustomUserDetails customUserDetails) {
            return customUserDetails.getId();
        }
        return authentication.getName();
    }

    public String resolveCurrentUserId() {
        return resolveUserId(SecurityContextHolder.getContext().getAuthentication());
    }
}
