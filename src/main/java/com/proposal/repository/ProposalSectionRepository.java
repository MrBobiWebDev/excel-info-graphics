package com.proposal.repository;

import com.proposal.model.ProposalSection;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ProposalSectionRepository extends JpaRepository<ProposalSection, Long> {
}
