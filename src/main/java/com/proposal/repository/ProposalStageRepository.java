package com.proposal.repository;

import com.proposal.model.ProposalStage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ProposalStageRepository extends JpaRepository<ProposalStage, Long> {
}
