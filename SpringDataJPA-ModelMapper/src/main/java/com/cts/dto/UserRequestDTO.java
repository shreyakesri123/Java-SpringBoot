package com.cts.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

// Input for POST and PUT. The client cannot set the entity ID through this DTO.
public class UserRequestDTO {
	
	@NotBlank(message = "Username is required")
	@Size(max = 255, message = "Username must not exceed 255 characters")
	private String username;

	@NotBlank(message = "Email is required")
	@Email(message = "Enter a valid email address")
	@Size(max = 255, message = "Email must not exceed 255 characters")
	private String email;

	public UserRequestDTO() {
	}

	public UserRequestDTO(String username, String email) {
		this.username = username;
		this.email = email;
	}

	public String getUsername() {
		return username;
	}

	public void setUsername(String username) {
		this.username = username;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}
}
