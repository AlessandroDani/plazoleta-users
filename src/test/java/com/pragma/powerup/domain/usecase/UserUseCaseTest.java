package com.pragma.powerup.domain.usecase;

import com.pragma.powerup.domain.exception.DomainValidateException;
import com.pragma.powerup.domain.exception.UserNotAdultException;
import com.pragma.powerup.domain.model.Role;
import com.pragma.powerup.domain.model.User;
import com.pragma.powerup.domain.spi.IPasswordEncoderPort;
import com.pragma.powerup.domain.spi.IRolePersistencePort;
import com.pragma.powerup.domain.spi.IUserPersistencePort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Optional;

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

    private User testUser;
    private Role testRole;
    private User testUserNotAdult;
    private User testUserLongPassword;
    private User testUserInvalidPhone;
    private User testUserInvalidEmail;

    @BeforeEach
    void setUp() {
        testRole = new Role(2L, "PROPIETARIO", "Dueño de un restaurante");
        testUser = User.builder()
                .id(null)
                .name("Alex")
                .lastName("Martinez")
                .idCardNumber("12345678")
                .phoneNumber("3105551234")
                .birthDate(LocalDate.of(2001, 10, 1))
                .email("test@pragma.com")
                .password("Password123*")
                .role(null)
                .build();

        testUserNotAdult = User.builder()
                .id(null)
                .name("Alex")
                .lastName("Martinez")
                .idCardNumber("12345678")
                .phoneNumber("3105551234")
                .birthDate(LocalDate.of(2010, 10, 1))
                .email("test@pragma.com")
                .password("Password123*")
                .role(null)
                .build();

        testUserLongPassword = User.builder()
                .id(null).name("Alex").lastName("Martinez").idCardNumber("12345678")
                .phoneNumber("3105551234").birthDate(LocalDate.now().minusYears(30))
                .email("test@pragma.com")
                .password("ContrasenaLarga1234")
                .role(null)
                .build();

        testUserInvalidPhone = User.builder()
                .id(null).name("Alex").lastName("Martinez").idCardNumber("12345678")
                .birthDate(LocalDate.now().minusYears(30)).email("test@pragma.com")
                .password("Password123*")
                .phoneNumber("310555123A")
                .role(null)
                .build();

        testUserInvalidEmail = User.builder()
                .id(null).name("Alex").lastName("Martinez").idCardNumber("12345678")
                .phoneNumber("3105551234").birthDate(LocalDate.now().minusYears(30))
                .password("Password123*")
                .email("testpragmacom")
                .role(null)
                .build();
    }

    @Test
    void saveEncodePassword() {
        when(rolePersistencePort.findByName(anyString())).thenReturn(Optional.of(testRole));
        when(passwordEncoderPort.encode(any(String.class))).thenReturn("hashedPassword");

        userUseCase.save(testUser);

        verify(passwordEncoderPort, times(1)).encode("Password123*");

        verifyNoMoreInteractions(passwordEncoderPort);
    }

    @Test
    void saveExceptionUserIsNotAdult(){
        assertThrows(UserNotAdultException.class, () ->
            userUseCase.save(testUserNotAdult)
        );
        verify(rolePersistencePort, never()).findByName(anyString());
        verify(passwordEncoderPort, never()).encode(anyString());
        verify(userPersistencePort, never()).save(any(User.class));
    }

    @Test
    void saveShouldFindAndAssignRole(){
        when(rolePersistencePort.findByName("PROPIETARIO")).thenReturn(Optional.of(testRole));
        when(passwordEncoderPort.encode(any(String.class))).thenReturn("hashedPassword");

        userUseCase.save(testUser);

        verify(rolePersistencePort, times(1)).findByName("PROPIETARIO");
    }

    @Test
    void saveShouldThrowExceptionWhenPasswordIsTooLong() {
        when(rolePersistencePort.findByName(anyString())).thenReturn(Optional.of(testRole));
        when(passwordEncoderPort.encode(any(String.class))).thenReturn("hashedPassword");

        assertThrows(DomainValidateException.class, () ->
            userUseCase.save(testUserLongPassword)
        );

        verify(rolePersistencePort, never()).findByName(anyString());
        verify(userPersistencePort, never()).save(any(User.class));
    }

    @Test
    void saveShouldThrowExceptionWhenPhoneNumberContainsLetters() {
        when(rolePersistencePort.findByName(anyString())).thenReturn(Optional.of(testRole));
        when(passwordEncoderPort.encode(any(String.class))).thenReturn("hashedPassword");

        assertThrows(DomainValidateException.class, () ->
            userUseCase.save(testUserInvalidPhone)
        );

        verify(rolePersistencePort, never()).findByName(anyString());
    }

    @Test
    void saveShouldThrowExceptionWhenEmailFormatIsInvalid() {
        assertThrows(DomainValidateException.class, () ->
            userUseCase.save(testUserInvalidEmail)
        );

        verify(rolePersistencePort, never()).findByName(anyString());
    }




}
