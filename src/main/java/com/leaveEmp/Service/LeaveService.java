package com.leaveEmp.Service;

import java.time.LocalDate;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.leaveEmp.DTO.LeaveRequestDTO;
import com.leaveEmp.Entity.LeaveRequest;
import com.leaveEmp.Entity.LeaveStatus;
import com.leaveEmp.Entity.LeaveType;
import com.leaveEmp.Entity.User;
import com.leaveEmp.Repository.LeaveRequestRepo;
import com.leaveEmp.Repository.UserRepo;


@Service
@Transactional
public class LeaveService {
	
	    @Autowired
	    private LeaveRequestRepo leaveRepo;

	    @Autowired
	    private UserRepo userRepo;
	
	    
	    public LeaveRequest applyLeave(LeaveRequestDTO dto, String email) {

	        User user = userRepo.findByEmail(email)
	                .orElseThrow(() -> new RuntimeException("User not found"));

	        int remaining = user.getTotalLeaves() - user.getUsedLeaves();

	        if (remaining <= 0) {
	            throw new RuntimeException("No leaves remaining ❌");
	        }

	        LeaveRequest leave = new LeaveRequest();
	        leave.setUserId(user.getId());
	        leave.setStartDate(dto.getStartDate());
	        leave.setEndDate(dto.getEndDate());
	        leave.setLeaveType(LeaveType.valueOf(dto.getLeaveType().toUpperCase()));
	        leave.setReason(dto.getReason());
	        leave.setStatus(LeaveStatus.PENDING);
	        leave.setAppliedDate(LocalDate.now());

	        return leaveRepo.save(leave);
	    }
	
    public List<LeaveRequest> getUserLeaves(Long userId) {
        return leaveRepo.findByUserId(userId);
    }

    
    public LeaveRequest approveLeave(Long requestId, String comment) {

        LeaveRequest req = leaveRepo.findById(requestId)
                .orElseThrow();

        req.setStatus(LeaveStatus.APPROVED);
        req.setManagerComment(comment);

        User user = userRepo.findById(req.getUserId()).orElseThrow();

        // 🔥 increment used leaves
        user.setUsedLeaves(user.getUsedLeaves() + 1);
        userRepo.save(user);

        return leaveRepo.save(req);
    }

   
    public LeaveRequest rejectLeave(Long requestId, String comment) {

        LeaveRequest req = leaveRepo.findById(requestId)
                .orElseThrow(() -> new RuntimeException("Leave not found"));

        req.setStatus(LeaveStatus.REJECTED);
        req.setManagerComment(comment);

        return leaveRepo.save(req);
    }
}
