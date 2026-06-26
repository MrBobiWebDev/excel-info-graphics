package com.proposal.service;

import com.proposal.model.CommercialProposal;
import com.proposal.model.Industry;
import com.proposal.model.ProposalStatus;
import com.proposal.model.ServiceType;
import com.proposal.repository.CommercialProposalRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class KnowledgeBaseService {
    @Autowired
    private CommercialProposalRepository proposalRepository;

    public List<CommercialProposal> getBestPractices() {
        return proposalRepository.findByBestPracticeTrueOrderByUpdatedAtDesc();
    }

    public List<CommercialProposal> search(Industry industry, ServiceType serviceType,
                                          String clientName, String region) {
        List<CommercialProposal> results = proposalRepository.findAll();

        if (industry != null) {
            results = results.stream()
                    .filter(p -> industry.equals(p.getIndustry()))
                    .collect(Collectors.toList());
        }

        if (serviceType != null) {
            results = results.stream()
                    .filter(p -> serviceType.equals(p.getServiceType()))
                    .collect(Collectors.toList());
        }

        if (clientName != null && !clientName.trim().isEmpty()) {
            String searchTerm = clientName.toLowerCase();
            results = results.stream()
                    .filter(p -> p.getClientName() != null &&
                            p.getClientName().toLowerCase().contains(searchTerm))
                    .collect(Collectors.toList());
        }

        if (region != null && !region.trim().isEmpty()) {
            String searchRegion = region.toLowerCase();
            results = results.stream()
                    .filter(p -> p.getRegion() != null &&
                            p.getRegion().toLowerCase().contains(searchRegion))
                    .collect(Collectors.toList());
        }

        return results.stream()
                .sorted(Comparator.comparing((CommercialProposal p) -> !p.getBestPractice())
                        .thenComparing(Comparator.comparing(CommercialProposal::getUpdatedAt).reversed()))
                .collect(Collectors.toList());
    }

    public List<CommercialProposal> searchByIndustry(Industry industry) {
        return proposalRepository.findByIndustry(industry);
    }

    public List<CommercialProposal> searchByServiceType(ServiceType serviceType) {
        return proposalRepository.findByServiceType(serviceType);
    }

    public List<CommercialProposal> searchByRegion(String region) {
        return proposalRepository.findByRegion(region);
    }

    public List<CommercialProposal> searchByClientName(String clientName) {
        return proposalRepository.findByClientNameContainingIgnoreCase(clientName);
    }

    @Transactional
    public void markAsBestPractice(Long proposalId) {
        CommercialProposal proposal = proposalRepository.findById(proposalId).orElse(null);
        if (proposal != null && ProposalStatus.APPROVED.equals(proposal.getStatus())) {
            proposal.setBestPractice(true);
            proposalRepository.save(proposal);
        }
    }

    @Transactional
    public void unmarkAsBestPractice(Long proposalId) {
        CommercialProposal proposal = proposalRepository.findById(proposalId).orElse(null);
        if (proposal != null) {
            proposal.setBestPractice(false);
            proposalRepository.save(proposal);
        }
    }

    public boolean canMarkAsBestPractice(Long proposalId) {
        CommercialProposal proposal = proposalRepository.findById(proposalId).orElse(null);
        return proposal != null && ProposalStatus.APPROVED.equals(proposal.getStatus());
    }
}
