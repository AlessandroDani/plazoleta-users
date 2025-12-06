package com.pragma.powerup.infrastructure.out.jpa.security.adapter;

import com.pragma.powerup.domain.spi.ITokenPort;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

@Service
public class TokenAdapter implements ITokenPort {
    @Override
    public String getRoleFromToken() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null || !authentication.isAuthenticated()) {
            return null;
        }

        return authentication.getAuthorities().stream()
                .findFirst()
                .map(Object::toString)
                .orElse(null);
    }
}
