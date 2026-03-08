package com.example.App.userControllers;

import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.App.Entities.User;
import com.example.App.UserServices.UserServiceContract;

@RestController
@RequestMapping("/api/users")
@CrossOrigin
public class UserController {

	UserServiceContract userService;

	public UserController(UserServiceContract userService) {
		super();
		this.userService = userService;
	}
	
	@PostMapping("/register")
	public ResponseEntity<?> requestUser(@RequestBody User user) {
		
		try {
			
		User registeredUser=userService.registerUser(user);
		return ResponseEntity.ok(Map.of("message","User Registered Successfully", "user",registeredUser));
		} catch (Exception e) {
			return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
		}
	}
}
