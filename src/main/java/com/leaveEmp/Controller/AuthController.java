package com.leaveEmp.Controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.leaveEmp.DTO.AuthResponse;
import com.leaveEmp.DTO.LoginRequest;
import com.leaveEmp.DTO.RegisterDTO;
import com.leaveEmp.Service.UserService;

@RestController
@RequestMapping("/auth")
public class AuthController {
	
	   @Autowired
	    private UserService authService;

	    @PostMapping("/register")
	    public ResponseEntity<String> register(@RequestBody RegisterDTO request) {
	        return ResponseEntity.ok(authService.register(request));
	    }

	    @PostMapping("/login")
	    public ResponseEntity<AuthResponse> login(@RequestBody LoginRequest request) {
	        return ResponseEntity.ok(authService.login(request));
	    }

}
