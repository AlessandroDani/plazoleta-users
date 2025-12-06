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
        validateUser(user);
        String roleLog = tokenPort.getRoleFromToken();
        if (!"ROLE_ADMINISTRADOR".equals(roleLog)) {
            throw new RoleNotAllowedForCreationException("Solo un Administrador puede crear propietarios.");
        }
        Role ownerRole = rolePersistencePort.findByName("PROPIETARIO")
                .orElseThrow(RoleNotFoundException::new);
        user.setRole(ownerRole);
        saveUserNew(user);
    }

    @Override
    public void saveEmployee(User user) {
        validateUser(user);
        String roleLog = tokenPort.getRoleFromToken();
        if (!"ROLE_PROPIETARIO".equals(roleLog)) {
            throw new RoleNotAllowedForCreationException("Solo un Propietario puede crear empleados.");
        }

        Role ownerRole = rolePersistencePort.findByName("EMPLEADO")
                .orElseThrow(RoleNotFoundException::new);
        user.setRole(ownerRole);
        saveUserNew(user);
    }

    private void saveUserNew(User user) {
        validateAge(user.getBirthDate());
        String passwordEncrypt = passwordEncoderPort.encode(user.getPassword());
        user.setPassword(passwordEncrypt);
        userPersistencePort.save(user);
    }

    @Override
    public User getById(Long id) {
        return userPersistencePort.getById(id).orElseThrow(UserNotFoundException::new);
    }

    private void validateAge(LocalDate date) {
        LocalDate today = LocalDate.now();
        Period period = Period.between(date, today);
        if (period.getYears() < 18) {
            throw new UserNotAdultException();
        }
    }

    private void validateUser(User user){
        if(userPersistencePort.getByEmail(user.getEmail()).isPresent()) {
            throw new UserAlreadyExistException("Ya existe un usuario con ese correo electronico");
        }
        if(userPersistencePort.getByIdCardNumber(user.getIdCardNumber()).isPresent()) {
            throw new UserAlreadyExistException("Ya existe un usuario con ese documento de identidad");
        }
    }
}
