package com.accessframework.security;

import lombok.RequiredArgsConstructor;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;
import com.accessframework.service.PermissionService;

@Component("permChecker")
@RequiredArgsConstructor
public class PermissionChecker {

    private final PermissionService permissionService;

    public boolean hasPermission(Jwt jwt, String permission) {
        return permissionService.hasPermission(jwt.getSubject(), permission);
    }
}