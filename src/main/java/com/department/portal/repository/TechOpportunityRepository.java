package com.department.portal.repository;

import com.department.portal.model.OpportunityCategory;
import com.department.portal.model.TechOpportunity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TechOpportunityRepository extends JpaRepository<TechOpportunity, Long> {
    List<TechOpportunity> findAllByOrderByCreatedAtDesc();
    List<TechOpportunity> findByCategoryOrderByCreatedAtDesc(OpportunityCategory category);
}
