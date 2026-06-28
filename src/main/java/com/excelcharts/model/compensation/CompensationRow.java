package com.excelcharts.model.compensation;

public class CompensationRow {
    private int sourceRowNumber;
    private String label;
    private String positionName;
    private String functionArea;
    private String typicalPositionName;
    private String level;
    private String city;
    private double fixedAnnual;
    private double stiAmount;
    private double stiMonths;
    private double stiPercent;
    private double ltiAmount;
    private double ltiMonths;
    private double ltiPercent;
    private boolean client;
    private int fixedSharePercent;
    private int stiSharePercent;
    private int ltiSharePercent;
    private int strategyXPercent;
    private int strategyYPercent;

    public int getSourceRowNumber() {
        return sourceRowNumber;
    }

    public void setSourceRowNumber(int sourceRowNumber) {
        this.sourceRowNumber = sourceRowNumber;
    }

    public String getLabel() {
        return label;
    }

    public void setLabel(String label) {
        this.label = label;
    }

    public String getPositionName() {
        return positionName;
    }

    public void setPositionName(String positionName) {
        this.positionName = positionName;
    }

    public String getFunctionArea() {
        return functionArea;
    }

    public void setFunctionArea(String functionArea) {
        this.functionArea = functionArea;
    }

    public String getTypicalPositionName() {
        return typicalPositionName;
    }

    public void setTypicalPositionName(String typicalPositionName) {
        this.typicalPositionName = typicalPositionName;
    }

    public String getLevel() {
        return level;
    }

    public void setLevel(String level) {
        this.level = level;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public double getFixedAnnual() {
        return fixedAnnual;
    }

    public void setFixedAnnual(double fixedAnnual) {
        this.fixedAnnual = fixedAnnual;
    }

    public double getStiAmount() {
        return stiAmount;
    }

    public void setStiAmount(double stiAmount) {
        this.stiAmount = stiAmount;
    }

    public double getStiMonths() {
        return stiMonths;
    }

    public void setStiMonths(double stiMonths) {
        this.stiMonths = stiMonths;
    }

    public double getStiPercent() {
        return stiPercent;
    }

    public void setStiPercent(double stiPercent) {
        this.stiPercent = stiPercent;
    }

    public double getLtiAmount() {
        return ltiAmount;
    }

    public void setLtiAmount(double ltiAmount) {
        this.ltiAmount = ltiAmount;
    }

    public double getLtiMonths() {
        return ltiMonths;
    }

    public void setLtiMonths(double ltiMonths) {
        this.ltiMonths = ltiMonths;
    }

    public double getLtiPercent() {
        return ltiPercent;
    }

    public void setLtiPercent(double ltiPercent) {
        this.ltiPercent = ltiPercent;
    }

    public boolean isClient() {
        return client;
    }

    public void setClient(boolean client) {
        this.client = client;
    }

    public int getFixedSharePercent() {
        return fixedSharePercent;
    }

    public void setFixedSharePercent(int fixedSharePercent) {
        this.fixedSharePercent = fixedSharePercent;
    }

    public int getStiSharePercent() {
        return stiSharePercent;
    }

    public void setStiSharePercent(int stiSharePercent) {
        this.stiSharePercent = stiSharePercent;
    }

    public int getLtiSharePercent() {
        return ltiSharePercent;
    }

    public void setLtiSharePercent(int ltiSharePercent) {
        this.ltiSharePercent = ltiSharePercent;
    }

    public int getStrategyXPercent() {
        return strategyXPercent;
    }

    public void setStrategyXPercent(int strategyXPercent) {
        this.strategyXPercent = strategyXPercent;
    }

    public int getStrategyYPercent() {
        return strategyYPercent;
    }

    public void setStrategyYPercent(int strategyYPercent) {
        this.strategyYPercent = strategyYPercent;
    }

    public double getTargetCash() {
        return fixedAnnual + stiAmount;
    }

    public double getTargetTotal() {
        return fixedAnnual + stiAmount + ltiAmount;
    }

    public double getVariableAmount() {
        return stiAmount + ltiAmount;
    }
}
