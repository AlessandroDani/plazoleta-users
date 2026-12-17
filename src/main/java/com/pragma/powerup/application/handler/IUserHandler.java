package com.pragma.powerup.application.handler;

import com.pragma.powerup.application.dto.request.UserRequestDto;
import com.pragma.powerup.application.dto.response.UserResponseDto;

public interface IUserHandler {
    UserResponseDto saveOwner(UserRequestDto userRequestDto);
    UserResponseDto saveEmployee(UserRequestDto userRequestDto);
    UserResponseDto saveClient(UserRequestDto userRequestDto);
    UserResponseDto getUserById(Long id);
    boolean hasUserRole(Long userId, String roleName);
}
