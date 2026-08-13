package com.shopsphere_admin_service.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.shopsphere_admin_service.entity.Admin;

public interface AdminRepository extends JpaRepository<Admin, Long>{
	
	boolean existsByEmail(String email);

	boolean existsByPhone(String phone);

	Optional<Admin> findByEmail(String email);

}
