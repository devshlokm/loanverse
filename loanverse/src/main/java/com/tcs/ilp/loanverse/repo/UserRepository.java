package com.tcs.ilp.loanverse.repo;

import com.tcs.ilp.loanverse.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;


import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);
    Optional<User> findByPhone(String phone);

    User findByUserId(String userId);
    Optional<User> findByEmailOrPhone(String email, String phone);
    boolean existsByEmail(String email);
    boolean existsByPhone(String phone);

//    List<User> findByBranchIdAndRole(Long branchId, String role);
}

