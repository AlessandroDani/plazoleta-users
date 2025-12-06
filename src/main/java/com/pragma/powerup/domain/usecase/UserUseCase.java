package com.pragma.powerup.domain.usecase;

import com.pragma.powerup.domain.api.IUserServicePort;
import com.pragma.powerup.domain.exception.*;
import com.pragma.powerup.domain.model.Role;
import com.pragma.powerup.domain.model.User;
import com.pragma.powerup.domain.spi.IPasswordEncoderPort;
import com.pragma.powerup.domain.spi.IRolePersistencePort;
import com.pragma.powerup.domain.spi.ITokenPort;
import com.pragma.powerup.domain.spi.IUserPersistencePort;

import java.time.LocalDate;
import java.time.Period;

public class UserUseCase implements IUserServicePort {

    private final IUserPersistencePort userPersistencePort;
    private final IPasswordEncoderPort passwordEncoderPort;
    private final IRolePersistencePort rolePersistencePort;
    private final ITokenPort tokenPort;

    public UserUseCase(IUserPersistencePort userPersistencePort, IPasswordEncoderPort passwordEncoderPort, IRolePersistencePort rolePersistencePort, ITokenPort tokenPort) {
        this.userPersistencePort = userPersistencePort;
        this.passwordEncoderPort = passwordEncoderPort;
        this.rolePersistencePort = rolePersistencePort;
        this.tokenPort = tokenPort;
    }

    @Override
    public void saveOwner(User user) {
        saveUserWithRole(user,
                "ROLE_ADMINISTRADOR",
                "Solo un Administrador puede crear propietarios.",
                "PROPIETARIO");
    }

    @Override
    public void saveEmployee(User user) {
        saveUserWithRole(user,
                "ROLE_PROPIETARIO",
                "Solo un Propietario puede crear empleados.",
                "EMPLEADO");
    }

    private void saveUserWithRole(User user, String requiredCreatorRole, String roleNotAllowedMessage, String targetRoleName) {
        validateUser(user);
        validateCreatorRole(requiredCreatorRole, roleNotAllowedMessage);
        Role targetRole = rolePersistencePort.findByName(targetRoleName)
                .orElseThrow(RoleNotFoundException::new);
        user.setRole(targetRole);
        saveUserNew(user);
    }

    private void validateCreatorRole(String requiredRole, String exceptionMessage) {
        String roleLog = tokenPort.getRoleFromToken();
        if (!requiredRole.equals(roleLog)) {
            throw new RoleNotAllowedForCreationException(exceptionMessage);
        }
    }

    private void saveUserNew(User user) {
        validateAge(user.getBirthDate());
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

    private void validateUser(User user) {
        if (userPersistencePort.getByEmail(user.getEmail()).isPresent()) {
            throw new UserAlreadyExistException("Ya existe un usuario con ese correo electronico");
        }
        if (userPersistencePort.getByIdCardNumber(user.getIdCardNumber()).isPresent()) {
            throw new UserAlreadyExistException("Ya existe un usuario con ese documento de identidad");
        }
    }
}
