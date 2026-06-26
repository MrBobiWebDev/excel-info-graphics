package com.proposal.controller;

import com.proposal.model.CommercialProposal;
import com.proposal.model.ProposalSectionTemplate;
import com.proposal.service.ProposalService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping
public class ProposalController {

    @Autowired
    private ProposalService proposalService;

    @GetMapping("/")
    public String redirectToList() {
        return "redirect:/proposals";
    }

    @GetMapping("/proposals")
    public String listProposals(Model model) {
        List<CommercialProposal> proposals = proposalService.getAllProposals();
        model.addAttribute("proposals", proposals);
        return "proposal-list";
    }

    @GetMapping("/proposal/new")
    public String createNewProposal() {
        CommercialProposal proposal = proposalService.createNewProposal();
        return "redirect:/proposal/" + proposal.getId();
    }

    @GetMapping("/proposal/{id}")
    public String showProposal(@PathVariable Long id, Model model) {
        CommercialProposal proposal = proposalService.getProposalById(id);
        if (proposal == null) {
            return "redirect:/proposals";
        }
        addModelAttributes(model, proposal, id);
        return "proposal-editor";
    }

    @PostMapping("/proposal/{id}/update-section")
    public String updateSection(@PathVariable Long id,
                               @RequestParam int sectionId,
                               @RequestParam String content,
                               Model model) {
        proposalService.updateSection(id, sectionId, content);
        CommercialProposal proposal = proposalService.getProposalById(id);
        addModelAttributes(model, proposal, id);
        return "proposal-editor";
    }

    @PostMapping("/proposal/{id}/update-field")
    @ResponseBody
    public void updateField(@PathVariable Long id,
                           @RequestParam String fieldName,
                           @RequestParam String value) {
        proposalService.updateProposalField(id, fieldName, value);
    }

    @PostMapping("/proposal/{id}/update-stage")
    @ResponseBody
    public void updateStage(@PathVariable Long id,
                           @RequestParam int index,
                           @RequestParam String fieldName,
                           @RequestParam String value) {
        proposalService.updateStage(id, index, fieldName, value);
    }

    @PostMapping("/proposal/{id}/add-stage")
    @ResponseBody
    public void addStage(@PathVariable Long id,
                        @RequestParam(required = false, defaultValue = "0") int number,
                        @RequestParam(required = false, defaultValue = "Новый этап") String title,
                        @RequestParam(required = false, defaultValue = "описание") String subtitle,
                        @RequestParam(required = false, defaultValue = "Описание этапа") String content) {
        proposalService.addStage(id, number, title, subtitle, content);
    }

    @PostMapping("/proposal/{id}/remove-stage")
    @ResponseBody
    public void removeStage(@PathVariable Long id,
                           @RequestParam int index) {
        proposalService.removeStage(id, index);
    }

    @PostMapping("/proposal/{id}/move-stage")
    @ResponseBody
    public void moveStage(@PathVariable Long id,
                         @RequestParam int fromIndex,
                         @RequestParam int toIndex) {
        proposalService.moveStage(id, fromIndex, toIndex);
    }

    @PostMapping("/proposal/{id}/add-section")
    @ResponseBody
    public void addSection(@PathVariable Long id,
                          @RequestParam String name,
                          @RequestParam String description,
                          @RequestParam(required = false, defaultValue = "") String content) {
        proposalService.addSection(id, name, description, content);
    }

    @PostMapping("/proposal/{id}/remove-section")
    @ResponseBody
    public void removeSection(@PathVariable Long id,
                             @RequestParam int sectionNumber) {
        proposalService.removeSection(id, sectionNumber);
    }

    @PostMapping("/proposal/{id}/mark-completed")
    public String markCompleted(@PathVariable Long id,
                               @RequestParam int sectionId,
                               Model model) {
        proposalService.markSectionAsCompleted(id, sectionId);
        CommercialProposal proposal = proposalService.getProposalById(id);
        addModelAttributes(model, proposal, id);
        return "proposal-editor";
    }

    @PostMapping("/proposal/{id}/mark-incomplete")
    public String markIncomplete(@PathVariable Long id,
                                @RequestParam int sectionId,
                                Model model) {
        proposalService.markSectionAsIncomplete(id, sectionId);
        CommercialProposal proposal = proposalService.getProposalById(id);
        addModelAttributes(model, proposal, id);
        return "proposal-editor";
    }

    @GetMapping("/proposal/{id}/preview")
    public String showPreview(@PathVariable Long id, Model model) {
        CommercialProposal proposal = proposalService.getProposalById(id);
        if (proposal == null) {
            return "redirect:/proposals";
        }
        addModelAttributes(model, proposal, id);
        model.addAttribute("filledSections", proposal.getFilledSections());
        return "proposal-preview";
    }

    @PostMapping("/proposal/{id}/delete")
    public String deleteProposal(@PathVariable Long id) {
        proposalService.deleteProposal(id);
        return "redirect:/proposals";
    }

    @GetMapping("/proposal/section-templates")
    @ResponseBody
    public List<Map<String, Object>> getSectionTemplates() {
        List<Map<String, Object>> templates = new ArrayList<>();
        for (ProposalSectionTemplate template : ProposalSectionTemplate.values()) {
            Map<String, Object> map = new HashMap<>();
            map.put("id", template.name());
            map.put("name", template.getDisplayName());
            map.put("description", template.getDescription());
            String templateText = template.getTemplate();
            if (templateText != null) {
                map.put("template", templateText);
            }
            templates.add(map);
        }
        return templates;
    }

    private void addModelAttributes(Model model, CommercialProposal proposal, Long proposalId) {
        model.addAttribute("proposal", proposal);
        model.addAttribute("proposalId", proposalId);
        model.addAttribute("sections", proposal.getSections());
        model.addAttribute("stages", proposal.getStages());
        model.addAttribute("progress", proposalService.getProgress(proposalId));
        model.addAttribute("completedCount", proposalService.getCompletedCount(proposalId));
        model.addAttribute("totalSections", proposalService.getTotalSections(proposalId));
        model.addAttribute("industry", proposal.getIndustry());
        model.addAttribute("serviceType", proposal.getServiceType());
        model.addAttribute("clientName", proposal.getClientName());
        model.addAttribute("region", proposal.getRegion());
        model.addAttribute("bestPractice", proposal.getBestPractice());
    }

    @PostMapping("/proposal/{id}/keep-only-required")
    public String keepOnlyRequiredSections(@PathVariable Long id) {
        proposalService.keepOnlyRequiredSections(id);
        return "redirect:/proposal/" + id;
    }
}
