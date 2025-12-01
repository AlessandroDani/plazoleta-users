package com.pragma.powerup.domain.usecase;

import com.pragma.powerup.domain.api.IUserServicePort;
import com.pragma.powerup.domain.exception.DomainValidateException;
import com.pragma.powerup.domain.exception.UserNotAdultException;
import com.pragma.powerup.domain.model.Role;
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
    public void save(User user) {
        validateAge(user.getBirthDate());
        validateEmail(user.getEmail());
        validatePhoneNumber(user.getPhoneNumber());
        validateIdCardNumber(user.getIdCardNumber());
        String passwordEncrypt = passwordEncoderPort.encode(user.getPassword());
        user.setPassword(passwordEncrypt);
        Role ownerRole = rolePersistencePort.findByName("PROPIETARIO").
                orElseThrow(() -> new RuntimeException("El rol PROPIETARIO no está configurado o no existe."));
        user.setRole(ownerRole);
        userPersistencePort.save(user);
    }

    @Override
    public User getById(Long id) {
        return userPersistencePort.getById(id).orElseThrow(() -> new RuntimeException("Usuario no existe"));
    }

    private void validateAge(LocalDate date) {
        LocalDate today = LocalDate.now();
        Period period = Period.between(date, today);
        if (period.getYears() < 18) {
            throw new UserNotAdultException("El usuario debe ser mayor de edad");
        }
    }

    private void validatePhoneNumber(String phoneNumber) {
        if (phoneNumber.length() > 13) {
            throw new DomainValidateException("El número de telefono no puede ser mayor de 13 caracteres");
        }

        if (!phoneNumber.matches("^\\+?\\d+$")) {
            throw new DomainValidateException("Formato de telefono no válido");
        }
    }

    private void validateEmail(String email) {
        if (!email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$")) {
            throw new DomainValidateException("Formato de email no válido");
        }
    }

    private void validateIdCardNumber(String idCardNumber) {
        if (!idCardNumber.matches("^\\d+$")) {
            throw new DomainValidateException("El número de documento debe ser solo numeros");
        }
    }
}
