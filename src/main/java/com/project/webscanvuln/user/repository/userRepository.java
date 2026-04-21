package com.project.webscanvuln.user.repository;

import com.project.webscanvuln.user.entity.user;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface userRepository extends JpaRepository<user, String> {
    boolean existsByEmail(String email);
    boolean existsByUserName(String userName);
    boolean existsByPhoneNumber(String phoneNumber);
    Optional<user> findByEmail(String email);
    Optional<user> findByUserName(String userName);
    Optional<user> findById(String id);
}
