package com.example.userservice.repository;

import com.example.userservice.entity.UserDb;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

public interface UserDbRepository extends JpaRepository<UserDb, Long> {

    UserDb findByEmail(String email);

    boolean existsByEmail(String email);

    @Transactional
    @Modifying
    @Query("UPDATE UserDb u SET u.balance = ?2 WHERE u.email = ?1")
    int findByEmailAndUpdateBalance(String email, Double newBalance);
}
