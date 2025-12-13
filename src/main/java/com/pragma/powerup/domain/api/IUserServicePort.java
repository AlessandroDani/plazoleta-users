package com.pragma.powerup.domain.api;

import com.pragma.powerup.domain.model.User;

public interface IUserServicePort {
    void saveOwner(User user);
    void saveEmployee(User user);
    void saveClient(User user);
    User getById(Long id);
    boolean hasUserRole(Long userId, String roleName);
}
