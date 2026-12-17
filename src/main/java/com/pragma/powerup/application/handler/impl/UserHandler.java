package com.pragma.powerup.application.handler.impl;

import com.pragma.powerup.application.dto.request.UserRequestDto;
import com.pragma.powerup.application.dto.response.UserResponseDto;
import com.pragma.powerup.application.handler.IUserHandler;
import com.pragma.powerup.application.mapper.IUserRequestMapper;
import com.pragma.powerup.application.mapper.IUserResponseMapper;
import com.pragma.powerup.domain.api.IUserServicePort;
import com.pragma.powerup.domain.model.User;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


@Service
@RequiredArgsConstructor
@Transactional
public class UserHandler implements IUserHandler {
    private final IUserServicePort userService;
    private final IUserRequestMapper userRequestMapper;
    private final IUserResponseMapper userResponseMapper;

    @Override
    public UserResponseDto saveOwner(UserRequestDto userRequestDto) {
        User user = userRequestMapper.toUser(userRequestDto);
        return userResponseMapper.toResponse(userService.saveOwner(user));
    }

    @Override
    public UserResponseDto saveEmployee(UserRequestDto userRequestDto) {
        User user = userRequestMapper.toUser(userRequestDto);
        return userResponseMapper.toResponse(userService.saveEmployee(user));
    }

    @Override
    public UserResponseDto saveClient(UserRequestDto userRequestDto) {
        User user = userRequestMapper.toUser(userRequestDto);
        return userResponseMapper.toResponse(userService.saveClient(user));
    }

    @Override
    public UserResponseDto getUserById(Long id) {
        User user = userService.getById(id);
        return userResponseMapper.toResponse(user);
    }

    @Override
    public boolean hasUserRole(Long userId, String roleName) {
        return userService.hasUserRole(userId, roleName);
    }
}
