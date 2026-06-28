package com.excelcharts.model.compensation;

import java.util.ArrayList;
import java.util.List;

public class CompensationAnalytics {
    private String fileName;
    private int sourceRowCount;
    private List<String> warnings = new ArrayList<>();
    private List<CompensationRow> rows = new ArrayList<>();
    private List<PercentilePoint> percentilePoints = new ArrayList<>();
    private List<String> clientPositions = new ArrayList<>();
    private List<String> marketCompanyNames = new ArrayList<>();
    private List<IncomeBenchmarkChart> incomeBenchmarkCharts = new ArrayList<>();
    private List<PayMixGroup> payMixGroups = new ArrayList<>();
    private TotalIncomeAnalysis totalIncomeAnalysis;
    private double maxTotal;
    private double maxComponentTotal;
    private double marketMedianFixed;
    private double marketMedianVariable;
    private CompensationRow clientRow;
    private int clientPositionPercent;
    private boolean marketSampleInsufficient;

    public String getFileName() {
        return fileName;
    }

    public void setFileName(String fileName) {
        this.fileName = fileName;
    }

    public int getSourceRowCount() {
        return sourceRowCount;
    }

    public void setSourceRowCount(int sourceRowCount) {
        this.sourceRowCount = sourceRowCount;
    }

    public List<String> getWarnings() {
        return warnings;
    }

    public void setWarnings(List<String> warnings) {
        this.warnings = warnings;
    }

    public List<CompensationRow> getRows() {
        return rows;
    }

    public void setRows(List<CompensationRow> rows) {
        this.rows = rows;
    }

    public List<PercentilePoint> getPercentilePoints() {
        return percentilePoints;
    }

    public void setPercentilePoints(List<PercentilePoint> percentilePoints) {
        this.percentilePoints = percentilePoints;
    }

    public List<String> getClientPositions() {
        return clientPositions;
    }

    public void setClientPositions(List<String> clientPositions) {
        this.clientPositions = clientPositions;
    }

    public List<String> getMarketCompanyNames() {
        return marketCompanyNames;
    }

    public void setMarketCompanyNames(List<String> marketCompanyNames) {
        this.marketCompanyNames = marketCompanyNames;
    }

    public List<IncomeBenchmarkChart> getIncomeBenchmarkCharts() {
        return incomeBenchmarkCharts;
    }

    public void setIncomeBenchmarkCharts(List<IncomeBenchmarkChart> incomeBenchmarkCharts) {
        this.incomeBenchmarkCharts = incomeBenchmarkCharts;
    }

    public List<PayMixGroup> getPayMixGroups() {
        return payMixGroups;
    }

    public void setPayMixGroups(List<PayMixGroup> payMixGroups) {
        this.payMixGroups = payMixGroups;
    }

    public TotalIncomeAnalysis getTotalIncomeAnalysis() {
        return totalIncomeAnalysis;
    }

    public void setTotalIncomeAnalysis(TotalIncomeAnalysis totalIncomeAnalysis) {
        this.totalIncomeAnalysis = totalIncomeAnalysis;
    }

    public double getMaxTotal() {
        return maxTotal;
    }

    public void setMaxTotal(double maxTotal) {
        this.maxTotal = maxTotal;
    }

    public double getMaxComponentTotal() {
        return maxComponentTotal;
    }

    public void setMaxComponentTotal(double maxComponentTotal) {
        this.maxComponentTotal = maxComponentTotal;
    }

    public double getMarketMedianFixed() {
        return marketMedianFixed;
    }

    public void setMarketMedianFixed(double marketMedianFixed) {
        this.marketMedianFixed = marketMedianFixed;
    }

    public double getMarketMedianVariable() {
        return marketMedianVariable;
    }

    public void setMarketMedianVariable(double marketMedianVariable) {
        this.marketMedianVariable = marketMedianVariable;
    }

    public CompensationRow getClientRow() {
        return clientRow;
    }

    public void setClientRow(CompensationRow clientRow) {
        this.clientRow = clientRow;
    }

    public int getClientPositionPercent() {
        return clientPositionPercent;
    }

    public void setClientPositionPercent(int clientPositionPercent) {
        this.clientPositionPercent = clientPositionPercent;
    }

    public boolean isMarketSampleInsufficient() {
        return marketSampleInsufficient;
    }

    public void setMarketSampleInsufficient(boolean marketSampleInsufficient) {
        this.marketSampleInsufficient = marketSampleInsufficient;
    }

    public static class PercentilePoint {
        private String label;
        private double value;
        private int widthPercent;

        public PercentilePoint(String label, double value, int widthPercent) {
            this.label = label;
            this.value = value;
            this.widthPercent = widthPercent;
        }

        public String getLabel() {
            return label;
        }

        public double getValue() {
            return value;
        }

        public int getWidthPercent() {
            return widthPercent;
        }
    }

    public static class PayMixGroup {
        private String title;
        private List<PayMixRow> rows = new ArrayList<>();

        public PayMixGroup(String title, List<PayMixRow> rows) {
            this.title = title;
            this.rows = rows;
        }

        public String getTitle() {
            return title;
        }

        public List<PayMixRow> getRows() {
            return rows;
        }
    }

    public static class PayMixRow {
        private String label;
        private int fixedSharePercent;
        private int stiSharePercent;
        private int ltiSharePercent;

        public PayMixRow(String label, int fixedSharePercent, int stiSharePercent, int ltiSharePercent) {
            this.label = label;
            this.fixedSharePercent = fixedSharePercent;
            this.stiSharePercent = stiSharePercent;
            this.ltiSharePercent = ltiSharePercent;
        }

        public String getLabel() {
            return label;
        }

        public int getFixedSharePercent() {
            return fixedSharePercent;
        }

        public int getStiSharePercent() {
            return stiSharePercent;
        }

        public int getLtiSharePercent() {
            return ltiSharePercent;
        }
    }

    public static class TotalIncomeAnalysis {
        private String title;
        private String clientPosition;
        private String comparisonRole;
        private String sampleName;
        private List<String> companyNames = new ArrayList<>();
        private List<TotalIncomeBar> bars = new ArrayList<>();
        private List<TotalIncomePoint> points = new ArrayList<>();

        public TotalIncomeAnalysis(String title, String clientPosition, String comparisonRole, String sampleName,
                                   List<String> companyNames, List<TotalIncomeBar> bars, List<TotalIncomePoint> points) {
            this.title = title;
            this.clientPosition = clientPosition;
            this.comparisonRole = comparisonRole;
            this.sampleName = sampleName;
            this.companyNames = companyNames;
            this.bars = bars;
            this.points = points;
        }

        public String getTitle() {
            return title;
        }

        public String getClientPosition() {
            return clientPosition;
        }

        public String getComparisonRole() {
            return comparisonRole;
        }

        public String getSampleName() {
            return sampleName;
        }

        public List<String> getCompanyNames() {
            return companyNames;
        }

        public List<TotalIncomeBar> getBars() {
            return bars;
        }

        public List<TotalIncomePoint> getPoints() {
            return points;
        }
    }

    public static class TotalIncomeBar {
        private String label;
        private int fixedSharePercent;
        private int stiSharePercent;
        private int ltiSharePercent;
        private boolean client;

        public TotalIncomeBar(String label, int fixedSharePercent, int stiSharePercent, int ltiSharePercent, boolean client) {
            this.label = label;
            this.fixedSharePercent = fixedSharePercent;
            this.stiSharePercent = stiSharePercent;
            this.ltiSharePercent = ltiSharePercent;
            this.client = client;
        }

        public String getLabel() {
            return label;
        }

        public int getFixedSharePercent() {
            return fixedSharePercent;
        }

        public int getStiSharePercent() {
            return stiSharePercent;
        }

        public int getLtiSharePercent() {
            return ltiSharePercent;
        }

        public boolean isClient() {
            return client;
        }
    }

    public static class TotalIncomePoint {
        private String label;
        private int xPercent;
        private int yPercent;
        private boolean client;

        public TotalIncomePoint(String label, int xPercent, int yPercent, boolean client) {
            this.label = label;
            this.xPercent = xPercent;
            this.yPercent = yPercent;
            this.client = client;
        }

        public String getLabel() {
            return label;
        }

        public int getXPercent() {
            return xPercent;
        }

        public int getYPercent() {
            return yPercent;
        }

        public boolean isClient() {
            return client;
        }
    }

    public static class IncomeBenchmarkChart {
        private String title;
        private List<BenchmarkBar> bars = new ArrayList<>();

        public IncomeBenchmarkChart(String title, List<BenchmarkBar> bars) {
            this.title = title;
            this.bars = bars;
        }

        public String getTitle() {
            return title;
        }

        public List<BenchmarkBar> getBars() {
            return bars;
        }
    }

    public static class BenchmarkBar {
        private String label;
        private double value;
        private int widthPercent;
        private boolean highlighted;

        public BenchmarkBar(String label, double value, int widthPercent, boolean highlighted) {
            this.label = label;
            this.value = value;
            this.widthPercent = widthPercent;
            this.highlighted = highlighted;
        }

        public String getLabel() {
            return label;
        }

        public double getValue() {
            return value;
        }

        public int getWidthPercent() {
            return widthPercent;
        }

        public boolean isHighlighted() {
            return highlighted;
        }
    }
}
