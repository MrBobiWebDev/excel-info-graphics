package com.proposal.controller;

import com.proposal.model.CommercialProposal;
import com.proposal.model.Industry;
import com.proposal.model.ProposalStatus;
import com.proposal.model.ServiceType;
import com.proposal.service.KnowledgeBaseService;
import com.proposal.service.ProposalService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/knowledge-base")
public class KnowledgeBaseController {

    @Autowired
    private KnowledgeBaseService knowledgeBaseService;

    @Autowired
    private ProposalService proposalService;

    @GetMapping
    public String knowledgeBase(
            @RequestParam(required = false) Industry industry,
            @RequestParam(required = false) ServiceType serviceType,
            @RequestParam(required = false) String region,
            @RequestParam(required = false) String clientName,
            @RequestParam(required = false, defaultValue = "false") boolean bestPracticeOnly,
            Model model) {

        List<CommercialProposal> proposals;

        if (bestPracticeOnly) {
            proposals = knowledgeBaseService.getBestPractices();
        } else if (industry != null || serviceType != null ||
                (region != null && !region.isEmpty()) ||
                (clientName != null && !clientName.isEmpty())) {
            proposals = knowledgeBaseService.search(industry, serviceType, clientName, region);
        } else {
            proposals = knowledgeBaseService.getBestPractices();
        }

        model.addAttribute("proposals", proposals);
        model.addAttribute("industries", Industry.values());
        model.addAttribute("serviceTypes", ServiceType.values());
        model.addAttribute("selectedIndustry", industry);
        model.addAttribute("selectedServiceType", serviceType);
        model.addAttribute("selectedRegion", region);
        model.addAttribute("selectedClientName", clientName);
        model.addAttribute("bestPracticeOnly", bestPracticeOnly);

        return "knowledge-base";
    }

    @GetMapping("/proposal/{id}")
    public String viewProposal(@PathVariable Long id, Model model) {
        CommercialProposal proposal = proposalService.getProposalById(id);
        if (proposal == null) {
            return "redirect:/knowledge-base";
        }

        addModelAttributes(model, proposal, id);
        model.addAttribute("canMarkAsBestPractice",
                knowledgeBaseService.canMarkAsBestPractice(id) && isAdmin());
        model.addAttribute("filledSections", proposal.getFilledSections());

        return "knowledge-base-proposal-view";
    }

    @PostMapping("/proposal/{id}/mark-best-practice")
    public String markAsBestPractice(@PathVariable Long id) {
        if (!isAdmin()) {
            return "redirect:/knowledge-base/proposal/" + id;
        }

        knowledgeBaseService.markAsBestPractice(id);
        return "redirect:/knowledge-base/proposal/" + id;
    }

    @PostMapping("/proposal/{id}/unmark-best-practice")
    public String unmarkAsBestPractice(@PathVariable Long id) {
        if (!isAdmin()) {
            return "redirect:/knowledge-base/proposal/" + id;
        }

        knowledgeBaseService.unmarkAsBestPractice(id);
        return "redirect:/knowledge-base/proposal/" + id;
    }

    @PostMapping("/proposal/{id}/copy-as-template")
    public String copyAsTemplate(@PathVariable Long id,
                                @RequestParam(required = false, defaultValue = "New Proposal") String clientName) {
        CommercialProposal source = proposalService.getProposalById(id);
        if (source == null) {
            return "redirect:/knowledge-base";
        }

        CommercialProposal copy = proposalService.deepCopyProposal(source);
        return "redirect:/proposal/" + copy.getId();
    }

    private void addModelAttributes(Model model, CommercialProposal proposal, Long proposalId) {
        model.addAttribute("proposal", proposal);
        model.addAttribute("proposalId", proposalId);
        model.addAttribute("sections", proposal.getSections());
        model.addAttribute("stages", proposal.getStages());
        model.addAttribute("progress", proposalService.getProgress(proposalId));
        model.addAttribute("completedCount", proposalService.getCompletedCount(proposalId));
        model.addAttribute("totalSections", proposalService.getTotalSections(proposalId));
    }

    private boolean isAdmin() {
        return true;
    }
}
