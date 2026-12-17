package com.pragma.powerup.domain.api;

import com.pragma.powerup.domain.model.User;

public interface IUserServicePort {
    User saveOwner(User user);
    User saveEmployee(User user);
    User saveClient(User user);
    User getById(Long id);
    boolean hasUserRole(Long userId, String roleName);
}
