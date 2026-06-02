package com.re.ex.repository;

import com.re.ex.entity.Purchase;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PurchaseRepository extends JpaRepository<Purchase, Long> {
    boolean existsByUsernameAndCourseId(String username, Long courseId);
}
