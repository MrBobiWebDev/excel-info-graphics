package com.proposal.repository;

import com.proposal.model.GenerationStatus;
import com.proposal.model.ProposalGenerationLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface ProposalGenerationLogRepository extends JpaRepository<ProposalGenerationLog, Long> {
    List<ProposalGenerationLog> findByProposalIdOrderByCreatedAtDesc(Long proposalId);

    List<ProposalGenerationLog> findByStatusOrderByCreatedAtDesc(GenerationStatus status);

    List<ProposalGenerationLog> findByCreatedAtAfterOrderByCreatedAtDesc(LocalDateTime after);

    long countByStatus(GenerationStatus status);

    long countByStatusAndCreatedAtAfter(GenerationStatus status, LocalDateTime after);
}
