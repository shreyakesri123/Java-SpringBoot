package com.cts.mapper;

import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;

import com.cts.dto.UserRequestDTO;
import com.cts.dto.UserResponseDTO;
import com.cts.entity.User;

// Spring-managed mapper: no manual getter/setter copying is needed.
@Component
public class UserMapper {

    private final ModelMapper modelMapper;

    // Constructor injection of the bean defined in ModelMapperConfig.
    public UserMapper(ModelMapper modelMapper) {
        this.modelMapper = modelMapper;
    }

    // POST: creates a new User and copies matching properties from the request.
    public User toEntity(UserRequestDTO request) {
        return modelMapper.map(request, User.class);
    }

    // PUT: maps into the existing entity instead of creating a new entity.
    // The entity ID is preserved by the mapping configuration.
    public void updateEntity(User user, UserRequestDTO request) {
        modelMapper.map(request, user);
    }

    // Maps the entity to the response DTO before returning it to the client.
    public UserResponseDTO toResponseDTO(User user) {
        return modelMapper.map(user, UserResponseDTO.class);
    }
}
