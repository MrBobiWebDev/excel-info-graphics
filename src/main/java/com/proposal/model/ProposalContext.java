package com.proposal.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "proposal_contexts")
public class ProposalContext {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "proposal_id", nullable = false, unique = true)
    private CommercialProposal proposal;

    @Column(columnDefinition = "TEXT")
    private String transcript;

    @Column(columnDefinition = "TEXT")
    private String notes;

    @Column(columnDefinition = "TEXT")
    private String summary;

    @Column(columnDefinition = "TEXT")
    private String additionalContext;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(nullable = false)
    private LocalDateTime updatedAt;

    private Long bestPracticeTemplateId;

    private boolean isProcessed = false;

    public ProposalContext() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public CommercialProposal getProposal() {
        return proposal;
    }

    public void setProposal(CommercialProposal proposal) {
        this.proposal = proposal;
    }

    public String getTranscript() {
        return transcript;
    }

    public void setTranscript(String transcript) {
        this.transcript = transcript;
        this.updatedAt = LocalDateTime.now();
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
        this.updatedAt = LocalDateTime.now();
    }

    public String getSummary() {
        return summary;
    }

    public void setSummary(String summary) {
        this.summary = summary;
        this.updatedAt = LocalDateTime.now();
    }

    public String getAdditionalContext() {
        return additionalContext;
    }

    public void setAdditionalContext(String additionalContext) {
        this.additionalContext = additionalContext;
        this.updatedAt = LocalDateTime.now();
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

    public Long getBestPracticeTemplateId() {
        return bestPracticeTemplateId;
    }

    public void setBestPracticeTemplateId(Long bestPracticeTemplateId) {
        this.bestPracticeTemplateId = bestPracticeTemplateId;
        this.updatedAt = LocalDateTime.now();
    }

    public boolean isProcessed() {
        return isProcessed;
    }

    public void setProcessed(boolean processed) {
        isProcessed = processed;
        this.updatedAt = LocalDateTime.now();
    }

    public boolean hasContent() {
        return (transcript != null && !transcript.trim().isEmpty()) ||
                (notes != null && !notes.trim().isEmpty()) ||
                (summary != null && !summary.trim().isEmpty()) ||
                (additionalContext != null && !additionalContext.trim().isEmpty());
    }
}
