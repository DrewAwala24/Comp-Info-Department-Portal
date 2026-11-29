package com.department.portal.repository;

import com.department.portal.model.LabTicket;
import com.department.portal.model.TicketStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface LabTicketRepository extends JpaRepository<LabTicket, Long> {
    List<LabTicket> findAllByOrderByCreatedAtDesc();
    List<LabTicket> findByReportedByIdOrderByCreatedAtDesc(Long userId);
    long countByStatus(TicketStatus status);
}
