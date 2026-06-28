package com.excelcharts.service;

import com.excelcharts.model.compensation.CompensationAnalytics;
import com.excelcharts.model.compensation.CompensationRow;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.FormulaEvaluator;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;
import org.apache.poi.ss.util.CellRangeAddress;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

@Service
public class CompensationAnalyticsService {
    private static final int MAX_HEADER_SCAN_ROWS = 12;

    public CompensationAnalytics analyze(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("Загрузите Excel-файл");
        }

        String fileName = file.getOriginalFilename() == null ? "report.xlsx" : file.getOriginalFilename();
        if (!fileName.toLowerCase(Locale.ROOT).endsWith(".xlsx") && !fileName.toLowerCase(Locale.ROOT).endsWith(".xls")) {
            throw new IllegalArgumentException("Поддерживаются файлы Excel .xlsx и .xls");
        }

        try (InputStream inputStream = file.getInputStream();
             Workbook workbook = WorkbookFactory.create(inputStream)) {
            Sheet sheet = workbook.getSheetAt(0);
            DataFormatter formatter = new DataFormatter(new Locale("ru", "RU"));
            FormulaEvaluator evaluator = workbook.getCreationHelper().createFormulaEvaluator();

            int headerEndRow = detectHeaderEndRow(sheet, formatter, evaluator);
            ColumnMap columns = detectColumns(sheet, headerEndRow, formatter, evaluator);
            List<CompensationRow> rows = readRows(sheet, headerEndRow + 1, columns, formatter, evaluator);

            CompensationAnalytics analytics = buildAnalytics(rows);
            analytics.setFileName(fileName);
            analytics.setSourceRowCount(rows.size());
            addWarnings(analytics, columns, rows);
            return analytics;
        } catch (IllegalArgumentException e) {
            throw e;
        } catch (Exception e) {
            throw new IllegalArgumentException("Не получилось прочитать Excel-файл: " + e.getMessage(), e);
        }
    }

    private int detectHeaderEndRow(Sheet sheet, DataFormatter formatter, FormulaEvaluator evaluator) {
        int headerEnd = Math.min(2, Math.max(0, sheet.getLastRowNum()));
        int scanLimit = Math.min(MAX_HEADER_SCAN_ROWS, sheet.getLastRowNum());
        for (int rowIndex = 0; rowIndex <= scanLimit; rowIndex++) {
            Row row = sheet.getRow(rowIndex);
            String text = rowText(sheet, row, formatter, evaluator);
            String normalized = normalize(text);
            if (normalized.contains("fixed") || normalized.contains("sti") || normalized.contains("lti")
                    || normalized.contains("оклад") || normalized.contains("вознаграждение")
                    || normalized.contains("рублей gross") || normalized.contains("количество окладов")) {
                headerEnd = rowIndex;
            }
        }
        return headerEnd;
    }

    private ColumnMap detectColumns(Sheet sheet, int headerEndRow, DataFormatter formatter, FormulaEvaluator evaluator) {
        ColumnMap columns = new ColumnMap();
        int lastColumn = 0;
        for (int rowIndex = 0; rowIndex <= headerEndRow; rowIndex++) {
            Row row = sheet.getRow(rowIndex);
            if (row != null) {
                lastColumn = Math.max(lastColumn, row.getLastCellNum());
            }
        }

        for (int col = 0; col < lastColumn; col++) {
            String header = combinedHeader(sheet, headerEndRow, col, formatter, evaluator);
            String normalized = normalize(header);

            if (columns.positionName < 0 && containsAny(normalized, "наименование должности в компании", "должность в компании")) {
                columns.positionName = col;
            } else if (columns.functionArea < 0 && containsAny(normalized, "функциональная область")) {
                columns.functionArea = col;
            } else if (columns.typicalPositionName < 0 && containsAny(normalized, "типовой должности", "типовая должность")) {
                columns.typicalPositionName = col;
            } else if (columns.level < 0 && containsAny(normalized, "уровень должности")) {
                columns.level = col;
            } else if (columns.city < 0 && containsAny(normalized, "город")) {
                columns.city = col;
            } else if (isFixedAnnualHeader(normalized)) {
                columns.fixedAnnual = col;
            } else if (isFixedMonthlyHeader(normalized)) {
                columns.fixedMonthly = col;
            } else if (isStiAmountHeader(normalized)) {
                columns.stiAmount = col;
            } else if (isStiMonthsHeader(normalized)) {
                columns.stiMonths = col;
            } else if (isStiPercentHeader(normalized)) {
                columns.stiPercent = col;
            } else if (isLtiAmountHeader(normalized)) {
                columns.ltiAmount = col;
            } else if (isLtiMonthsHeader(normalized)) {
                columns.ltiMonths = col;
            } else if (isLtiPercentHeader(normalized)) {
                columns.ltiPercent = col;
            }
        }
        return columns;
    }

    private List<CompensationRow> readRows(Sheet sheet, int startRow, ColumnMap columns, DataFormatter formatter, FormulaEvaluator evaluator) {
        List<CompensationRow> rows = new ArrayList<>();
        int companyIndex = 1;
        for (int rowIndex = startRow; rowIndex <= sheet.getLastRowNum(); rowIndex++) {
            Row excelRow = sheet.getRow(rowIndex);
            if (excelRow == null || rowText(sheet, excelRow, formatter, evaluator).isBlank()) {
                continue;
            }

            double fixedAnnual = numberAt(excelRow, columns.fixedAnnual, formatter, evaluator);
            if (fixedAnnual == 0 && columns.fixedMonthly >= 0) {
                fixedAnnual = numberAt(excelRow, columns.fixedMonthly, formatter, evaluator) * 12;
            }
            double stiAmount = numberAt(excelRow, columns.stiAmount, formatter, evaluator);
            double ltiAmount = numberAt(excelRow, columns.ltiAmount, formatter, evaluator);
            if (fixedAnnual == 0 && stiAmount == 0 && ltiAmount == 0) {
                continue;
            }

            CompensationRow row = new CompensationRow();
            row.setSourceRowNumber(rowIndex + 1);
            row.setPositionName(textAt(excelRow, columns.positionName, formatter, evaluator));
            row.setFunctionArea(textAt(excelRow, columns.functionArea, formatter, evaluator));
            row.setTypicalPositionName(textAt(excelRow, columns.typicalPositionName, formatter, evaluator));
            row.setLevel(textAt(excelRow, columns.level, formatter, evaluator));
            row.setCity(textAt(excelRow, columns.city, formatter, evaluator));
            row.setFixedAnnual(fixedAnnual);
            row.setStiAmount(stiAmount);
            row.setStiMonths(numberAt(excelRow, columns.stiMonths, formatter, evaluator));
            row.setStiPercent(normalizedPercent(numberAt(excelRow, columns.stiPercent, formatter, evaluator)));
            row.setLtiAmount(ltiAmount);
            row.setLtiMonths(numberAt(excelRow, columns.ltiMonths, formatter, evaluator));
            row.setLtiPercent(normalizedPercent(numberAt(excelRow, columns.ltiPercent, formatter, evaluator)));

            String label = firstNonBlank(row.getPositionName(), row.getTypicalPositionName(), "Компания " + companyIndex);
            row.setClient(isClientLike(label, row.getSourceRowNumber(), companyIndex));
            row.setLabel(row.isClient() ? "Компания" : label);
            rows.add(row);
            companyIndex++;
        }
        return rows;
    }

    private CompensationAnalytics buildAnalytics(List<CompensationRow> rows) {
        CompensationAnalytics analytics = new CompensationAnalytics();
        analytics.setRows(rows);
        analytics.setMarketSampleInsufficient(rows.size() < 2);
        analytics.setMaxTotal(rows.stream().mapToDouble(CompensationRow::getTargetTotal).max().orElse(1));
        analytics.setMaxComponentTotal(rows.stream().mapToDouble(CompensationRow::getTargetTotal).max().orElse(1));
        analytics.setMarketMedianFixed(percentile(rows.stream().map(CompensationRow::getFixedAnnual).toList(), 50));
        analytics.setMarketMedianVariable(percentile(rows.stream().map(CompensationRow::getVariableAmount).toList(), 50));

        CompensationRow client = rows.stream().filter(CompensationRow::isClient).findFirst()
                .orElse(rows.isEmpty() ? null : rows.get(0));
        if (client != null) {
            client.setClient(true);
        }
        analytics.setClientRow(client);
        analytics.setClientPositionPercent(client == null ? 8 : boundedPercent(client.getTargetTotal(), analytics.getMaxTotal()));
        analytics.setClientPositions(clientPositions(client));
        analytics.setMarketCompanyNames(marketCompanyNames(rows, client));

        double maxFixedAnnual = rows.stream().mapToDouble(CompensationRow::getFixedAnnual).max().orElse(1);
        double maxVariableAmount = rows.stream().mapToDouble(CompensationRow::getVariableAmount).max().orElse(1);
        for (CompensationRow row : rows) {
            double total = row.getTargetTotal();
            row.setFixedSharePercent(total > 0 ? (int) Math.round(row.getFixedAnnual() / total * 100) : 0);
            row.setStiSharePercent(total > 0 ? (int) Math.round(row.getStiAmount() / total * 100) : 0);
            row.setLtiSharePercent(Math.max(0, 100 - row.getFixedSharePercent() - row.getStiSharePercent()));
            row.setStrategyXPercent(boundedPercent(row.getFixedAnnual(), maxFixedAnnual));
            row.setStrategyYPercent(boundedPercent(row.getVariableAmount(), maxVariableAmount));
        }

        List<Double> totals = rows.stream()
                .map(CompensationRow::getTargetTotal)
                .filter(value -> value > 0)
                .sorted()
                .toList();
        double max = totals.stream().mapToDouble(Double::doubleValue).max().orElse(1);
        int[] percentileValues = {90, 75, 50, 25, 10};
        for (int p : percentileValues) {
            double value = percentile(totals, p);
            int width = (int) Math.max(8, Math.round(value / max * 100));
            analytics.getPercentilePoints().add(new CompensationAnalytics.PercentilePoint(p + "p", value, width));
        }
        analytics.setIncomeBenchmarkCharts(incomeBenchmarkCharts(rows, client));
        analytics.setPayMixGroups(payMixGroups(rows));
        analytics.setTotalIncomeAnalysis(totalIncomeAnalysis(rows, client));
        return analytics;
    }

    private CompensationAnalytics.TotalIncomeAnalysis totalIncomeAnalysis(List<CompensationRow> rows, CompensationRow client) {
        List<CompensationRow> sourceRows = rows.stream()
                .filter(row -> row.getTargetTotal() > 0)
                .toList();
        if (sourceRows.isEmpty()) {
            return null;
        }

        List<CompensationRow> marketRows = sourceRows.stream()
                .filter(row -> !row.isClient())
                .toList();
        if (marketRows.isEmpty()) {
            marketRows = sourceRows;
        }

        String level = firstNonBlank(client == null ? "" : client.getLevel(), sourceRows.get(0).getLevel(), "1");
        String title = "Анализ совокупного дохода: Уровень " + level;
        String clientPosition = firstNonBlank(
                client == null ? "" : client.getTypicalPositionName(),
                client == null ? "" : client.getPositionName(),
                "Клиентская должность"
        );
        String comparisonRole = firstNonBlank(
                client == null ? "" : client.getFunctionArea(),
                client == null ? "" : client.getTypicalPositionName(),
                "сопоставимые должности и функции"
        );
        String sampleName = "Выборка компаний: " + marketRows.size() + " компаний";
        List<String> companyNames = marketCompanyNames(sourceRows, client).stream().limit(20).toList();

        List<CompensationAnalytics.TotalIncomeBar> bars = new ArrayList<>();
        List<CompensationRow> barRows = sourceRows.stream()
                .sorted(Comparator.comparingInt(CompensationRow::getFixedSharePercent).reversed())
                .limit(20)
                .toList();
        int index = 1;
        for (CompensationRow row : barRows) {
            bars.add(new CompensationAnalytics.TotalIncomeBar(
                    row.isClient() ? "Клиент" : "Компания " + index,
                    row.getFixedSharePercent(),
                    row.getStiSharePercent(),
                    row.getLtiSharePercent(),
                    row.isClient()
            ));
            if (!row.isClient()) {
                index++;
            }
        }
        if (client != null && bars.stream().noneMatch(CompensationAnalytics.TotalIncomeBar::isClient)) {
            bars.add(new CompensationAnalytics.TotalIncomeBar(
                    "Клиент",
                    client.getFixedSharePercent(),
                    client.getStiSharePercent(),
                    client.getLtiSharePercent(),
                    true
            ));
        }

        double maxFixed = sourceRows.stream().mapToDouble(CompensationRow::getFixedAnnual).max().orElse(1);
        double maxVariable = sourceRows.stream().mapToDouble(CompensationRow::getVariableAmount).max().orElse(1);
        List<CompensationAnalytics.TotalIncomePoint> points = new ArrayList<>();
        int pointIndex = 1;
        for (CompensationRow row : sourceRows.stream().limit(20).toList()) {
            points.add(new CompensationAnalytics.TotalIncomePoint(
                    row.isClient() ? "Клиент" : "Компания " + pointIndex,
                    boundedChartPercent(row.getFixedAnnual(), maxFixed),
                    boundedChartPercent(row.getVariableAmount(), maxVariable),
                    row.isClient()
            ));
            if (!row.isClient()) {
                pointIndex++;
            }
        }

        return new CompensationAnalytics.TotalIncomeAnalysis(title, clientPosition, comparisonRole, sampleName, companyNames, bars, points);
    }

    private int boundedChartPercent(double value, double max) {
        if (max <= 0) return 0;
        return (int) Math.min(100, Math.max(0, Math.round(value / max * 100)));
    }
    private List<CompensationAnalytics.PayMixGroup> payMixGroups(List<CompensationRow> rows) {
        List<CompensationRow> sourceRows = rows.stream()
                .filter(row -> row.getTargetTotal() > 0)
                .toList();
        if (sourceRows.isEmpty()) {
            return List.of(
                    new CompensationAnalytics.PayMixGroup("Средний менеджмент (CEO-2 и ниже)", List.of()),
                    new CompensationAnalytics.PayMixGroup("Рядовые сотрудники (часто, не руководители)", List.of())
            );
        }

        List<CompensationRow> managementRows = sourceRows.stream()
                .filter(this::isMiddleManagement)
                .limit(21)
                .toList();
        List<CompensationRow> staffRows = sourceRows.stream()
                .filter(row -> !isMiddleManagement(row))
                .limit(10)
                .toList();

        if (managementRows.isEmpty() || staffRows.isEmpty()) {
            int split = Math.max(1, Math.min(sourceRows.size() - 1, (int) Math.ceil(sourceRows.size() * 0.58)));
            managementRows = sourceRows.stream().limit(split).toList();
            staffRows = sourceRows.stream().skip(split).limit(10).toList();
        }
        if (staffRows.isEmpty()) {
            staffRows = sourceRows.stream().limit(Math.min(10, sourceRows.size())).toList();
        }

        return List.of(
                new CompensationAnalytics.PayMixGroup("Средний менеджмент (CEO-2 и ниже)", payMixRows(managementRows, "Сотрудник")),
                new CompensationAnalytics.PayMixGroup("Рядовые сотрудники (часто, не руководители)", payMixRows(staffRows, "Сотрудник"))
        );
    }

    private List<CompensationAnalytics.PayMixRow> payMixRows(List<CompensationRow> rows, String labelPrefix) {
        List<CompensationAnalytics.PayMixRow> result = new ArrayList<>();
        for (int i = 0; i < rows.size(); i++) {
            CompensationRow row = rows.get(i);
            result.add(new CompensationAnalytics.PayMixRow(
                    labelPrefix + " " + (i + 1),
                    row.getFixedSharePercent(),
                    row.getStiSharePercent(),
                    row.getLtiSharePercent()
            ));
        }
        return result;
    }

    private boolean isMiddleManagement(CompensationRow row) {
        String combined = normalize(firstNonBlank(row.getPositionName(), "") + " "
                + firstNonBlank(row.getTypicalPositionName(), "") + " "
                + firstNonBlank(row.getLevel(), ""));
        if (containsAny(combined, "директор", "руковод", "менедж", "началь", "управля", "head", "lead", "manager", "director")) {
            return true;
        }
        double level = parseNumber(row.getLevel());
        return level > 0 && level <= 25;
    }
    private List<CompensationAnalytics.IncomeBenchmarkChart> incomeBenchmarkCharts(List<CompensationRow> rows, CompensationRow client) {
        List<CompensationRow> marketRows = rows.stream()
                .filter(row -> !row.isClient())
                .toList();
        if (marketRows.size() < 2) {
            marketRows = rows;
        }

        return List.of(
                new CompensationAnalytics.IncomeBenchmarkChart(
                        "Фиксированный доход (FIX), год",
                        benchmarkBars(marketRows.stream().map(CompensationRow::getFixedAnnual).toList(), client == null ? 0 : client.getFixedAnnual())
                ),
                new CompensationAnalytics.IncomeBenchmarkChart(
                        "Годовой доход (FIX + STI)",
                        benchmarkBars(marketRows.stream().map(CompensationRow::getTargetCash).toList(), client == null ? 0 : client.getTargetCash())
                ),
                new CompensationAnalytics.IncomeBenchmarkChart(
                        "Совокупный доход (FIX + STI + LTI)",
                        benchmarkBars(marketRows.stream().map(CompensationRow::getTargetTotal).toList(), client == null ? 0 : client.getTargetTotal())
                )
        );
    }

    private List<CompensationAnalytics.BenchmarkBar> benchmarkBars(List<Double> marketValues, double clientValue) {
        double p90 = percentile(marketValues, 90);
        double p75 = percentile(marketValues, 75);
        double median = percentile(marketValues, 50);
        double p25 = percentile(marketValues, 25);
        double p10 = percentile(marketValues, 10);
        double max = List.of(p90, p75, median, p25, p10, clientValue).stream()
                .mapToDouble(Double::doubleValue)
                .max()
                .orElse(1);

        List<CompensationAnalytics.BenchmarkBar> bars = new ArrayList<>();
        bars.add(new CompensationAnalytics.BenchmarkBar("90p", p90, barWidth(p90, max), false));
        bars.add(new CompensationAnalytics.BenchmarkBar("75p", p75, barWidth(p75, max), false));
        if (clientValue > 0) {
            bars.add(new CompensationAnalytics.BenchmarkBar("Компания\n(среднее)", clientValue, barWidth(clientValue, max), true));
        }
        bars.add(new CompensationAnalytics.BenchmarkBar("Med", median, barWidth(median, max), false));
        bars.add(new CompensationAnalytics.BenchmarkBar("25p", p25, barWidth(p25, max), false));
        bars.add(new CompensationAnalytics.BenchmarkBar("10p", p10, barWidth(p10, max), false));
        return bars;
    }

    private int barWidth(double value, double max) {
        if (value <= 0 || max <= 0) return 4;
        return (int) Math.max(8, Math.round(value / max * 100));
    }

    private List<String> clientPositions(CompensationRow client) {
        if (client == null) {
            return List.of("Клиентская должность");
        }
        List<String> positions = new ArrayList<>();
        if (client.getTypicalPositionName() != null
                && !client.getTypicalPositionName().isBlank()
                && positions.stream().noneMatch(client.getTypicalPositionName()::equalsIgnoreCase)) {
            positions.add(client.getTypicalPositionName());
        }
        if (client.getPositionName() != null
                && !client.getPositionName().isBlank()
                && !normalize(client.getPositionName()).equals("компания")
                && positions.stream().noneMatch(client.getPositionName()::equalsIgnoreCase)) {
            positions.add(client.getPositionName());
        }
        if (positions.isEmpty()) {
            positions.add("Клиентская должность");
        }
        return positions;
    }

    private List<String> marketCompanyNames(List<CompensationRow> rows, CompensationRow client) {
        return rows.stream()
                .filter(row -> client == null || row != client)
                .map(row -> firstNonBlank(row.getPositionName(), row.getLabel()))
                .filter(value -> value != null && !value.isBlank())
                .limit(10)
                .toList();
    }

    private int boundedPercent(double value, double max) {
        if (max <= 0) return 8;
        return (int) Math.min(94, Math.max(6, Math.round(value / max * 100)));
    }

    private void addWarnings(CompensationAnalytics analytics, ColumnMap columns, List<CompensationRow> rows) {
        if (rows.isEmpty()) {
            analytics.getWarnings().add("Не нашла строк с числовыми данными по FIX/STI/LTI.");
        }
        if (rows.size() == 1) {
            analytics.getWarnings().add("Загружена 1 строка: для рыночных перцентилей P10-P90 нужно несколько компаний. Пока показан один бенчмарк по загруженной компании.");
        }
        if (columns.fixedAnnual < 0 && columns.fixedMonthly < 0) {
            analytics.getWarnings().add("Не найдена колонка годового или месячного FIX. Проверьте шапку Excel.");
        }
        if (columns.stiAmount < 0) {
            analytics.getWarnings().add("Не найдена колонка STI в рублях, график структуры может быть неполным.");
        }
        if (columns.ltiAmount < 0) {
            analytics.getWarnings().add("Не найдена колонка LTI в рублях, график структуры может быть неполным.");
        }
    }

    private String rowText(Sheet sheet, Row row, DataFormatter formatter, FormulaEvaluator evaluator) {
        if (row == null) return "";
        StringBuilder result = new StringBuilder();
        short lastCellNum = row.getLastCellNum();
        for (int col = 0; col < lastCellNum; col++) {
            String value = cellText(sheet, row.getRowNum(), col, formatter, evaluator);
            if (!value.isBlank()) {
                result.append(value).append(' ');
            }
        }
        return result.toString().trim();
    }

    private String combinedHeader(Sheet sheet, int headerEndRow, int col, DataFormatter formatter, FormulaEvaluator evaluator) {
        List<String> parts = new ArrayList<>();
        for (int rowIndex = 0; rowIndex <= headerEndRow; rowIndex++) {
            String value = cellText(sheet, rowIndex, col, formatter, evaluator);
            if (value.isBlank()) {
                value = nearestLeftHeaderText(sheet, rowIndex, col, formatter, evaluator);
            }
            if (!value.isBlank() && parts.stream().noneMatch(value::equalsIgnoreCase)) {
                parts.add(value);
            }
        }
        return String.join(" ", parts);
    }

    private String nearestLeftHeaderText(Sheet sheet, int rowIndex, int col, DataFormatter formatter, FormulaEvaluator evaluator) {
        for (int left = col - 1; left >= 0; left--) {
            String value = cellText(sheet, rowIndex, left, formatter, evaluator);
            if (!value.isBlank()) {
                return value;
            }
        }
        return "";
    }

    private String cellText(Sheet sheet, int rowIndex, int col, DataFormatter formatter, FormulaEvaluator evaluator) {
        Cell cell = effectiveCell(sheet, rowIndex, col);
        if (cell == null) return "";
        return formatter.formatCellValue(cell, evaluator).trim();
    }

    private Cell effectiveCell(Sheet sheet, int rowIndex, int col) {
        Row row = sheet.getRow(rowIndex);
        Cell directCell = row == null ? null : row.getCell(col);
        if (directCell != null && !directCell.toString().isBlank()) {
            return directCell;
        }

        for (CellRangeAddress region : sheet.getMergedRegions()) {
            if (region.isInRange(rowIndex, col)) {
                Row firstRow = sheet.getRow(region.getFirstRow());
                return firstRow == null ? null : firstRow.getCell(region.getFirstColumn());
            }
        }
        return directCell;
    }

    private String textAt(Row row, int col, DataFormatter formatter, FormulaEvaluator evaluator) {
        if (row == null || col < 0) return "";
        Cell cell = row.getCell(col);
        return cell == null ? "" : formatter.formatCellValue(cell, evaluator).trim();
    }

    private double numberAt(Row row, int col, DataFormatter formatter, FormulaEvaluator evaluator) {
        if (row == null || col < 0) return 0;
        Cell cell = row.getCell(col);
        if (cell == null) return 0;
        switch (cell.getCellType()) {
            case NUMERIC:
                return cell.getNumericCellValue();
            case FORMULA:
                try {
                    return evaluator.evaluate(cell).getNumberValue();
                } catch (Exception ignored) {
                    return parseNumber(formatter.formatCellValue(cell, evaluator));
                }
            default:
                return parseNumber(formatter.formatCellValue(cell, evaluator));
        }
    }

    private double parseNumber(String raw) {
        if (raw == null || raw.isBlank()) return 0;
        String normalized = raw.replace('\u00A0', ' ')
                .replace("₽", "")
                .replace("рублей", "")
                .replace("руб.", "")
                .replace("руб", "")
                .replace("%", "")
                .replaceAll("[^0-9,.-]", "")
                .replace(",", ".");
        if (normalized.isBlank() || normalized.equals("-")) return 0;
        try {
            return Double.parseDouble(normalized);
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    private double normalizedPercent(double value) {
        if (value > 0 && value <= 5) {
            return value * 100;
        }
        return value;
    }

    private double percentile(List<Double> values, int percentile) {
        List<Double> sorted = values.stream()
                .filter(value -> value != null && value > 0)
                .sorted(Comparator.naturalOrder())
                .toList();
        if (sorted.isEmpty()) return 0;
        if (sorted.size() == 1) return sorted.get(0);
        double index = percentile / 100.0 * (sorted.size() - 1);
        int lower = (int) Math.floor(index);
        int upper = (int) Math.ceil(index);
        if (lower == upper) return sorted.get(lower);
        double weight = index - lower;
        return sorted.get(lower) * (1 - weight) + sorted.get(upper) * weight;
    }

    private String normalize(String value) {
        return value == null ? "" : value
                .toLowerCase(Locale.ROOT)
                .replace('\u00A0', ' ')
                .replaceAll("\\s+", " ")
                .trim();
    }

    private boolean containsAny(String value, String... needles) {
        for (String needle : needles) {
            if (value.contains(needle)) return true;
        }
        return false;
    }

    private boolean isFixedAnnualHeader(String header) {
        return containsAny(header, "fixed", "базовый оклад", "fix")
                && containsAny(header, "в год", "annual", "годовой")
                && !header.contains("sti")
                && !header.contains("lti");
    }

    private boolean isFixedMonthlyHeader(String header) {
        return containsAny(header, "fixed", "базовый оклад", "fix")
                && containsAny(header, "в месяц", "monthly", "месяц")
                && !header.contains("sti")
                && !header.contains("lti");
    }

    private boolean isStiAmountHeader(String header) {
        return header.contains("sti") && containsAny(header, "руб", "gross") && !header.contains("%") && !header.contains("количество");
    }

    private boolean isStiMonthsHeader(String header) {
        return header.contains("sti") && containsAny(header, "количество окладов", "окладов");
    }

    private boolean isStiPercentHeader(String header) {
        return header.contains("sti") && containsAny(header, "%", "процент", "базового годового");
    }

    private boolean isLtiAmountHeader(String header) {
        return header.contains("lti") && containsAny(header, "руб", "gross") && !header.contains("%") && !header.contains("количество");
    }

    private boolean isLtiMonthsHeader(String header) {
        return header.contains("lti") && containsAny(header, "количество окладов", "окладов");
    }

    private boolean isLtiPercentHeader(String header) {
        return header.contains("lti") && containsAny(header, "%", "процент", "базового годового");
    }

    private String firstNonBlank(String... values) {
        for (String value : values) {
            if (value != null && !value.isBlank() && !value.equals("-")) return value;
        }
        return "";
    }

    private boolean isClientLike(String label, int rowNumber, int companyIndex) {
        String normalized = normalize(label);
        return normalized.contains("клиент") || normalized.equals("компания") || normalized.equals("пример") || companyIndex == 1;
    }

    private static class ColumnMap {
        int positionName = -1;
        int functionArea = -1;
        int typicalPositionName = -1;
        int level = -1;
        int city = -1;
        int fixedMonthly = -1;
        int fixedAnnual = -1;
        int stiAmount = -1;
        int stiMonths = -1;
        int stiPercent = -1;
        int ltiAmount = -1;
        int ltiMonths = -1;
        int ltiPercent = -1;
    }
}
