package com.pragma.powerup.infrastructure.out.jpa.repository;

import com.pragma.powerup.infrastructure.out.jpa.entity.UserEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface IUserRepository extends JpaRepository<UserEntity, Long> {
    Optional<UserEntity> findByIdCardNumber(String idCardNumber);
    Optional<UserEntity> findByEmail(String email);

    boolean existsByEmail(String email);
    boolean existsByIdCardNumber(String idCardNumber);
}
