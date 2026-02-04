
// src/main/java/com/tcs/ilp/loanverse/repo/CustomerProfileRepository.java
package com.tcs.ilp.loanverse.repo;

import com.tcs.ilp.loanverse.entity.CustomerProfile;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CustomerProfileRepository extends JpaRepository<CustomerProfile, Long> {
    boolean existsByPan(String pan);

    @Override
    Optional<CustomerProfile> findById(Long aLong);

    boolean existsByAadhar(String aadhar);
}
