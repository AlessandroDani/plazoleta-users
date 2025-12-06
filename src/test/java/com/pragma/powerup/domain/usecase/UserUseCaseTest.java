package com.pragma.powerup.domain.usecase;

import com.pragma.powerup.domain.exception.RoleNotFoundException;
import com.pragma.powerup.domain.exception.UserAlreadyExistException;
import com.pragma.powerup.domain.exception.UserNotAdultException;
import com.pragma.powerup.domain.model.Role;
import com.pragma.powerup.domain.model.User;
import com.pragma.powerup.domain.spi.IPasswordEncoderPort;
import com.pragma.powerup.domain.spi.IRolePersistencePort;
import com.pragma.powerup.domain.spi.IUserPersistencePort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;


@ExtendWith(MockitoExtension.class)
class UserUseCaseTest {

    @Mock
    private IUserPersistencePort userPersistencePort;
    @Mock
    private IRolePersistencePort rolePersistencePort;
    @Mock
    private IPasswordEncoderPort passwordEncoderPort;

    @InjectMocks
    private UserUseCase userUseCase;

    private User testOwnerUser;
    private User testEmployeeUser;
    private User testUserNotAdult;
    private Role ownerRole;
    private Role employeeRole;

    private final String PROPIETARIO_ROLE_NAME = "PROPIETARIO";
    private final String EMPLEADO_ROLE_NAME = "EMPLEADO";

    @BeforeEach
    void setUp() {
        ownerRole = new Role(2L, PROPIETARIO_ROLE_NAME, "Dueño de un restaurante");
        employeeRole = new Role(3L, EMPLEADO_ROLE_NAME, "Empleado de un restaurante");

        testOwnerUser = User.builder()
                .id(null)
                .name("Alex")
                .lastName("Martinez")
                .idCardNumber("12345678")
                .phoneNumber("3105551234")
                .birthDate(LocalDate.now().minusYears(20))
                .email("owner@pragma.com")
                .password("Password123*")
                .build();

        testEmployeeUser = User.builder()
                .id(null)
                .name("Alex")
                .lastName("Martinez")
                .idCardNumber("87654321")
                .phoneNumber("3105551234")
                .birthDate(LocalDate.now().minusYears(20))
                .email("employee@pragma.com")
                .password("Password123*")
                .build();

        testUserNotAdult = User.builder()
                .id(null)
                .name("Alex")
                .lastName("Martinez")
                .idCardNumber("00000000")
                .phoneNumber("3105551234")
                .birthDate(LocalDate.now().minusYears(17))
                .email("minor@pragma.com")
                .email("employee@pragma.com")
                .build();
    }

    @Test
    @DisplayName("Debería guardar un propietario exitosamente")
    void saveOwner_Success() {
        when(userPersistencePort.getByEmail(anyString())).thenReturn(Optional.empty());
        when(userPersistencePort.getByIdCardNumber(anyString())).thenReturn(Optional.empty());
        when(rolePersistencePort.findByName(PROPIETARIO_ROLE_NAME)).thenReturn(Optional.of(ownerRole));
        when(passwordEncoderPort.encode(anyString())).thenReturn("hashedPassword");

        userUseCase.saveOwner(testOwnerUser);

        verify(rolePersistencePort).findByName(PROPIETARIO_ROLE_NAME);
        verify(passwordEncoderPort).encode("Password123*");
        verify(userPersistencePort).save(testOwnerUser);
        assertEquals(ownerRole, testOwnerUser.getRole());
    }

    @Test
    @DisplayName("Debería guardar un empleado exitosamente")
    void saveEmployee_Success() {
        when(userPersistencePort.getByEmail(anyString())).thenReturn(Optional.empty());
        when(userPersistencePort.getByIdCardNumber(anyString())).thenReturn(Optional.empty());
        when(rolePersistencePort.findByName(EMPLEADO_ROLE_NAME)).thenReturn(Optional.of(employeeRole));
        when(passwordEncoderPort.encode(anyString())).thenReturn("hashedPassword");

        userUseCase.saveEmployee(testEmployeeUser);

        verify(rolePersistencePort).findByName(EMPLEADO_ROLE_NAME);
        verify(passwordEncoderPort).encode("Password123*");
        verify(userPersistencePort).save(testEmployeeUser);
        assertEquals(employeeRole, testEmployeeUser.getRole());
    }

    @Test
    @DisplayName("Debería lanzar UserAlreadyExistException si el email ya está registrado")
    void saveUser_ThrowsIfEmailExists() {
        when(userPersistencePort.getByEmail(testOwnerUser.getEmail())).thenReturn(Optional.of(User.builder().build()));

        assertThrows(UserAlreadyExistException.class, () ->
                userUseCase.saveOwner(testOwnerUser)
        );
        verify(userPersistencePort, never()).getByIdCardNumber(anyString());
        verify(userPersistencePort, never()).save(any(User.class));
    }

    @Test
    @DisplayName("Debería lanzar UserAlreadyExistException si el documento ya está registrado")
    void saveUser_ThrowsIfIdCardNumberExists() {
        when(userPersistencePort.getByEmail(testOwnerUser.getEmail())).thenReturn(Optional.empty());
        when(userPersistencePort.getByIdCardNumber(testOwnerUser.getIdCardNumber())).thenReturn(Optional.of(User.builder().build()));

        assertThrows(UserAlreadyExistException.class, () ->
                userUseCase.saveOwner(testOwnerUser)
        );
        verify(userPersistencePort, never()).save(any(User.class));
    }

    @Test
    @DisplayName("Debería lanzar UserNotAdultException si el usuario es menor de 18 años")
    void saveUser_ThrowsIfUserIsNotAdult() {
        when(userPersistencePort.getByEmail(anyString())).thenReturn(Optional.empty());
        when(userPersistencePort.getByIdCardNumber(anyString())).thenReturn(Optional.empty());
        when(rolePersistencePort.findByName(PROPIETARIO_ROLE_NAME)).thenReturn(Optional.of(ownerRole));

        assertThrows(UserNotAdultException.class, () ->
                userUseCase.saveOwner(testUserNotAdult)
        );
        verify(passwordEncoderPort, never()).encode(anyString());
        verify(userPersistencePort, never()).save(any(User.class));
    }

    @Test
    @DisplayName("Debería lanzar RoleNotFoundException si el rol objetivo (PROPIETARIO) no existe en BBDD")
    void saveUser_ThrowsRoleNotFoundException() {
        when(userPersistencePort.getByEmail(anyString())).thenReturn(Optional.empty());
        when(userPersistencePort.getByIdCardNumber(anyString())).thenReturn(Optional.empty());
        when(rolePersistencePort.findByName(PROPIETARIO_ROLE_NAME)).thenReturn(Optional.empty());

        assertThrows(RoleNotFoundException.class, () ->
                userUseCase.saveOwner(testOwnerUser)
        );
        verify(userPersistencePort, never()).save(any(User.class));
    }
}
