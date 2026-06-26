package com.proposal.model;

public enum Industry {
    FINANCIAL_SERVICES("Финансовые услуги"),
    PRIVATE_EQUITY("Private Equity"),
    VENTURE_CAPITAL("Венчурный капитал"),
    TECHNOLOGY("Технологии"),
    INDUSTRIAL("Промышленность"),
    ENERGY("Энергетика"),
    HEALTHCARE("Здравоохранение"),
    CONSUMER("Потребительский сектор"),
    OTHER("Другое");

    private final String label;

    Industry(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
