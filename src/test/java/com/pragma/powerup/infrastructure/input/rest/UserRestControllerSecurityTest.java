package com.pragma.powerup.infrastructure.input.rest;

import com.pragma.powerup.application.dto.response.UserResponseDto;
import com.pragma.powerup.application.handler.IUserHandler;
import com.pragma.powerup.domain.api.IUserServicePort;
import com.pragma.powerup.domain.model.RoleEnum;
import com.pragma.powerup.infrastructure.out.jpa.security.config.AuthExceptionEntryPoint;
import com.pragma.powerup.infrastructure.out.jpa.security.config.CustomAccessDeniedHandler;
import com.pragma.powerup.infrastructure.out.jpa.security.config.CustomUserDetails;
import com.pragma.powerup.infrastructure.out.jpa.security.config.JwtFilter;
import com.pragma.powerup.infrastructure.out.jpa.security.config.JwtUtil;
import com.pragma.powerup.infrastructure.out.jpa.security.config.UserAccessPolicy;
import com.pragma.powerup.infrastructure.out.jpa.security.config.WebSecurityConfig;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import java.util.List;

import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(UserRestController.class)
@Import({WebSecurityConfig.class, JwtFilter.class, AuthExceptionEntryPoint.class,
        CustomAccessDeniedHandler.class, UserAccessPolicy.class})
class UserRestControllerSecurityTest {

    private static final String TOKEN = "token-de-prueba";
    private static final String EMAIL = "usuario@test.com";
    private static final Long OWN_ID = 10L;
    private static final Long OTHER_ID = 20L;

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private IUserHandler userHandler;

    @MockBean
    private IUserServicePort userServicePort;

    @MockBean
    private JwtUtil jwtUtil;

    @MockBean
    private UserDetailsService userDetailsService;

    @BeforeEach
    void setUp() {
        when(userHandler.getUserById(anyLong())).thenReturn(new UserResponseDto());
    }

    @Test
    @DisplayName("Un cliente puede consultar su propio usuario")
    void getUserById_ClientReadsHimself_ReturnsOk() throws Exception {
        authenticateAs(RoleEnum.CLIENT, OWN_ID);

        getUser(OWN_ID).andExpect(status().isOk());
    }

    @Test
    @DisplayName("Un cliente no puede consultar a otro usuario")
    void getUserById_ClientReadsAnotherUser_ReturnsForbidden() throws Exception {
        authenticateAs(RoleEnum.CLIENT, OWN_ID);

        getUser(OTHER_ID).andExpect(status().isForbidden());
        verify(userHandler, never()).getUserById(anyLong());
    }

    @Test
    @DisplayName("Un propietario puede consultar su propio usuario")
    void getUserById_OwnerReadsHimself_ReturnsOk() throws Exception {
        authenticateAs(RoleEnum.OWNER, OWN_ID);

        getUser(OWN_ID).andExpect(status().isOk());
    }

    @Test
    @DisplayName("Un propietario no puede consultar a otro usuario")
    void getUserById_OwnerReadsAnotherUser_ReturnsForbidden() throws Exception {
        authenticateAs(RoleEnum.OWNER, OWN_ID);

        getUser(OTHER_ID).andExpect(status().isForbidden());
        verify(userHandler, never()).getUserById(anyLong());
    }

    @Test
    @DisplayName("Un empleado puede consultar a otro usuario (el cliente del pedido)")
    void getUserById_EmployeeReadsAnotherUser_ReturnsOk() throws Exception {
        authenticateAs(RoleEnum.EMPLOYEE, OWN_ID);

        getUser(OTHER_ID).andExpect(status().isOk());
    }

    @Test
    @DisplayName("Un administrador puede consultar a cualquier usuario")
    void getUserById_AdminReadsAnotherUser_ReturnsOk() throws Exception {
        authenticateAs(RoleEnum.ADMIN, OWN_ID);

        getUser(OTHER_ID).andExpect(status().isOk());
    }

    @Test
    @DisplayName("Sin token se responde 401")
    void getUserById_WithoutToken_ReturnsUnauthorized() throws Exception {
        mockMvc.perform(get("/api/usuarios/{id}", OTHER_ID))
                .andExpect(status().isUnauthorized());
        verify(userHandler, never()).getUserById(anyLong());
    }

    private void authenticateAs(RoleEnum role, Long userId) {
        String roleName = "ROLE_" + role.getDbName();
        when(jwtUtil.isValid(TOKEN)).thenReturn(true);
        when(jwtUtil.getUsername(TOKEN)).thenReturn(EMAIL);
        when(userDetailsService.loadUserByUsername(EMAIL)).thenReturn(new CustomUserDetails(
                EMAIL, "hash", List.of(new SimpleGrantedAuthority(roleName)), userId, roleName));
    }

    private ResultActions getUser(Long id) throws Exception {
        return mockMvc.perform(get("/api/usuarios/{id}", id)
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + TOKEN));
    }
}
