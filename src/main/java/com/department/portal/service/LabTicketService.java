package com.department.portal.service;

import com.department.portal.model.IssueType;
import com.department.portal.model.LabTicket;
import com.department.portal.model.TicketStatus;
import com.department.portal.model.User;
import com.department.portal.repository.LabTicketRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class LabTicketService {

    private final LabTicketRepository ticketRepository;

    public LabTicketService(LabTicketRepository ticketRepository) {
        this.ticketRepository = ticketRepository;
    }

    public List<LabTicket> getAllTickets() {
        return ticketRepository.findAllByOrderByCreatedAtDesc();
    }

    public long countOpenTickets() {
        return ticketRepository.countByStatus(TicketStatus.OPEN)
                + ticketRepository.countByStatus(TicketStatus.IN_PROGRESS);
    }

    @Transactional
    public LabTicket createTicket(String venue, String title, String description, User reporter) {
        return createTicket(venue, title, description, null, IssueType.HARDWARE, reporter);
    }

    @Transactional
    public LabTicket createTicket(String venue, String title, String description,
                                  String workstationLabel, IssueType issueType, User reporter) {
        LabTicket ticket = LabTicket.builder()
                .venue(venue)
                .title(title.trim())
                .description(description.trim())
                .workstationLabel(workstationLabel != null && !workstationLabel.isBlank() ? workstationLabel.trim() : null)
                .issueType(issueType != null ? issueType : IssueType.HARDWARE)
                .status(TicketStatus.OPEN)
                .reportedBy(reporter)
                .build();
        return ticketRepository.save(ticket);
    }

    @Transactional
    public void updateTicketStatus(Long id, TicketStatus status, String resolutionNotes) {
        LabTicket ticket = ticketRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Ticket not found."));
        ticket.setStatus(status);
        if (resolutionNotes != null) {
            ticket.setResolutionNotes(resolutionNotes.trim());
        }
        ticketRepository.save(ticket);
    }
}
