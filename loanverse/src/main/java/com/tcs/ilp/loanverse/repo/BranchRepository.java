
// src/main/java/com/tcs/ilp/loanverse/repo/BranchRepository.java
package com.tcs.ilp.loanverse.repo;

import com.tcs.ilp.loanverse.entity.Branch;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface BranchRepository extends JpaRepository<Branch, Long> {

    // Find branch that serves a pincode (JSONB array contains this pincode string)
    @Query(value = """
           select * from branch 
           where serviceable_pincodes @> jsonb_build_array(cast(:pin as text))
           limit 1
           """, nativeQuery = true)
    Optional<Branch> findByServiceablePincode(@Param("pin") String pin);
}
