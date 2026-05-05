package com.leaveEmp.Repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.leaveEmp.Entity.LeaveRequest;
import com.leaveEmp.Entity.LeaveStatus;

public interface LeaveRequestRepo extends JpaRepository<LeaveRequest, Long> {

    List<LeaveRequest> findByUserId(Long userId);

    List<LeaveRequest> findByStatus(LeaveStatus status);

    List<LeaveRequest> findByUserIdAndStatus(Long userId, LeaveStatus status);

}
