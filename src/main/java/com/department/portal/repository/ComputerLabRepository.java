package com.department.portal.repository;

import com.department.portal.model.ComputerLab;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ComputerLabRepository extends JpaRepository<ComputerLab, Long> {
    List<ComputerLab> findByIsActiveTrueOrderByNameAsc();
    Optional<ComputerLab> findByNameIgnoreCase(String name);
}
