package com.pragma.powerup.application.handler;

import com.pragma.powerup.application.dto.request.UserRequestDto;
import com.pragma.powerup.application.dto.response.UserResponseDto;

public interface IUserHandler {
    void saveOwner(UserRequestDto userRequestDto);
    void saveEmployee(UserRequestDto userRequestDto);
    void saveClient(UserRequestDto userRequestDto);
    UserResponseDto getUserById(Long id);
    boolean hasUserRole(Long userId, String roleName);
}
