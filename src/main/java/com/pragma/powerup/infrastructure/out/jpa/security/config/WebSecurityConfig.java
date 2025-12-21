package com.pragma.powerup.infrastructure.out.jpa.security.config;

import com.pragma.powerup.domain.model.RoleEnum;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class WebSecurityConfig {

    private final JwtFilter jwtFilter;
    private final AuthExceptionEntryPoint authExceptionEntryPoint;
    private final CustomAccessDeniedHandler customAccessDeniedHandler;

    private static final String ADMIN = RoleEnum.ADMIN.getDbName();
    private static final String OWNER = RoleEnum.OWNER.getDbName();
    private static final String EMPLOYEE = RoleEnum.EMPLOYEE.getDbName();

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                .csrf().disable()
                .cors().and()
                .sessionManagement().sessionCreationPolicy(SessionCreationPolicy.STATELESS).and()
                .exceptionHandling()
                .authenticationEntryPoint(authExceptionEntryPoint)
                .accessDeniedHandler(customAccessDeniedHandler)
                .and()
                .authorizeRequests()
                .antMatchers(HttpMethod.POST, "/api/auth/**").permitAll()
                .antMatchers(HttpMethod.POST, "/api/usuarios/clientes").permitAll()
                .antMatchers(HttpMethod.GET, "/api/usuarios/{id}").hasAnyRole(ADMIN, OWNER, EMPLOYEE)
                .antMatchers(HttpMethod.GET, "/api/usuarios/check-role/{userId}/{roleName}").hasAnyRole(ADMIN,OWNER)
                .antMatchers(HttpMethod.POST, "/api/usuarios/propietarios").hasRole(ADMIN)
                .antMatchers(HttpMethod.POST, "/api/usuarios/empleados").hasRole(OWNER)
                .antMatchers("/swagger-ui.html", "/swagger-ui/**", "/v3/api-docs/**").permitAll()
                .anyRequest()
                .authenticated()
                .and()
                .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration configuration) throws Exception {
        return configuration.getAuthenticationManager();
    }
}
