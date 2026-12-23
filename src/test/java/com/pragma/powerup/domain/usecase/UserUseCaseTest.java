package com.pragma.powerup.domain.usecase;

import com.pragma.powerup.domain.exception.BusinessRuleException;
import com.pragma.powerup.domain.exception.ConflictException;
import com.pragma.powerup.domain.exception.ErrorMessage;
import com.pragma.powerup.domain.exception.NotFoundException;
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
    private User testClientUser;
    private Role ownerRole;
    private Role employeeRole;
    private Role clientRole;

    private static final String OWNER = "PROPIETARIO";
    private static final String EMPLOYEE = "EMPLEADO";
    private static final String CUSTOMER = "CLIENTE";

    @BeforeEach
    void setUp() {
        ownerRole = new Role(2L, OWNER, "Dueño de un restaurante");
        employeeRole = new Role(3L, EMPLOYEE, "Empleado de un restaurante");
        clientRole = new Role(4L, CUSTOMER, "Cliente de restaurante");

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

        testClientUser = User.builder()
                .id(null)
                .name("Carlos")
                .lastName("Gomez")
                .idCardNumber("11223344")
                .phoneNumber("3105559876")
                .birthDate(LocalDate.now().minusYears(15))
                .email("client@pragma.com")
                .password("ClientPass123*")
                .build();
    }

    @Test
    @DisplayName("Debería guardar un propietario exitosamente y devolverlo con su id")
    void saveOwner_Success() {
        when(userPersistencePort.existsByEmail(anyString())).thenReturn(false);
        when(userPersistencePort.existsByIdCardNumber(anyString())).thenReturn(false);
        when(rolePersistencePort.findByName(OWNER)).thenReturn(Optional.of(ownerRole));
        when(passwordEncoderPort.encode(anyString())).thenReturn("hashedPassword");

        User savedOwner = User.builder().id(14L).build();
        when(userPersistencePort.save(testOwnerUser)).thenReturn(savedOwner);

        User result = userUseCase.saveOwner(testOwnerUser);

        assertEquals(14L, result.getId());
        verify(rolePersistencePort).findByName(OWNER);
        verify(passwordEncoderPort).encode("Password123*");
        verify(userPersistencePort).save(testOwnerUser);
        assertEquals(ownerRole, testOwnerUser.getRole());
    }

    @Test
    @DisplayName("Debería guardar un empleado exitosamente y devolverlo con su id")
    void saveEmployee_Success() {
        when(userPersistencePort.existsByEmail(anyString())).thenReturn(false);
        when(userPersistencePort.existsByIdCardNumber(anyString())).thenReturn(false);
        when(rolePersistencePort.findByName(EMPLOYEE)).thenReturn(Optional.of(employeeRole));
        when(passwordEncoderPort.encode(anyString())).thenReturn("hashedPassword");

        User savedEmployee = User.builder().id(15L).build();
        when(userPersistencePort.save(testEmployeeUser)).thenReturn(savedEmployee);

        User result = userUseCase.saveEmployee(testEmployeeUser);

        assertEquals(15L, result.getId());
        verify(rolePersistencePort).findByName(EMPLOYEE);
        verify(passwordEncoderPort).encode("Password123*");
        verify(userPersistencePort).save(testEmployeeUser);
        assertEquals(employeeRole, testEmployeeUser.getRole());
    }

    @Test
    @DisplayName("Debería lanzar ConflictException EMAIL_ALREADY_IN_USE si el email ya está registrado")
    void saveUser_ThrowsIfEmailExists() {
        when(userPersistencePort.existsByEmail(testOwnerUser.getEmail())).thenReturn(true);

        ConflictException exception = assertThrows(ConflictException.class, () ->
                userUseCase.saveOwner(testOwnerUser)
        );
        assertEquals(ErrorMessage.EMAIL_ALREADY_IN_USE, exception.getError());
        assertEquals("Ya existe un usuario con el correo " + testOwnerUser.getEmail() + ".", exception.getMessage());
        verify(userPersistencePort, never()).existsByIdCardNumber(anyString());
        verify(userPersistencePort, never()).save(any(User.class));
    }

    @Test
    @DisplayName("Debería lanzar ConflictException ID_CARD_NUMBER_ALREADY_IN_USE si el documento ya está registrado")
    void saveUser_ThrowsIfIdCardNumberExists() {
        when(userPersistencePort.existsByEmail(testOwnerUser.getEmail())).thenReturn(false);
        when(userPersistencePort.existsByIdCardNumber(testOwnerUser.getIdCardNumber())).thenReturn(true);

        ConflictException exception = assertThrows(ConflictException.class, () ->
                userUseCase.saveOwner(testOwnerUser)
        );
        assertEquals(ErrorMessage.ID_CARD_NUMBER_ALREADY_IN_USE, exception.getError());
        verify(userPersistencePort, never()).save(any(User.class));
    }

    @Test
    @DisplayName("Debería lanzar BusinessRuleException USER_NOT_ADULT si el usuario es menor de 18 años")
    void saveUser_ThrowsIfUserIsNotAdult() {

        BusinessRuleException exception = assertThrows(BusinessRuleException.class, () ->
                userUseCase.saveOwner(testUserNotAdult)
        );
        assertEquals(ErrorMessage.USER_NOT_ADULT, exception.getError());
        verify(passwordEncoderPort, never()).encode(anyString());
        verify(userPersistencePort, never()).save(any(User.class));
    }

    @Test
    @DisplayName("Debería lanzar IllegalStateException si el rol objetivo (PROPIETARIO) no existe en BBDD")
    void saveUser_ThrowsRoleNotFoundException() {
        when(userPersistencePort.existsByEmail(anyString())).thenReturn(false);
        when(userPersistencePort.existsByIdCardNumber(anyString())).thenReturn(false);
        when(rolePersistencePort.findByName(OWNER)).thenReturn(Optional.empty());

        assertThrows(IllegalStateException.class, () ->
                userUseCase.saveOwner(testOwnerUser)
        );
        verify(userPersistencePort, never()).save(any(User.class));
    }

    @Test
    @DisplayName("Debería guardar un cliente exitosamente y devolverlo con su id")
    void saveClient_Success() {
        when(userPersistencePort.existsByEmail(anyString())).thenReturn(false);
        when(userPersistencePort.existsByIdCardNumber(anyString())).thenReturn(false);
        when(rolePersistencePort.findByName(CUSTOMER)).thenReturn(Optional.of(clientRole));
        when(passwordEncoderPort.encode(anyString())).thenReturn("hashedPassword");

        User savedClient = User.builder().id(16L).build();
        when(userPersistencePort.save(testClientUser)).thenReturn(savedClient);

        User result = userUseCase.saveClient(testClientUser);

        assertEquals(16L, result.getId());
        verify(rolePersistencePort).findByName(CUSTOMER);
        verify(passwordEncoderPort).encode("ClientPass123*");
        verify(userPersistencePort).save(testClientUser);
        assertEquals(clientRole, testClientUser.getRole());


        assertEquals(LocalDate.now().minusYears(15), testClientUser.getBirthDate());
    }

    @Test
    @DisplayName("CLIENTE: Debería lanzar IllegalStateException si el rol CLIENTE no existe en BBDD")
    void saveClient_ThrowsRoleNotFoundException() {

        when(userPersistencePort.existsByEmail(anyString())).thenReturn(false);
        when(userPersistencePort.existsByIdCardNumber(anyString())).thenReturn(false);
        when(rolePersistencePort.findByName(CUSTOMER)).thenReturn(Optional.empty());

        assertThrows(IllegalStateException.class, () ->
                userUseCase.saveClient(testClientUser)
        );
        verify(userPersistencePort, never()).save(any(User.class));
    }

    @Test
    @DisplayName("Debería lanzar NotFoundException USER_NOT_FOUND con el id en el mensaje si el usuario no existe")
    void getById_ThrowsIfUserDoesNotExist() {
        when(userPersistencePort.getById(99L)).thenReturn(Optional.empty());

        NotFoundException exception = assertThrows(NotFoundException.class, () ->
                userUseCase.getById(99L)
        );
        assertEquals(ErrorMessage.USER_NOT_FOUND, exception.getError());
        assertEquals("El usuario con id 99 no existe.", exception.getMessage());
    }

    @Test
    @DisplayName("Debería lanzar NotFoundException USER_NOT_FOUND al validar el rol de un usuario que no existe")
    void hasUserRole_ThrowsIfUserDoesNotExist() {
        when(userPersistencePort.getById(99L)).thenReturn(Optional.empty());

        NotFoundException exception = assertThrows(NotFoundException.class, () ->
                userUseCase.hasUserRole(99L, OWNER)
        );
        assertEquals(ErrorMessage.USER_NOT_FOUND, exception.getError());
    }
}
