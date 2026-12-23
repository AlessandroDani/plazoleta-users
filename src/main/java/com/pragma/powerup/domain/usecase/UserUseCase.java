package com.pragma.powerup.domain.usecase;

import com.pragma.powerup.domain.api.IUserServicePort;
import com.pragma.powerup.domain.exception.BusinessRuleException;
import com.pragma.powerup.domain.exception.ConflictException;
import com.pragma.powerup.domain.exception.ErrorMessage;
import com.pragma.powerup.domain.exception.NotFoundException;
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
    public User saveOwner(User user) {
        validateAge(user.getBirthDate());
        return saveUserWithRole(user, RoleEnum.OWNER.getDbName());
    }

    @Override
    public User saveEmployee(User user) {
        validateAge(user.getBirthDate());
        return saveUserWithRole(user, RoleEnum.EMPLOYEE.getDbName());
    }

    @Override
    public User saveClient(User user) {
        return saveUserWithRole(user, RoleEnum.CLIENT.getDbName());
    }

    @Override
    public User getById(Long id) {
        return userPersistencePort.getById(id)
                .orElseThrow(() -> new NotFoundException(ErrorMessage.USER_NOT_FOUND, id));
    }

    @Override
    public boolean hasUserRole(Long userId, String roleName) {
        User user = getById(userId);
        return user.getRole().getName().equals(roleName);
    }

    private User saveUserWithRole(User user, String targetRoleName) {
        validateUserExist(user);
        Role targetRole = rolePersistencePort.findByName(targetRoleName)
                .orElseThrow(() -> new IllegalStateException(ErrorMessage.ROLE_NOT_FOUND.format(targetRoleName)));
        user.setRole(targetRole);

        String passwordEncrypt = passwordEncoderPort.encode(user.getPassword());
        user.setPassword(passwordEncrypt);

        return userPersistencePort.save(user);
    }

    private void validateAge(LocalDate date) {
        LocalDate today = LocalDate.now();
        Period period = Period.between(date, today);
        if (period.getYears() < 18) {
            throw new BusinessRuleException(ErrorMessage.USER_NOT_ADULT);
        }
    }

    private void validateUserExist(User user) {
        if (userPersistencePort.existsByEmail(user.getEmail())) {
            throw new ConflictException(ErrorMessage.EMAIL_ALREADY_IN_USE, user.getEmail());
        }
        if (userPersistencePort.existsByIdCardNumber(user.getIdCardNumber())) {
            throw new ConflictException(ErrorMessage.ID_CARD_NUMBER_ALREADY_IN_USE, user.getIdCardNumber());
        }
    }
}
