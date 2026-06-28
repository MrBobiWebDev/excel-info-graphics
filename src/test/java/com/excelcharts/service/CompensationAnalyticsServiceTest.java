package com.excelcharts.service;

import com.excelcharts.model.compensation.CompensationAnalytics;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;

import java.io.ByteArrayOutputStream;

import static org.assertj.core.api.Assertions.assertThat;

class CompensationAnalyticsServiceTest {
    @Test
    void analyzesMergedCompensationHeader() throws Exception {
        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("Data");

        Row groupHeader = sheet.createRow(0);
        groupHeader.createCell(0).setCellValue("№ п/п");
        groupHeader.createCell(1).setCellValue("Наименование должности в Компании");
        groupHeader.createCell(2).setCellValue("Функциональная область");
        groupHeader.createCell(3).setCellValue("Наименование типовой должности Исследования");
        groupHeader.createCell(4).setCellValue("Уровень должности");
        groupHeader.createCell(5).setCellValue("Город");
        groupHeader.createCell(6).setCellValue("Fixed Income (Base salary, FIX)");
        groupHeader.createCell(8).setCellValue("Target Short-term incentive (STI)");
        groupHeader.createCell(11).setCellValue("Target Long-term incentive (LTI)");
        sheet.addMergedRegion(new org.apache.poi.ss.util.CellRangeAddress(0, 0, 6, 7));
        sheet.addMergedRegion(new org.apache.poi.ss.util.CellRangeAddress(0, 0, 8, 10));
        sheet.addMergedRegion(new org.apache.poi.ss.util.CellRangeAddress(0, 0, 11, 13));

        Row subHeader = sheet.createRow(1);
        String[] headers = {"", "", "", "", "", "", "в месяц", "в год", "рублей gross", "количество окладов", "% от базового годового оклада", "рублей gross", "количество окладов", "% от базового годового оклада"};
        for (int i = 0; i < headers.length; i++) {
            subHeader.createCell(i).setCellValue(headers[i]);
        }

        Row data = sheet.createRow(2);
        Object[] values = {"Пример", "Компания", "Логистика", "Директор по логистике", "21", "Москва", 950000, 11400000, 6000000, 6.3, 52.6, 5500000, 5.8, 48.2};
        for (int i = 0; i < values.length; i++) {
            if (values[i] instanceof Number number) {
                data.createCell(i).setCellValue(number.doubleValue());
            } else {
                data.createCell(i).setCellValue(values[i].toString());
            }
        }

        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        workbook.write(outputStream);
        workbook.close();

        MockMultipartFile file = new MockMultipartFile(
                "file",
                "compensation.xlsx",
                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
                outputStream.toByteArray()
        );

        CompensationAnalytics analytics = new CompensationAnalyticsService().analyze(file);

        assertThat(analytics.getRows()).hasSize(1);
        assertThat(analytics.getRows().get(0).getFixedAnnual()).isEqualTo(11_400_000);
        assertThat(analytics.getRows().get(0).getStiAmount()).isEqualTo(6_000_000);
        assertThat(analytics.getRows().get(0).getLtiAmount()).isEqualTo(5_500_000);
        assertThat(analytics.getPayMixGroups()).hasSize(2);
        assertThat(analytics.getPayMixGroups().get(0).getRows()).isNotEmpty();
        assertThat(analytics.getTotalIncomeAnalysis()).isNotNull();
        assertThat(analytics.getTotalIncomeAnalysis().getBars()).isNotEmpty();
        assertThat(analytics.getTotalIncomeAnalysis().getPoints()).isNotEmpty();
    }
}
