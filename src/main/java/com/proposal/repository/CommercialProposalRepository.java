package com.proposal.repository;

import com.proposal.model.CommercialProposal;
import com.proposal.model.Industry;
import com.proposal.model.ServiceType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CommercialProposalRepository extends JpaRepository<CommercialProposal, Long> {
    List<CommercialProposal> findByBestPracticeTrue();

    List<CommercialProposal> findByBestPracticeTrueOrderByUpdatedAtDesc();

    List<CommercialProposal> findByIndustry(Industry industry);

    List<CommercialProposal> findByServiceType(ServiceType serviceType);

    List<CommercialProposal> findByRegion(String region);

    List<CommercialProposal> findByClientNameContainingIgnoreCase(String clientName);
}
