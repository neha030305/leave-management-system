package com.leaveEmp.Service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.leaveEmp.DTO.AuthResponse;
import com.leaveEmp.DTO.LoginRequest;
import com.leaveEmp.DTO.RegisterDTO;
import com.leaveEmp.Entity.Role;
import com.leaveEmp.Entity.User;
import com.leaveEmp.Repository.UserRepo;
import com.leaveEmp.Security.JwtUtil;

@Service
public class UserService {

	@Autowired
	private UserRepo userRepo;
	
	@Autowired
    private PasswordEncoder passwordEncoder;
	
	@Autowired
	private JwtUtil jwtUtil;

  
    public String register(RegisterDTO request) {

        User user = new User();
        user.setName(request.getName());
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));

        user.setRole(Role.EMPLOYEE); // default role
        user.setTotalLeaves(20);
        user.setUsedLeaves(0);

        userRepo.save(user);

        return "User registered successfully";
    }

  
    public AuthResponse login(LoginRequest request) {

        User user = userRepo.findByEmail(request.getEmail())
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new RuntimeException("Invalid password");
        }

        String token = jwtUtil.generateToken(user.getEmail(), user.getRole().name());

        return new AuthResponse(token, user.getRole().name());
    }
}
