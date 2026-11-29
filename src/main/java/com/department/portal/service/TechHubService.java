package com.department.portal.service;

import com.department.portal.model.OpportunityCategory;
import com.department.portal.model.ProjectArchive;
import com.department.portal.model.TechOpportunity;
import com.department.portal.model.User;
import com.department.portal.repository.ProjectArchiveRepository;
import com.department.portal.repository.TechOpportunityRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class TechHubService {

    private final TechOpportunityRepository opportunityRepository;
    private final ProjectArchiveRepository archiveRepository;

    public TechHubService(TechOpportunityRepository opportunityRepository,
                          ProjectArchiveRepository archiveRepository) {
        this.opportunityRepository = opportunityRepository;
        this.archiveRepository = archiveRepository;
    }

    public List<TechOpportunity> getAllOpportunities() {
        return opportunityRepository.findAllByOrderByCreatedAtDesc();
    }

    public List<TechOpportunity> getOpportunitiesByCategory(OpportunityCategory category) {
        return opportunityRepository.findByCategoryOrderByCreatedAtDesc(category);
    }

    public List<ProjectArchive> getAllArchives() {
        return archiveRepository.findAllByOrderByCompletionYearDescCreatedAtDesc();
    }

    @Transactional
    public TechOpportunity createOpportunity(String title, OpportunityCategory category,
                                               String organization, String description,
                                               String applicationLink, LocalDate deadline, User poster) {
        TechOpportunity opp = TechOpportunity.builder()
                .title(title.trim())
                .category(category != null ? category : OpportunityCategory.INDUSTRIAL_ATTACHMENT)
                .organization(organization.trim())
                .description(description != null ? description.trim() : null)
                .applicationLink(applicationLink != null && !applicationLink.isBlank() ? applicationLink.trim() : null)
                .deadline(deadline)
                .postedBy(poster)
                .build();
        return opportunityRepository.save(opp);
    }

    @Transactional
    public void deleteOpportunity(Long id) {
        opportunityRepository.deleteById(id);
    }

    @Transactional
    public ProjectArchive addProjectArchive(String projectTitle, String studentNames,
                                            String cohortCode, String tvetLevel,
                                            String techStack, String abstractSummary,
                                            String githubOrDemoUrl, int completionYear, User approver) {
        ProjectArchive archive = ProjectArchive.builder()
                .projectTitle(projectTitle.trim())
                .studentNames(studentNames.trim())
                .cohortCode(cohortCode != null ? cohortCode.trim() : null)
                .tvetLevel(tvetLevel != null ? tvetLevel.trim() : null)
                .techStack(techStack != null ? techStack.trim() : null)
                .abstractSummary(abstractSummary != null ? abstractSummary.trim() : null)
                .githubOrDemoUrl(githubOrDemoUrl != null && !githubOrDemoUrl.isBlank() ? githubOrDemoUrl.trim() : null)
                .completionYear(completionYear)
                .approvedBy(approver)
                .build();
        return archiveRepository.save(archive);
    }

    @Transactional
    public void deleteArchive(Long id) {
        archiveRepository.deleteById(id);
    }
}
