package com.proposal.repository;

import com.proposal.model.ProposalContext;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ProposalContextRepository extends JpaRepository<ProposalContext, Long> {
    Optional<ProposalContext> findByProposalId(Long proposalId);

    boolean existsByProposalId(Long proposalId);

    void deleteByProposalId(Long proposalId);
}
