package com.tcs.ilp.loanverse.repo;


import com.tcs.ilp.loanverse.entity.PropertyCollateral;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PropertyRepository extends JpaRepository<PropertyCollateral, Long> {}