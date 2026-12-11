package com.cts.service;

import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.cts.dto.UserRequestDTO;
import com.cts.dto.UserResponseDTO;
import com.cts.entity.User;
import com.cts.exception.UserNotFoundException;
import com.cts.mapper.UserMapper;
import com.cts.repository.UserRepository;

@Service
public class UserService {
	private final UserRepository userRepository;
	private final UserMapper userMapper;

	// Spring injects both the repository and the ModelMapper-backed mapper.
	public UserService(UserRepository userRepository, UserMapper userMapper) {
		this.userRepository = userRepository;
		this.userMapper = userMapper;
	}

	@Transactional(readOnly = true)
	public List<UserResponseDTO> getAllUsers() {
		return userRepository.findAll().stream().map(userMapper::toResponseDTO).toList();
	}

	@Transactional(readOnly = true)
	public UserResponseDTO getUserById(Long id) {
		return userMapper.toResponseDTO(findUser(id));
	}

	@Transactional
	public UserResponseDTO saveUser(UserRequestDTO request) {
		// Convert the Request DTO into a User Entity using ModelMapper.
		User user = userMapper.toEntity(request);

		// Save the User Entity into the database using Spring Data JPA.
		// The returned entity contains the generated ID.
		User savedUser = userRepository.save(user);

		// Convert the saved User Entity into a Response DTO
		// using ModelMapper and return it to the controller.
		return userMapper.toResponseDTO(savedUser);
	}

	@Transactional
	public UserResponseDTO updateUser(Long id, UserRequestDTO request) {
		User existing = findUser(id);
		userMapper.updateEntity(existing, request);
		return userMapper.toResponseDTO(userRepository.save(existing));
	}

	@Transactional
	public void deleteUserById(Long id) {
		userRepository.delete(findUser(id));
	}

	private User findUser(Long id) {
		return userRepository.findById(id).orElseThrow(() -> new UserNotFoundException(id));
	}
}
