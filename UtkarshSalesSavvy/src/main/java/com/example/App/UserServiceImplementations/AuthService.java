package com.example.App.UserServiceImplementations;

import java.nio.charset.StandardCharsets;

import java.security.Key;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import com.example.App.Entities.JWTToken;
import com.example.App.Entities.User;
import com.example.App.UserRepositiories.JWTTokenRepository;
import com.example.App.UserRepositiories.UserRepository;
import com.example.App.UserServices.AuthServiceContract;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;

@Service
public class AuthService implements AuthServiceContract {

	private final Key SIGNING_KEY;
	private final UserRepository userRepository;
	private final JWTTokenRepository jwtTokenRepository;
	private final BCryptPasswordEncoder passwordEncoder;
	@Autowired
	public AuthService(UserRepository userRepository, JWTTokenRepository jwtTokenRepository,
		@Value("${jwt.secret}")	String jwtSecret) {
		this.userRepository = userRepository;
		this.jwtTokenRepository = jwtTokenRepository;
		this.passwordEncoder= new BCryptPasswordEncoder();
	

if(jwtSecret.getBytes(StandardCharsets.UTF_8).length <64) {
	throw new IllegalArgumentException("JWT_SECREt in application properties should be 64 bytes log for HS512");
} else {
this.SIGNING_KEY = Keys.hmacShaKeyFor(jwtSecret.getBytes(StandardCharsets.UTF_8));
}
	}
	
@Override
public User authenticate(String username, String password) {
   User	user =userRepository.findByUsername(username)
		   .orElseThrow(()->new RuntimeException("Invalid Username or Password"));
		   
 if(!passwordEncoder.matches(password, user.getPassword())) {
	 throw new RuntimeException("Invalid Username or Password");
 }
	return user;

}
@Override
public String generateToken(User user) {
	
	String token;
	LocalDateTime now = LocalDateTime.now();
	JWTToken existingToken = jwtTokenRepository.findByUserId(user.getUserId());
	
	if(existingToken != null && now.isBefore(existingToken.getExpiresAt())) {
		token = existingToken.getToken();
	} else {
		token = generateNewToken(user);
		if(existingToken != null) {
			jwtTokenRepository.delete(existingToken);
		}
		saveToken(user, token);
	}
	return token;
}
@Override
public String generateNewToken(User user) {
	
	return Jwts.builder().setSubject(user.getUsername())
			.claim("role", user.getRole().name()).setIssuedAt(new Date())
			.setExpiration(new Date(System.currentTimeMillis() + 3600000))
			.signWith(SIGNING_KEY,SignatureAlgorithm.HS512).compact();
}
@Override
public void saveToken(User user, String token) {
	JWTToken jwtToken = new JWTToken(user, token, LocalDateTime.now().plusHours(1));
	jwtTokenRepository.save(jwtToken);
	
}

@Override
public boolean validateToken(String token) {
	
	try {
		System.err.println("Validating Token");
		
		//Parse and validate the token
		Jwts.parserBuilder()
		.setSigningKey(SIGNING_KEY)
		.build().parseClaimsJws(token);
		
		// Check if the token exists in database and is not expired
		
		Optional<JWTToken> jwtToken = jwtTokenRepository.findByToken(token);
		if(jwtToken.isPresent()) {
			System.err.println("Token Expiry:" +jwtToken.get().getExpiresAt());
			System.err.println("Current Time:" +LocalDateTime.now());
			return jwtToken.get().getExpiresAt().isAfter(LocalDateTime.now());
		}
		return false;
	} catch (Exception e) {
		System.err.println("Token Validation failed:" + e.getMessage());
		return false;	
	}
	
}

@Override
public String extractUsername(String token) {
	
	return Jwts.parserBuilder()
			.setSigningKey(SIGNING_KEY)
			.build().parseClaimsJws(token)
			.getBody().getSubject();
}

@Override
public void logout(User user) {

    int userId = user.getUserId();

    // Retrieve the JWT token associated with the user
    JWTToken token = jwtTokenRepository.findByUserId(userId);

    // If a token exists, delete it from the repository
    if (token != null) {
        jwtTokenRepository.deleteByUserId(userId);
    }
}


}		
	

