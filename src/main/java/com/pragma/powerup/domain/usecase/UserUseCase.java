package com.pragma.powerup.domain.usecase;

import com.pragma.powerup.domain.api.IUserServicePort;
import com.pragma.powerup.domain.exception.*;
import com.pragma.powerup.domain.model.Role;
import com.pragma.powerup.domain.model.RoleEnum;
import com.pragma.powerup.domain.model.User;
import com.pragma.powerup.domain.spi.IPasswordEncoderPort;
import com.pragma.powerup.domain.spi.IRolePersistencePort;
import com.pragma.powerup.domain.spi.IUserPersistencePort;

import java.time.LocalDate;
import java.time.Period;

public class UserUseCase implements IUserServicePort {

    private final IUserPersistencePort userPersistencePort;
    private final IPasswordEncoderPort passwordEncoderPort;
    private final IRolePersistencePort rolePersistencePort;

    public UserUseCase(IUserPersistencePort userPersistencePort, IPasswordEncoderPort passwordEncoderPort, IRolePersistencePort rolePersistencePort) {
        this.userPersistencePort = userPersistencePort;
        this.passwordEncoderPort = passwordEncoderPort;
        this.rolePersistencePort = rolePersistencePort;
    }

    @Override
    public void saveOwner(User user) {
        validateAge(user.getBirthDate());
        saveUserWithRole(user, RoleEnum.OWNER.getDbName());
    }

    @Override
    public void saveEmployee(User user) {
        validateAge(user.getBirthDate());
        saveUserWithRole(user, RoleEnum.EMPLOYEE.getDbName());
    }

    @Override
    public void saveClient(User user) {
        saveUserWithRole(user, RoleEnum.CLIENT.getDbName());
    }

    @Override
    public User getById(Long id) {
        return userPersistencePort.getById(id)
                .orElseThrow(UserNotFoundException::new);
    }

    @Override
    public boolean hasUserRole(Long userId, String roleName) {
        User user = userPersistencePort.getById(userId)
                .orElseThrow(UserNotFoundException::new);
        return user.getRole().getName().equals(roleName);
    }

    private void saveUserWithRole(User user, String targetRoleName) {
        validateUserExist(user);
        Role targetRole = rolePersistencePort.findByName(targetRoleName)
                .orElseThrow(RoleNotFoundException::new);
        user.setRole(targetRole);

        String passwordEncrypt = passwordEncoderPort.encode(user.getPassword());
        user.setPassword(passwordEncrypt);

        userPersistencePort.save(user);
    }

    private void validateAge(LocalDate date) {
        LocalDate today = LocalDate.now();
        Period period = Period.between(date, today);
        if (period.getYears() < 18) {
            throw new UserNotAdultException();
        }
    }

    private void validateUserExist(User user) {
        if (userPersistencePort.existsByEmail(user.getEmail())) {
            throw new EmailAlreadyInUseException();
        }
        if (userPersistencePort.existsByIdCardNumber(user.getIdCardNumber())) {
            throw new IdCardNumberAlreadyInUseException();
        }
    }
}
