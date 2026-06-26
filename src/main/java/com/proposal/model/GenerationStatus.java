package com.proposal.model;

public enum GenerationStatus {
    PENDING("Ожидание"),
    STARTED("Начата"),
    IN_PROGRESS("В процессе"),
    SUCCESS("Успешно"),
    FAILED("Ошибка"),
    CANCELLED("Отменена");

    private final String label;

    GenerationStatus(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
