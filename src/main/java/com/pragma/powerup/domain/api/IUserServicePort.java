package com.pragma.powerup.domain.api;

import com.pragma.powerup.domain.model.User;

public interface IUserServicePort {
    void save(User user);
    User getById(Long id);
}
