package com.example.App.AdminServiceImplementation;

import java.util.Optional;

import org.springframework.stereotype.Service;

import com.example.App.AdminServiceContract.AdminUserServiceContract;
import com.example.App.Entities.Role;
import com.example.App.Entities.User;
import com.example.App.UserRepositiories.JWTTokenRepository;
import com.example.App.UserRepositiories.UserRepository;

import jakarta.transaction.Transactional;

@Service
public class AdminUserService implements AdminUserServiceContract {

	private final UserRepository userRepository;
	private final JWTTokenRepository jwtTokenRepository;

	public AdminUserService(UserRepository userRepository, JWTTokenRepository jwtTokenRepository) {
		this.userRepository = userRepository;
		this.jwtTokenRepository = jwtTokenRepository;
	}

	@Transactional
	@Override
	public User modifyUser(Integer userId, String username, String email, String role) {
		   Optional<User> userOptional = userRepository.findById(userId);
	        if (userOptional.isEmpty()) {
	            throw new IllegalArgumentException("User not found");
	        }

	        User existingUser = userOptional.get();

	        // Update username
	        if (username != null && !username.isEmpty()) {
	            existingUser.setUsername(username);
	        }

	        // Update email
	        if (email != null && !email.isEmpty()) {
	            existingUser.setEmail(email);
	        }
	        if (role != null && !role.isEmpty()) {
	            try {
	                existingUser.setRole(Role.valueOf(role.toUpperCase()));
	            } catch (IllegalArgumentException e) {
	                throw new IllegalArgumentException("Invalid role: " + role);
	            }
	        }

	        // Delete associated JWT tokens (force re-login after role change)
	        jwtTokenRepository.deleteByUserId(userId);

	        // Save updated user
	        return userRepository.save(existingUser);
	    }

	

	@Override
	public User getUserById(Integer userId) {
		   return userRepository.findById(userId)
	                .orElseThrow(() -> new IllegalArgumentException("User not found"));
	    }
	}

	
