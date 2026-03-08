package com.example.App.userControllers;

import java.util.HashMap;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.App.Entities.LoginRequest;
import com.example.App.Entities.User;
import com.example.App.UserServices.AuthServiceContract;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin (origins = "http://localhost:5173", allowCredentials = "true")

public class AuthController {

	private final AuthServiceContract authService;

	public AuthController(AuthServiceContract authService) {
		super();
		this.authService = authService;
	}
	
	@PostMapping("/login")
	public ResponseEntity<?> login(@RequestBody LoginRequest loginrequest, HttpServletResponse response) {
		
		try {
			User user = authService.authenticate(loginrequest.getUsername(), loginrequest.getPassword());
			String token = authService.generateToken(user);
			
			ResponseCookie cookie = ResponseCookie.from("authToken", token).httpOnly(true).secure(false).path("/")
					.maxAge(3600).sameSite("lax").build();

			response.addHeader("Set-Cookie", cookie.toString());
			
			Map<String, Object> responseBody = new HashMap<>();
			responseBody.put("message", "Login Successful");
			responseBody.put("role", user.getRole().name());
			responseBody.put("username",user.getUsername());
			
			return ResponseEntity.ok(responseBody);
			
		} catch (Exception e) {
			return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", e.getMessage()));
		}
	}
	
	@PostMapping("/logout")
	public ResponseEntity<Map<String, String>> logout(HttpServletRequest request,
	                                                  HttpServletResponse response) {
	    try {

	        // Retrieve authenticated user from the request
	        User user = (User) request.getAttribute("authenticateduser");

	        // Delegate logout operation to the service layer
	        authService.logout(user);

	        // Clear the authentication token cookie
	        Cookie cookie = new Cookie("authToken", null);
	        cookie.setHttpOnly(true);
	        cookie.setMaxAge(0);
	        cookie.setPath("/");
	        response.addCookie(cookie);

	        // Success response
	        Map<String, String> responseBody = new HashMap<>();
	        responseBody.put("message", "Logout successful");

	        return ResponseEntity.ok(responseBody);

	    } catch (RuntimeException e) {

	        // Error response
	        Map<String, String> errorResponse = new HashMap<>();
	        errorResponse.put("message", "Logout failed");

	        return ResponseEntity.status(500).body(errorResponse);
	    }
	}
}
