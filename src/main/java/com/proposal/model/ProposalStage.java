package com.proposal.model;

import jakarta.persistence.*;

@Entity
@Table(name = "proposal_stages")
public class ProposalStage {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private int number;

    @Column(nullable = false)
    private String title;

    @Column(nullable = false)
    private String subtitle;

    @Column(columnDefinition = "TEXT")
    private String content;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "proposal_id", nullable = false)
    private CommercialProposal proposal;

    public ProposalStage() {
    }

    public ProposalStage(int number, String title, String subtitle, String content) {
        this.number = number;
        this.title = title;
        this.subtitle = subtitle;
        this.content = content;
    }

    public Long getId() {
        return id;
    }

    public int getNumber() {
        return number;
    }

    public void setNumber(int number) {
        this.number = number;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getSubtitle() {
        return subtitle;
    }

    public void setSubtitle(String subtitle) {
        this.subtitle = subtitle;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public CommercialProposal getProposal() {
        return proposal;
    }

    public void setProposal(CommercialProposal proposal) {
        this.proposal = proposal;
    }
}
