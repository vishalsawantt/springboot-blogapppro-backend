package com.blogapp.repository;

import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import com.blogapp.entity.UserBasicDetails;

public interface UserBasicDetailsRepo extends JpaRepository<UserBasicDetails, UUID>{
	void deleteUserBasicDetailsByMobile(String mobile);
}
