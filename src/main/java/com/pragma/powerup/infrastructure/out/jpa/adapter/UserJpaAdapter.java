package com.pragma.powerup.infrastructure.out.jpa.adapter;

import com.pragma.powerup.domain.model.User;
import com.pragma.powerup.domain.spi.IUserPersistencePort;
import com.pragma.powerup.infrastructure.exception.UserAlreadyExistException;
import com.pragma.powerup.infrastructure.out.jpa.entity.UserEntity;
import com.pragma.powerup.infrastructure.out.jpa.mapper.IUserEntityMapper;
import com.pragma.powerup.infrastructure.out.jpa.repository.IUserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class UserJpaAdapter implements IUserPersistencePort {

    private final IUserRepository userRepository;
    private final IUserEntityMapper userEntityMapper;


    @Override
    public void save(User user) {
        if(userRepository.findByIdCardNumber(user.getIdCardNumber()).isPresent()){
            throw new UserAlreadyExistException("Usuario con el documento de identidad  " + user.getIdCardNumber() + " ya existe");
        }
        UserEntity userEntity = userEntityMapper.toEntity(user);
        userRepository.save(userEntity);
    }
}
