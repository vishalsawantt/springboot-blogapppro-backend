package com.blogapp.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import com.blogapp.entity.Users;

public interface UsersRepository extends JpaRepository<Users, UUID>{
	
	Users findByEmail(String email) throws UsernameNotFoundException;
	
	Users findByMobile(String mobile) throws UsernameNotFoundException;
	
	List<Users> findAll();
	
	Users findByEmailOrMobile(String email, String mobile) throws UsernameNotFoundException;
	
	Optional<Users> findByUserId(UUID userId);
	
	Optional<Users> findByUserName(String userName);
	
	Optional<Users> findByFirstNameIgnoreCase(String firstName);
}
