package com.shopsphere_userservice.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.shopsphere_userservice.entity.User;

@Repository
public interface UserRepository extends JpaRepository<User, Long>{

	boolean existsByEmail(String email);
	
	boolean existsByPhoneNumber(String phoneNumber);

	Optional<User> findByEmail(String email);

	 Optional<User> findByEmail(String email);


}
