// UserRepository.java
package com.charity.spring_boot_post_upload_tools.repository;

import com.charity.spring_boot_post_upload_tools.model.User;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface UserRepository extends MongoRepository<User, String> {
    User findByUsername(String username);
    boolean existsByUsername(String username);
    List<User> findByName(String name);
}
