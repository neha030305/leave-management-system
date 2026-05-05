package com.leaveEmp.Controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.leaveEmp.DTO.LeaveRequestDTO;
import com.leaveEmp.Entity.LeaveRequest;
import com.leaveEmp.Entity.User;
import com.leaveEmp.Repository.LeaveRequestRepo;
import com.leaveEmp.Repository.UserRepo;
import com.leaveEmp.Service.LeaveService;

@CrossOrigin(origins = "http://localhost:5173")
@RestController
@RequestMapping("/leaves")
public class LeaveController {
	
	    @Autowired
	    private LeaveService leaveService;
	 
	    @Autowired
	    private LeaveRequestRepo leaveRepo;

	    @Autowired
	    private UserRepo userRepo;

	    @PostMapping("/apply")
	    public ResponseEntity<?> apply(@RequestBody LeaveRequestDTO dto,
	                                  Authentication auth) {

	    	System.out.println(new BCryptPasswordEncoder().encode("123456"));
	        System.out.println("API HIT 🔥");

	        try {
	            if (auth == null) {
	                throw new RuntimeException("AUTH IS NULL");
	            }

	            User user = (User) auth.getPrincipal();
	            String email = user.getEmail();
	            
	            System.out.println("EMAIL: " + email);

	            System.out.println("DTO startDate: " + dto.getStartDate());
	            System.out.println("DTO endDate: " + dto.getEndDate());
	            System.out.println("DTO leaveType: " + dto.getLeaveType());

	            LeaveRequest result = leaveService.applyLeave(dto, email);

	            return ResponseEntity.ok(result);

	        } catch (Exception e) {
	            System.out.println("🔥 ERROR OCCURRED 🔥");
	            e.printStackTrace();   // THIS IS THE KEY
	            return ResponseEntity.status(500).body(e.getMessage());
	        }
	    }
	    
	    @GetMapping("/user/{userId}")
	    public ResponseEntity<List<LeaveRequest>> getUserLeaves(@PathVariable Long userId) {
	        return ResponseEntity.ok(leaveService.getUserLeaves(userId));
	    }

	    @PreAuthorize("hasRole('MANAGER')")
	    @PostMapping("/approve/{id}")
	    public ResponseEntity<?> approve(@PathVariable Long id,
	                                    @RequestParam String comment) {

	        LeaveRequest updated = leaveService.approveLeave(id, comment);
	        return ResponseEntity.ok(updated);
	    }

	    @PreAuthorize("hasRole('MANAGER')")
	    @PostMapping("/reject/{id}")
	    public ResponseEntity<?> reject(@PathVariable Long id,
	                                   @RequestParam String comment) {

	        LeaveRequest updated = leaveService.rejectLeave(id, comment);
	        return ResponseEntity.ok(updated);
	    }
	    
	    @GetMapping("/me")
	    public ResponseEntity<User> getMe(Authentication auth) {
	        User user = (User) auth.getPrincipal();
	        return ResponseEntity.ok(user);
	    }
	    
	    @GetMapping("/my")
	    public ResponseEntity<List<LeaveRequest>> getMyLeaves(Authentication auth) {

	        User user = (User) auth.getPrincipal();   // ✅ correct way
	        Long userId = user.getId();

	        List<LeaveRequest> leaves = leaveRepo.findByUserId(userId);

	        return ResponseEntity.ok(leaves);
	    }
	    
	    @PreAuthorize("hasRole('MANAGER')")
	    @GetMapping("/all")
	    public ResponseEntity<List<LeaveRequest>> getAll() {
	        return ResponseEntity.ok(leaveRepo.findAll());
	    }

}
