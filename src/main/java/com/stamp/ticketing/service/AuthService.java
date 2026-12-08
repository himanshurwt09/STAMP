package com.stamp.ticketing.service;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.stamp.ticketing.dto.AuthResponse;
import com.stamp.ticketing.dto.LoginRequest;
import com.stamp.ticketing.dto.RegisterRequest;
import com.stamp.ticketing.entity.User;
import com.stamp.ticketing.repository.UserRepository;
import com.stamp.ticketing.security.JwtTokenProvider;

@Service
public class AuthService {
	
	private final UserRepository userRepository;
	private final PasswordEncoder passwordEncoder;
	private final JwtTokenProvider jwtTokenProvider;
	
	public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder,JwtTokenProvider jwtTokenProvider) {
		super();
		this.userRepository = userRepository;
		this.passwordEncoder = passwordEncoder;
		this.jwtTokenProvider = jwtTokenProvider;
	}
	
	public AuthResponse register(RegisterRequest request) {
		if(userRepository.existsByEmail(request.email())) {
			throw new IllegalArgumentException("Email is already registerted");
		}
		
		String hashedPassword=passwordEncoder.encode(request.password());
		
		User user=new User(
				request.name(),
				request.email(),
				hashedPassword,
				request.role()
				);
		
		User savedUser=userRepository.save(user);
		
		String token=jwtTokenProvider.generateToken(savedUser);
		
		return new AuthResponse(
				token,
				savedUser.getName(),
				savedUser.getEmail(),
				savedUser.getRole()
				);
	}
	
	
	public AuthResponse login(LoginRequest request) {
		//1.Find user by email
		User user=userRepository.findByEmail(request.email())
				.orElseThrow(()->new IllegalArgumentException("invalid email or password"));
		
		//2.check if password matches the BCrypt hash
		if(!passwordEncoder.matches(request.password(), user.getPassword())) {
			throw new IllegalArgumentException("invalid email or password");
		}
		
		//3.Generate token
		String token=jwtTokenProvider.generateToken(user);
		
		//4.return response receipt
		return new AuthResponse(
				token,
				user.getName(),
				user.getEmail(),
				user.getRole()
				);
				
	}
	
	

}
