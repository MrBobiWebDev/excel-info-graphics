package com.proposal.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.*;

@Entity
@Table(name = "commercial_proposals")
public class CommercialProposal {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(nullable = false)
    private LocalDateTime updatedAt;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ProposalStatus status = ProposalStatus.DRAFT;

    @OneToMany(mappedBy = "proposal", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    @MapKey(name = "sectionNumber")
    private Map<Integer, ProposalSection> sections = new LinkedHashMap<>();

    @OneToMany(mappedBy = "proposal", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    private List<ProposalStage> stages = new ArrayList<>();

    // Header and meta fields
    private String dateInfo;
    private String attentionName;
    private String personInfo;

    // Letter content
    private String salutation;
    private String introductionParagraph;
    private String taskDescription;
    private String transitionPhrase;

    // Sheet content (main editable content)
    @Column(columnDefinition = "CLOB")
    private String sheetContent;

    // Final sections
    private String timeline;
    private String cost;
    private String priceOfferExpiry;
    private String paymentConditions;
    private String additionalConditions;
    private String conclusion;
    private String contacts;

    @Enumerated(EnumType.STRING)
    @Column(nullable = true)
    private Industry industry;

    @Enumerated(EnumType.STRING)
    @Column(nullable = true)
    private ServiceType serviceType;

    @Column(nullable = true, length = 255)
    private String clientName;

    @Column(nullable = true, length = 100)
    private String region;

    @Column(nullable = false, columnDefinition = "BOOLEAN DEFAULT false")
    private Boolean bestPractice = false;

    public CommercialProposal() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
        this.status = ProposalStatus.DRAFT;
        this.sections = new LinkedHashMap<>();
        this.stages = new ArrayList<>();
        initializeStages();
        initializeDefaultContent();
    }

    private void initializeStages() {
        // Empty - stages to be filled by user or AI
    }

    private void initializeDefaultContent() {
        this.dateInfo = "";
        this.attentionName = "";
        this.personInfo = "";
        this.salutation = "";
        this.introductionParagraph = "";
        this.taskDescription = "";
        this.transitionPhrase = "";
        this.timeline = "";
        this.cost = "";
        this.priceOfferExpiry = "";
        this.paymentConditions = "";
        this.additionalConditions = "";
        this.conclusion = "";
        this.contacts = "";
    }

    public Long getId() {
        return id;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    public ProposalStatus getStatus() {
        return status;
    }

    public void setStatus(ProposalStatus status) {
        this.status = status;
        if (!ProposalStatus.APPROVED.equals(status)) {
            this.bestPractice = false;
        }
    }

    public Map<Integer, ProposalSection> getSections() {
        return sections;
    }

    public ProposalSection getSection(int id) {
        return sections.get(id);
    }

    public void addSection(String name, String description) {
        int nextNumber = sections.isEmpty() ? 1 : sections.keySet().stream().mapToInt(Integer::intValue).max().orElse(0) + 1;
        ProposalSection section = new ProposalSection(nextNumber, name, description);
        section.setProposal(this);
        sections.put(nextNumber, section);
    }

    public void removeSection(int sectionNumber) {
        sections.remove(sectionNumber);
        renumberSections();
    }

    private void renumberSections() {
        LinkedHashMap<Integer, ProposalSection> newSections = new LinkedHashMap<>();
        int number = 1;
        for (ProposalSection section : sections.values()) {
            section.setSectionNumber(number);
            newSections.put(number, section);
            number++;
        }
        this.sections = newSections;
    }

    public List<ProposalStage> getStages() {
        return stages;
    }

    public void addStage(ProposalStage stage) {
        stages.add(stage);
    }

    public void removeStage(int index) {
        if (index >= 0 && index < stages.size()) {
            stages.remove(index);
        }
    }

    public void moveStage(int fromIndex, int toIndex) {
        if (fromIndex >= 0 && fromIndex < stages.size() && toIndex >= 0 && toIndex < stages.size()) {
            ProposalStage stage = stages.remove(fromIndex);
            stages.add(toIndex, stage);
        }
    }

    public int getCompletedCount() {
        return (int) sections.values().stream()
                .filter(ProposalSection::isCompleted)
                .count();
    }

    public int getTotalSections() {
        return sections.size();
    }

    public int getProgress() {
        return getTotalSections() > 0 ? (getCompletedCount() * 100) / getTotalSections() : 0;
    }

    public List<ProposalSection> getFilledSections() {
        return sections.values().stream()
                .filter(s -> !s.getContent().trim().isEmpty() || s.isCompleted())
                .toList();
    }

    // Getters and setters for all fields
    public String getDateInfo() { return dateInfo; }
    public void setDateInfo(String dateInfo) { this.dateInfo = dateInfo; }

    public String getAttentionName() { return attentionName; }
    public void setAttentionName(String attentionName) { this.attentionName = attentionName; }

    public String getPersonInfo() { return personInfo; }
    public void setPersonInfo(String personInfo) { this.personInfo = personInfo; }

    public String getSalutation() { return salutation; }
    public void setSalutation(String salutation) { this.salutation = salutation; }

    public String getIntroductionParagraph() { return introductionParagraph; }
    public void setIntroductionParagraph(String introductionParagraph) { this.introductionParagraph = introductionParagraph; }

    public String getTaskDescription() { return taskDescription; }
    public void setTaskDescription(String taskDescription) { this.taskDescription = taskDescription; }

    public String getTransitionPhrase() { return transitionPhrase; }
    public void setTransitionPhrase(String transitionPhrase) { this.transitionPhrase = transitionPhrase; }

    public String getSheetContent() { return sheetContent; }
    public void setSheetContent(String sheetContent) { this.sheetContent = sheetContent; }

    public String getTimeline() { return timeline; }
    public void setTimeline(String timeline) { this.timeline = timeline; }

    public String getCost() { return cost; }
    public void setCost(String cost) { this.cost = cost; }

    public String getPriceOfferExpiry() { return priceOfferExpiry; }
    public void setPriceOfferExpiry(String priceOfferExpiry) { this.priceOfferExpiry = priceOfferExpiry; }

    public String getPaymentConditions() { return paymentConditions; }
    public void setPaymentConditions(String paymentConditions) { this.paymentConditions = paymentConditions; }

    public String getAdditionalConditions() { return additionalConditions; }
    public void setAdditionalConditions(String additionalConditions) { this.additionalConditions = additionalConditions; }

    public String getConclusion() { return conclusion; }
    public void setConclusion(String conclusion) { this.conclusion = conclusion; }

    public String getContacts() { return contacts; }
    public void setContacts(String contacts) { this.contacts = contacts; }

    public Industry getIndustry() { return industry; }
    public void setIndustry(Industry industry) { this.industry = industry; }

    public ServiceType getServiceType() { return serviceType; }
    public void setServiceType(ServiceType serviceType) { this.serviceType = serviceType; }

    public String getClientName() { return clientName; }
    public void setClientName(String clientName) { this.clientName = clientName; }

    public String getRegion() { return region; }
    public void setRegion(String region) { this.region = region; }

    public Boolean getBestPractice() { return bestPractice; }
    public void setBestPractice(Boolean bestPractice) {
        if (bestPractice && !ProposalStatus.APPROVED.equals(status)) {
            this.bestPractice = false;
        } else {
            this.bestPractice = bestPractice != null ? bestPractice : false;
        }
    }
}
