package com.proposal.model;

public enum ProposalStatus {
    DRAFT("Черновик"),
    IN_PROGRESS("В работе"),
    READY_FOR_REVIEW("Готово к проверке"),
    APPROVED("Одобрено");

    private final String label;

    ProposalStatus(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
