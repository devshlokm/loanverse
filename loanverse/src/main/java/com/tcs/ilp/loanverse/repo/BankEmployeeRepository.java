
// src/main/java/com/tcs/ilp/loanverse/repo/BankEmployeeRepository.java
package com.tcs.ilp.loanverse.repo;

import com.tcs.ilp.loanverse.entity.BankEmployee;
import com.tcs.ilp.loanverse.entity.User;
import com.tcs.ilp.loanverse.entity.enums.UserRole;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

import java.util.*;

public interface BankEmployeeRepository extends JpaRepository<BankEmployee, Long> {
//
//    // least loaded LO in branch
//    @Query(value = """
//            select be.user_id from bank_employee be
//            join users u on u.user_id = be.user_id
//            where be.branch_id = :branchId and u.role = 'loan_officer'
//            order by (
//              select count(*) from task t
//              where t.user_id = be.user_id and t.status in ('open','in_progress')
//            ) asc
//            limit 1
//            """, nativeQuery = true)
//    Optional<Long> findLeastLoadedLoanOfficer(@Param("branchId") Long branchId);
//
//    // least loaded Field Officer in branch
//    @Query(value = """
//            select be.user_id from bank_employee be
//            join users u on u.user_id = be.user_id
//            where be.branch_id = :branchId and u.role = 'field_officer'
//            order by (
//              select count(*) from task t
//              where t.user_id = be.user_id and t.status in ('open','in_progress')
//            ) asc
//            limit 1
//            """, nativeQuery = true)
//    Optional<Long> findLeastLoadedFieldOfficer(@Param("branchId") Long branchId);
//
//
//    @Query(value = """
//            select be.* from bank_employee be
//            join users u on u.user_id = be.user_id
//            where be.branch_id = :branchId
//              and u.role = 'loan_officer'
//              and coalesce(u.status, true) = true
//            """, nativeQuery = true)
//    List<BankEmployee> findActiveLoanOfficersByBranch(@Param("branchId") Long branchId);
//

    // All active employees in a branch by a given user role
    @Query("""
           select be from BankEmployee be
           join be.user u
           where be.branch.branchId = :branchId
             and u.role = :role
             and coalesce(u.status,true) = true
           """)
    List<BankEmployee> findActiveByBranchAndRole(@Param("branchId") Long branchId,
                                                 @Param("role") UserRole role);

    // Same but returning Users directly (handy)
    @Query("""
           select u from BankEmployee be
           join be.user u
           where be.branch.branchId = :branchId
             and u.role = :role
             and coalesce(u.status,true) = true
           """)
    List<User> findActiveUsersByBranchAndRole(@Param("branchId") Long branchId,
                                              @Param("role") UserRole role);

    // Least-loaded LO using a COUNT on open/in_progress tasks
    @Query(value = """
            select be.user_id from bank_employee be
            join users u on u.user_id = be.user_id
            where be.branch_id = :branchId and u.role = 'loan_officer' and coalesce(u.status,true) = true
            order by (
              select count(*) from task t
              where t.user_id = be.user_id and t.status in ('open','in_progress')
            ) asc
            limit 1
            """, nativeQuery = true)
    Optional<Long> findLeastLoadedLoanOfficer(@Param("branchId") Long branchId);

    @Query(value = """
            select be.user_id from bank_employee be
            join users u on u.user_id = be.user_id
            where be.branch_id = :branchId and u.role = 'management' and coalesce(u.status,true) = true
            order by (
              select count(*) from task t
              where t.user_id = be.user_id and t.status in ('open','in_progress')
            ) asc
            limit 1
            """, nativeQuery = true)
    Optional<Long> findLeastLoadedBranchManager(@Param("branchId") Long branchId);

    // (Optional) Least-loaded field officer
    @Query(value = """
            select be.user_id from bank_employee be
            join users u on u.user_id = be.user_id
            where be.branch_id = :branchId and u.role = 'field_officer' and coalesce(u.status,true) = true
            order by (
              select count(*) from task t
              where t.user_id = be.user_id and t.status in ('open','in_progress')
            ) asc
            limit 1
            """, nativeQuery = true)
    Optional<Long> findLeastLoadedFieldOfficer(@Param("branchId") Long branchId);

    // If you prefer counting in Java, expose all active LOs:
    @Query(value = """
            select be.* from bank_employee be
            join users u on u.user_id = be.user_id
            where be.branch_id = :branchId and u.role = 'loan_officer' and coalesce(u.status,true) = true
            """, nativeQuery = true)
    List<BankEmployee> findActiveLoanOfficersByBranch(@Param("branchId") Long branchId);

}
