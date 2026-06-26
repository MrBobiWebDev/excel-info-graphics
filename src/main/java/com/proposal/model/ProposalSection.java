package com.proposal.model;

import jakarta.persistence.*;

@Entity
@Table(name = "proposal_sections")
public class ProposalSection {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private int sectionNumber;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private String description;

    @Column(columnDefinition = "TEXT")
    private String content;

    @Column(nullable = false)
    private boolean completed;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "proposal_id", nullable = false)
    private CommercialProposal proposal;

    public ProposalSection() {
    }

    public ProposalSection(int sectionNumber, String name, String description) {
        this.sectionNumber = sectionNumber;
        this.name = name;
        this.description = description;
        this.content = "";
        this.completed = false;
    }

    public Long getId() {
        return id;
    }

    public int getSectionNumber() {
        return sectionNumber;
    }

    public void setSectionNumber(int sectionNumber) {
        this.sectionNumber = sectionNumber;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public boolean isCompleted() {
        return completed;
    }

    public void setCompleted(boolean completed) {
        this.completed = completed;
    }

    public CommercialProposal getProposal() {
        return proposal;
    }

    public void setProposal(CommercialProposal proposal) {
        this.proposal = proposal;
    }

    public String getStatus() {
        if (completed) {
            return "готово";
        } else if (content != null && !content.trim().isEmpty()) {
            return "в работе";
        } else {
            return "не начато";
        }
    }
}
