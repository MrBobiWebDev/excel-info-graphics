package com.proposal.service.ai.dto;

public class ProposalGenerationRequest {
    private String transcript;
    private String notes;
    private String summary;
    private String additionalContext;
    private String serviceType;
    private String industry;
    private String clientName;
    private String bestPracticeTemplate;

    public ProposalGenerationRequest() {
    }

    public ProposalGenerationRequest(String transcript, String notes, String summary, String additionalContext) {
        this.transcript = transcript;
        this.notes = notes;
        this.summary = summary;
        this.additionalContext = additionalContext;
    }

    public String getTranscript() {
        return transcript;
    }

    public void setTranscript(String transcript) {
        this.transcript = transcript;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public String getSummary() {
        return summary;
    }

    public void setSummary(String summary) {
        this.summary = summary;
    }

    public String getAdditionalContext() {
        return additionalContext;
    }

    public void setAdditionalContext(String additionalContext) {
        this.additionalContext = additionalContext;
    }

    public String getServiceType() {
        return serviceType;
    }

    public void setServiceType(String serviceType) {
        this.serviceType = serviceType;
    }

    public String getIndustry() {
        return industry;
    }

    public void setIndustry(String industry) {
        this.industry = industry;
    }

    public String getClientName() {
        return clientName;
    }

    public void setClientName(String clientName) {
        this.clientName = clientName;
    }

    public String getBestPracticeTemplate() {
        return bestPracticeTemplate;
    }

    public void setBestPracticeTemplate(String bestPracticeTemplate) {
        this.bestPracticeTemplate = bestPracticeTemplate;
    }

    public int calculateContextSize() {
        int size = 0;
        if (transcript != null) size += transcript.length();
        if (notes != null) size += notes.length();
        if (summary != null) size += summary.length();
        if (additionalContext != null) size += additionalContext.length();
        if (bestPracticeTemplate != null) size += bestPracticeTemplate.length();
        return size;
    }
}
