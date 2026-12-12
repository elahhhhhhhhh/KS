package ru.university.retail.service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.TreeSet;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import ru.university.retail.exception.InvalidFileException;
import ru.university.retail.model.SaleItem;
import ru.university.retail.repository.SaleItemRepository;

@Slf4j
@Service
@RequiredArgsConstructor
public class ReportService {
    private final SaleItemRepository saleItemRepository;

    @Transactional(readOnly = true)
    public byte[] exportRevenueXlsx() {
        log.info("Формирование Excel-отчета по выручке (тепловая карта по категориям и дням)");
        List<SaleItem> items = saleItemRepository.findAll();

        TreeSet<LocalDate> dates = new TreeSet<>();
        Map<String, Map<LocalDate, Long>> matrix = new TreeMap<>();
        long maxCell = 0;

        for (SaleItem item : items) {
            String category = item.getProduct().getCategory().getName();
            LocalDate date = item.getSale().getSoldAt().toLocalDate();
            long revenue = (long) item.getQuantity() * item.getPriceAtSaleTime();

            dates.add(date);
            long updated = matrix
                    .computeIfAbsent(category, k -> new TreeMap<>())
                    .merge(date, revenue, Long::sum);
            if (updated > maxCell) {
                maxCell = updated;
            }
        }

        try (Workbook workbook = new XSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Sheet sheet = workbook.createSheet("Выручка (тепловая карта)");

            CellStyle headerStyle = workbook.createCellStyle();
            Font headerFont = workbook.createFont();
            headerFont.setBold(true);
            headerStyle.setFont(headerFont);

            CellStyle lowStyle = createFillStyle(workbook, IndexedColors.LIGHT_YELLOW);
            CellStyle midStyle = createFillStyle(workbook, IndexedColors.LIGHT_ORANGE);
            CellStyle highStyle = createFillStyle(workbook, IndexedColors.LIGHT_GREEN);

            Row header = sheet.createRow(0);
            Cell catHeader = header.createCell(0);
            catHeader.setCellValue("Категория");
            catHeader.setCellStyle(headerStyle);

            int col = 1;
            for (LocalDate date : dates) {
                Cell cell = header.createCell(col++);
                cell.setCellValue(date.toString());
                cell.setCellStyle(headerStyle);
            }
            Cell totalHeader = header.createCell(col);
            totalHeader.setCellValue("Итого");
            totalHeader.setCellStyle(headerStyle);

            int rowIdx = 1;
            for (Map.Entry<String, Map<LocalDate, Long>> entry : matrix.entrySet()) {
                Row row = sheet.createRow(rowIdx++);
                row.createCell(0).setCellValue(entry.getKey());

                long rowSum = 0;
                int c = 1;
                for (LocalDate date : dates) {
                    long val = entry.getValue().getOrDefault(date, 0L);
                    rowSum += val;
                    Cell cell = row.createCell(c++);
                    cell.setCellValue(val);
                    if (val > 0 && maxCell > 0) {
                        double ratio = (double) val / maxCell;
                        cell.setCellStyle(ratio >= 0.7 ? highStyle : ratio >= 0.3 ? midStyle : lowStyle);
                    }
                }
                row.createCell(c).setCellValue(rowSum);
            }

            for (int i = 0; i <= dates.size() + 1; i++) {
                sheet.autoSizeColumn(i);
            }

            workbook.write(out);
            return out.toByteArray();
        } catch (IOException e) {
            throw new InvalidFileException("Не удалось сформировать Excel-отчет: " + e.getMessage());
        }
    }

    private CellStyle createFillStyle(Workbook workbook, IndexedColors color) {
        CellStyle style = workbook.createCellStyle();
        style.setFillForegroundColor(color.getIndex());
        style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        return style;
    }
}
