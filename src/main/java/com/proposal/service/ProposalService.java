package com.proposal.service;

import com.proposal.model.CommercialProposal;
import com.proposal.model.ProposalSection;
import com.proposal.model.ProposalStage;
import com.proposal.model.ProposalStatus;
import com.proposal.repository.CommercialProposalRepository;
import com.proposal.repository.ProposalSectionRepository;
import com.proposal.repository.ProposalStageRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class ProposalService {
    @Autowired
    private CommercialProposalRepository proposalRepository;

    @Autowired
    private ProposalSectionRepository sectionRepository;

    @Autowired
    private ProposalStageRepository stageRepository;

    @Transactional
    public CommercialProposal createNewProposal() {
        CommercialProposal proposal = new CommercialProposal();
        proposal.getSections().values().forEach(section -> section.setProposal(proposal));
        proposal.getStages().forEach(stage -> stage.setProposal(proposal));

        CommercialProposal savedProposal = proposalRepository.save(proposal);

        for (ProposalSection section : savedProposal.getSections().values()) {
            sectionRepository.save(section);
        }

        for (ProposalStage stage : savedProposal.getStages()) {
            stageRepository.save(stage);
        }

        return savedProposal;
    }

    @Transactional
    public CommercialProposal getProposalById(Long id) {
        return proposalRepository.findById(id).orElse(null);
    }

    public List<CommercialProposal> getAllProposals() {
        return proposalRepository.findAll();
    }

    @Transactional
    public void updateSection(Long proposalId, int sectionId, String content) {
        ProposalSection section = sectionRepository.findById((long) sectionId).orElse(null);
        if (section != null && section.getProposal().getId().equals(proposalId)) {
            section.setContent(content);
            sectionRepository.save(section);

            CommercialProposal proposal = section.getProposal();
            proposal.setUpdatedAt(LocalDateTime.now());
            proposalRepository.save(proposal);
        }
    }

    @Transactional
    public void markSectionAsCompleted(Long proposalId, int sectionId) {
        ProposalSection section = sectionRepository.findById((long) sectionId).orElse(null);
        if (section != null && section.getProposal().getId().equals(proposalId)) {
            section.setCompleted(true);
            sectionRepository.save(section);

            CommercialProposal proposal = section.getProposal();
            proposal.setUpdatedAt(LocalDateTime.now());
            proposalRepository.save(proposal);
        }
    }

    @Transactional
    public void markSectionAsIncomplete(Long proposalId, int sectionId) {
        ProposalSection section = sectionRepository.findById((long) sectionId).orElse(null);
        if (section != null && section.getProposal().getId().equals(proposalId)) {
            section.setCompleted(false);
            sectionRepository.save(section);

            CommercialProposal proposal = section.getProposal();
            proposal.setUpdatedAt(LocalDateTime.now());
            proposalRepository.save(proposal);
        }
    }

    @Transactional
    public void updateProposalField(Long proposalId, String fieldName, String value) {
        CommercialProposal proposal = proposalRepository.findById(proposalId).orElse(null);
        if (proposal != null) {
            switch(fieldName) {
                case "dateInfo": proposal.setDateInfo(value); break;
                case "attentionName": proposal.setAttentionName(value); break;
                case "personInfo": proposal.setPersonInfo(value); break;
                case "salutation": proposal.setSalutation(value); break;
                case "introductionParagraph": proposal.setIntroductionParagraph(value); break;
                case "taskDescription": proposal.setTaskDescription(value); break;
                case "transitionPhrase": proposal.setTransitionPhrase(value); break;
                case "sheetContent":
                    String cleanedContent = cleanMetaInfoFromContent(value);
                    proposal.setSheetContent(cleanedContent);
                    break;
                case "timeline": proposal.setTimeline(value); break;
                case "cost": proposal.setCost(value); break;
                case "priceOfferExpiry": proposal.setPriceOfferExpiry(value); break;
                case "paymentConditions": proposal.setPaymentConditions(value); break;
                case "additionalConditions": proposal.setAdditionalConditions(value); break;
                case "conclusion": proposal.setConclusion(value); break;
                case "contacts": proposal.setContacts(value); break;
            }
            proposal.setUpdatedAt(LocalDateTime.now());
            proposalRepository.save(proposal);
        }
    }

    private String cleanMetaInfoFromContent(String content) {
        if (content == null || content.isEmpty()) {
            return content;
        }
        String cleaned = content;
        cleaned = cleaned.replaceAll("data-exclude-from-save=\"true\"[^>]*>", ">");
        cleaned = cleaned.replaceAll("<div[^>]*data-exclude-from-save=\"true\"[^>]*>.*?</div>", "");
        cleaned = cleaned.replaceAll("<div[^>]*id=\"meta-info-block\"[^>]*>.*?</div>", "");
        cleaned = cleaned.replaceAll("<div[^>]*id=\"salutation-block\"[^>]*>.*?</div>", "");
        return cleaned;
    }

    @Transactional
    public void updateStage(Long proposalId, int index, String fieldName, String value) {
        CommercialProposal proposal = proposalRepository.findById(proposalId).orElse(null);
        if (proposal != null && index >= 0 && index < proposal.getStages().size()) {
            ProposalStage stage = proposal.getStages().get(index);
            switch(fieldName) {
                case "title": stage.setTitle(value); break;
                case "subtitle": stage.setSubtitle(value); break;
                case "content": stage.setContent(value); break;
            }
            stageRepository.save(stage);
            proposal.setUpdatedAt(LocalDateTime.now());
            proposalRepository.save(proposal);
        }
    }

    @Transactional
    public void addStage(Long proposalId, int number, String title, String subtitle, String content) {
        CommercialProposal proposal = proposalRepository.findById(proposalId).orElse(null);
        if (proposal != null) {
            ProposalStage stage = new ProposalStage(number, title, subtitle, content);
            stage.setProposal(proposal);
            proposal.getStages().add(stage);
            stageRepository.save(stage);
            proposal.setUpdatedAt(LocalDateTime.now());
            proposalRepository.save(proposal);
        }
    }

    @Transactional
    public void removeStage(Long proposalId, int index) {
        CommercialProposal proposal = proposalRepository.findById(proposalId).orElse(null);
        if (proposal != null && index >= 0 && index < proposal.getStages().size()) {
            ProposalStage stage = proposal.getStages().remove(index);
            stageRepository.delete(stage);
            proposal.setUpdatedAt(LocalDateTime.now());
            proposalRepository.save(proposal);
        }
    }

    @Transactional
    public void moveStage(Long proposalId, int fromIndex, int toIndex) {
        CommercialProposal proposal = proposalRepository.findById(proposalId).orElse(null);
        if (proposal != null && fromIndex >= 0 && fromIndex < proposal.getStages().size()
            && toIndex >= 0 && toIndex < proposal.getStages().size()) {
            ProposalStage stage = proposal.getStages().remove(fromIndex);
            proposal.getStages().add(toIndex, stage);
            proposal.setUpdatedAt(LocalDateTime.now());
            proposalRepository.save(proposal);
        }
    }

    @Transactional
    public void deleteProposal(Long id) {
        proposalRepository.deleteById(id);
    }

    public int getProgress(Long proposalId) {
        CommercialProposal proposal = proposalRepository.findById(proposalId).orElse(null);
        if (proposal != null) {
            return proposal.getProgress();
        }
        return 0;
    }

    public int getCompletedCount(Long proposalId) {
        CommercialProposal proposal = proposalRepository.findById(proposalId).orElse(null);
        if (proposal != null) {
            return proposal.getCompletedCount();
        }
        return 0;
    }

    public int getTotalSections(Long proposalId) {
        CommercialProposal proposal = proposalRepository.findById(proposalId).orElse(null);
        if (proposal != null) {
            return proposal.getTotalSections();
        }
        return 0;
    }

    @Transactional
    public void saveProposal(CommercialProposal proposal) {
        proposal.setUpdatedAt(LocalDateTime.now());
        proposalRepository.save(proposal);
    }

    @Transactional
    public void addSection(Long proposalId, String name, String description, String content) {
        System.out.println("=== addSection called ===");
        System.out.println("proposalId: " + proposalId);
        System.out.println("name: " + name);
        System.out.println("content length: " + (content != null ? content.length() : 0));
        System.out.println("content: " + (content != null ? content.substring(0, Math.min(100, content.length())) : "NULL"));

        CommercialProposal proposal = proposalRepository.findById(proposalId).orElse(null);
        if (proposal != null) {
            proposal.addSection(name, description);
            ProposalSection newSection = proposal.getSections().values().stream()
                    .max((s1, s2) -> Integer.compare(s1.getSectionNumber(), s2.getSectionNumber()))
                    .orElse(null);
            if (newSection != null) {
                System.out.println("newSection ID: " + newSection.getId());
                System.out.println("newSection number: " + newSection.getSectionNumber());
                if (content != null && !content.isEmpty()) {
                    System.out.println("Setting content...");
                    newSection.setContent(content);
                    System.out.println("Content set: " + newSection.getContent().substring(0, Math.min(50, newSection.getContent().length())));
                }
                sectionRepository.save(newSection);
                System.out.println("Section saved");
            }
            proposal.setUpdatedAt(LocalDateTime.now());
            proposalRepository.save(proposal);
        }
    }

    @Transactional
    public void removeSection(Long proposalId, int sectionNumber) {
        CommercialProposal proposal = proposalRepository.findById(proposalId).orElse(null);
        if (proposal != null) {
            ProposalSection section = proposal.getSection(sectionNumber);
            if (section != null) {
                sectionRepository.delete(section);
                proposal.removeSection(sectionNumber);
                proposal.setUpdatedAt(LocalDateTime.now());
                proposalRepository.save(proposal);
            }
        }
    }

    @Transactional
    public CommercialProposal deepCopyProposal(CommercialProposal source) {
        CommercialProposal copy = new CommercialProposal();

        copy.setDateInfo(source.getDateInfo());
        copy.setAttentionName(source.getAttentionName());
        copy.setPersonInfo(source.getPersonInfo());
        copy.setSalutation(source.getSalutation());
        copy.setIntroductionParagraph(source.getIntroductionParagraph());
        copy.setTaskDescription(source.getTaskDescription());
        copy.setTransitionPhrase(source.getTransitionPhrase());
        copy.setTimeline(source.getTimeline());
        copy.setCost(source.getCost());
        copy.setPriceOfferExpiry(source.getPriceOfferExpiry());
        copy.setPaymentConditions(source.getPaymentConditions());
        copy.setAdditionalConditions(source.getAdditionalConditions());
        copy.setConclusion(source.getConclusion());
        copy.setContacts(source.getContacts());

        copy.setIndustry(source.getIndustry());
        copy.setServiceType(source.getServiceType());
        copy.setClientName(source.getClientName());
        copy.setRegion(source.getRegion());

        CommercialProposal saved = proposalRepository.save(copy);

        for (ProposalSection sourceSection : source.getSections().values()) {
            ProposalSection newSection = new ProposalSection(
                    sourceSection.getSectionNumber(),
                    sourceSection.getName(),
                    sourceSection.getDescription()
            );
            newSection.setContent(sourceSection.getContent());
            newSection.setCompleted(sourceSection.isCompleted());
            newSection.setProposal(saved);
            sectionRepository.save(newSection);
            saved.getSections().put(newSection.getSectionNumber(), newSection);
        }

        for (ProposalStage sourceStage : source.getStages()) {
            ProposalStage newStage = new ProposalStage(
                    sourceStage.getNumber(),
                    sourceStage.getTitle(),
                    sourceStage.getSubtitle(),
                    sourceStage.getContent()
            );
            newStage.setProposal(saved);
            stageRepository.save(newStage);
            saved.getStages().add(newStage);
        }

        proposalRepository.save(saved);
        return saved;
    }

    @Transactional
    public void keepOnlyRequiredSections(Long proposalId) {
        CommercialProposal proposal = proposalRepository.findById(proposalId).orElse(null);
        if (proposal != null) {
            proposal.getSections().values().forEach(section -> {
                int sectionNumber = section.getSectionNumber();
                if (sectionNumber != 4 && sectionNumber != 5 && sectionNumber != 6) {
                    section.setContent("");
                    section.setCompleted(false);
                    sectionRepository.save(section);
                }
            });
            proposal.setUpdatedAt(LocalDateTime.now());
            proposalRepository.save(proposal);
        }
    }
}
