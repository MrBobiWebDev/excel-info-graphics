package com.proposal.model;

public enum ServiceType {
    EXECUTIVE_SEARCH("Поиск руководителей"),
    BOARD_SEARCH("Поиск в совет директоров"),
    EXECUTIVE_INSIGHT("Executive Insight"),
    TOP_ROLE_ASSESSMENT("Оценка для ТОП ролей"),
    OTHER("Другое");

    private final String label;

    ServiceType(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
