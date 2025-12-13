package com.pragma.powerup.domain.spi;

import com.pragma.powerup.domain.model.User;

import java.util.Optional;

public interface IUserPersistencePort {
    void save(User user);
    Optional<User> getById(Long id);
    Optional<User> getByEmail(String email);
    Optional<User> getByIdCardNumber(String idCardNumber);
    boolean existsByEmail(String email);
    boolean existsByIdCardNumber(String idCardNumber);
}
