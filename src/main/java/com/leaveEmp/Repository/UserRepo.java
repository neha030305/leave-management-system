package com.leaveEmp.Repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.leaveEmp.Entity.User;

public interface UserRepo extends JpaRepository<User, Long>{

	Optional <User> findByEmail (String email);
}
