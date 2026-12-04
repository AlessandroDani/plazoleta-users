package com.pragma.powerup.infrastructure.out.jpa.security.config;

import com.pragma.powerup.domain.model.RoleEnum;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Component;

import java.util.Set;

/**
 * Regla de lectura de GET /api/usuarios/{id} (ADR 0015):
 * ADMINISTRADOR y EMPLEADO pueden consultar cualquier usuario; el resto de roles, solo su propio id.
 */
@Component("userAccessPolicy")
public class UserAccessPolicy {

    private static final String ROLE_PREFIX = "ROLE_";
    private static final Set<String> ROLES_WITH_FULL_READ_ACCESS = Set.of(
            ROLE_PREFIX + RoleEnum.ADMIN.getDbName(),
            ROLE_PREFIX + RoleEnum.EMPLOYEE.getDbName()
    );

    public boolean canReadUser(Authentication authentication, String requestedUserId) {
        if (authentication == null || !(authentication.getPrincipal() instanceof CustomUserDetails)) {
            return false;
        }
        return hasFullReadAccess(authentication)
                || isSameUser((CustomUserDetails) authentication.getPrincipal(), requestedUserId);
    }

    private boolean hasFullReadAccess(Authentication authentication) {
        return authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .anyMatch(ROLES_WITH_FULL_READ_ACCESS::contains);
    }

    private boolean isSameUser(CustomUserDetails user, String requestedUserId) {
        try {
            return user.getId().equals(Long.valueOf(requestedUserId));
        } catch (NumberFormatException e) {
            return false;
        }
    }
}
