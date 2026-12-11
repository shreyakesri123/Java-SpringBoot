package com.cts.mapper;

import com.cts.config.ModelMapperConfig;
import com.cts.dto.UserRequestDTO;
import com.cts.dto.UserResponseDTO;
import com.cts.entity.User;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class UserMapperTest {
    private final UserMapper userMapper = new UserMapper(new ModelMapperConfig().modelMapper());

    @Test
    void mapsRequestToNewEntityWithoutId() {
        User user = userMapper.toEntity(new UserRequestDTO("demo", "demo@example.com"));
        assertNull(user.getId());
        assertEquals("demo", user.getUsername());
        assertEquals("demo@example.com", user.getEmail());
    }

    @Test
    void updatePreservesIdAndResponseContainsUpdatedData() {
        User user = new User();
        user.setId(42L);
        userMapper.updateEntity(user, new UserRequestDTO("updated", "updated@example.com"));
        UserResponseDTO response = userMapper.toResponseDTO(user);
        assertEquals(Long.valueOf(42L), response.getId());
        assertEquals("updated", response.getUsername());
        assertEquals("updated@example.com", response.getEmail());
    }
}
