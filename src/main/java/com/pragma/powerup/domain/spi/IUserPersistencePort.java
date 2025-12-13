package com.pragma.powerup.domain.spi;

import com.pragma.powerup.domain.model.User;

import java.util.Optional;

public interface IUserPersistencePort {
    void save(User user);
    Optional<User> getById(Long id);
    boolean existsByEmail(String email);
    boolean existsByIdCardNumber(String idCardNumber);
    boolean existsByIdAndRoleName(Long userId, String roleName);
}
