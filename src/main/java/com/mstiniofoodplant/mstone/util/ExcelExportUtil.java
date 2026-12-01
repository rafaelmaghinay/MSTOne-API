package com.mstiniofoodplant.mstone.util;

import org.apache.poi.ss.usermodel.BorderStyle;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.DataFormat;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.HorizontalAlignment;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.VerticalAlignment;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

/**
 * Reusable Apache POI Excel (.xlsx) export utility shared across ERP modules.
 */
public final class ExcelExportUtil {

    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static final DateTimeFormatter DATETIME_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("HH:mm");

    private ExcelExportUtil() {
    }

    public static class SheetDefinition {
        private final String sheetName;
        private final String title;
        private final Map<String, String> metadata;
        private final List<String> headers;
        private final List<List<Object>> rows;
        private final List<Object> totalRow;

        public SheetDefinition(
                String sheetName,
                String title,
                Map<String, String> metadata,
                List<String> headers,
                List<List<Object>> rows,
                List<Object> totalRow) {
            this.sheetName = sheetName;
            this.title = title;
            this.metadata = metadata;
            this.headers = headers;
            this.rows = rows;
            this.totalRow = totalRow;
        }

        public String getSheetName() {
            return sheetName;
        }

        public String getTitle() {
            return title;
        }

        public Map<String, String> getMetadata() {
            return metadata;
        }

        public List<String> getHeaders() {
            return headers;
        }

        public List<List<Object>> getRows() {
            return rows;
        }

        public List<Object> getTotalRow() {
            return totalRow;
        }
    }

    /**
     * Generates a styled .xlsx workbook in memory from one or more sheet definitions.
     */
    public static byte[] buildWorkbook(List<SheetDefinition> sheetDefinitions) {
        try (XSSFWorkbook workbook = new XSSFWorkbook();
             ByteArrayOutputStream out = new ByteArrayOutputStream()) {

            StylePalette styles = new StylePalette(workbook);

            for (SheetDefinition def : sheetDefinitions) {
                String safeName = sanitizeSheetName(def.getSheetName());
                Sheet sheet = workbook.createSheet(safeName);
                int rowIdx = 0;
                int colCount = Math.max(1, def.getHeaders() != null ? def.getHeaders().size() : 1);

                // Title row
                if (def.getTitle() != null && !def.getTitle().isEmpty()) {
                    Row titleRow = sheet.createRow(rowIdx++);
                    titleRow.setHeightInPoints(24f);
                    Cell titleCell = titleRow.createCell(0);
                    titleCell.setCellValue("MS Tinio Food Plant — " + def.getTitle());
                    titleCell.setCellStyle(styles.titleStyle);
                    if (colCount > 1) {
                        sheet.addMergedRegion(new CellRangeAddress(0, 0, 0, colCount - 1));
                    }
                }

                // Metadata rows (filters, generated timestamp, KPI summary)
                if (def.getMetadata() != null && !def.getMetadata().isEmpty()) {
                    for (Map.Entry<String, String> entry : def.getMetadata().entrySet()) {
                        Row metaRow = sheet.createRow(rowIdx++);
                        Cell keyCell = metaRow.createCell(0);
                        keyCell.setCellValue(entry.getKey());
                        keyCell.setCellStyle(styles.metaKeyStyle);

                        Cell valCell = metaRow.createCell(1);
                        valCell.setCellValue(entry.getValue() != null ? entry.getValue() : "");
                        valCell.setCellStyle(styles.metaValStyle);
                    }
                    rowIdx++; // Blank spacer row
                }

                // Table headers
                int headerRowIdx = rowIdx;
                if (def.getHeaders() != null && !def.getHeaders().isEmpty()) {
                    Row headerRow = sheet.createRow(rowIdx++);
                    headerRow.setHeightInPoints(22f);
                    for (int c = 0; c < def.getHeaders().size(); c++) {
                        Cell cell = headerRow.createCell(c);
                        cell.setCellValue(def.getHeaders().get(c));
                        cell.setCellStyle(styles.headerStyle);
                    }
                    sheet.createFreezePane(0, headerRowIdx + 1);
                }

                // Data rows
                if (def.getRows() != null) {
                    for (List<Object> rowValues : def.getRows()) {
                        Row dataRow = sheet.createRow(rowIdx++);
                        for (int c = 0; c < rowValues.size(); c++) {
                            Cell cell = dataRow.createCell(c);
                            writeTypedValue(cell, rowValues.get(c), styles, false);
                        }
                    }
                }

                // Total / summary row
                if (def.getTotalRow() != null && !def.getTotalRow().isEmpty()) {
                    Row totalRow = sheet.createRow(rowIdx++);
                    totalRow.setHeightInPoints(20f);
                    for (int c = 0; c < def.getTotalRow().size(); c++) {
                        Cell cell = totalRow.createCell(c);
                        writeTypedValue(cell, def.getTotalRow().get(c), styles, true);
                    }
                }

                // Auto-filter on header row
                if (def.getHeaders() != null && !def.getHeaders().isEmpty() && rowIdx > headerRowIdx + 1) {
                    sheet.setAutoFilter(new CellRangeAddress(headerRowIdx, headerRowIdx, 0, colCount - 1));
                }

                // Auto-size columns safely with bounds
                for (int c = 0; c < colCount; c++) {
                    sheet.autoSizeColumn(c);
                    int currentWidth = sheet.getColumnWidth(c);
                    int bounded = Math.max(3200, Math.min(currentWidth + 600, 14000));
                    sheet.setColumnWidth(c, bounded);
                }
            }

            workbook.write(out);
            return out.toByteArray();
        } catch (IOException e) {
            throw new IllegalStateException("Failed to generate Excel workbook: " + e.getMessage(), e);
        }
    }

    private static void writeTypedValue(Cell cell, Object value, StylePalette styles, boolean isTotalRow) {
        if (value == null) {
            cell.setCellValue("");
            cell.setCellStyle(isTotalRow ? styles.totalTextStyle : styles.textStyle);
            return;
        }
        if (value instanceof Integer || value instanceof Long) {
            cell.setCellValue(((Number) value).longValue());
            cell.setCellStyle(isTotalRow ? styles.totalIntStyle : styles.intStyle);
        } else if (value instanceof BigDecimal) {
            BigDecimal bd = (BigDecimal) value;
            cell.setCellValue(bd.doubleValue());
            cell.setCellStyle(isTotalRow ? styles.totalDecimalStyle : styles.decimalStyle);
        } else if (value instanceof Double || value instanceof Float) {
            cell.setCellValue(((Number) value).doubleValue());
            cell.setCellStyle(isTotalRow ? styles.totalDecimalStyle : styles.decimalStyle);
        } else if (value instanceof Boolean) {
            cell.setCellValue(((Boolean) value) ? "Yes" : "No");
            cell.setCellStyle(isTotalRow ? styles.totalTextStyle : styles.textStyle);
        } else if (value instanceof LocalDate) {
            cell.setCellValue(((LocalDate) value).format(DATE_FMT));
            cell.setCellStyle(isTotalRow ? styles.totalTextStyle : styles.textStyle);
        } else if (value instanceof LocalDateTime) {
            cell.setCellValue(((LocalDateTime) value).format(DATETIME_FMT));
            cell.setCellStyle(isTotalRow ? styles.totalTextStyle : styles.textStyle);
        } else if (value instanceof LocalTime) {
            cell.setCellValue(((LocalTime) value).format(TIME_FMT));
            cell.setCellStyle(isTotalRow ? styles.totalTextStyle : styles.textStyle);
        } else {
            cell.setCellValue(value.toString());
            cell.setCellStyle(isTotalRow ? styles.totalTextStyle : styles.textStyle);
        }
    }

    private static String sanitizeSheetName(String raw) {
        if (raw == null || raw.trim().isEmpty()) {
            return "Report";
        }
        String cleaned = raw.replaceAll("[\\\\/?*\\[\\]:]", " ").trim();
        return cleaned.length() > 31 ? cleaned.substring(0, 31) : cleaned;
    }

    private static class StylePalette {
        final CellStyle titleStyle;
        final CellStyle metaKeyStyle;
        final CellStyle metaValStyle;
        final CellStyle headerStyle;
        final CellStyle textStyle;
        final CellStyle intStyle;
        final CellStyle decimalStyle;
        final CellStyle totalTextStyle;
        final CellStyle totalIntStyle;
        final CellStyle totalDecimalStyle;

        StylePalette(XSSFWorkbook wb) {
            DataFormat fmt = wb.createDataFormat();

            Font titleFont = wb.createFont();
            titleFont.setBold(true);
            titleFont.setFontHeightInPoints((short) 13);
            titleFont.setColor(IndexedColors.DARK_BLUE.getIndex());

            titleStyle = wb.createCellStyle();
            titleStyle.setFont(titleFont);
            titleStyle.setVerticalAlignment(VerticalAlignment.CENTER);

            Font boldFont = wb.createFont();
            boldFont.setBold(true);

            metaKeyStyle = wb.createCellStyle();
            metaKeyStyle.setFont(boldFont);

            metaValStyle = wb.createCellStyle();

            Font headerFont = wb.createFont();
            headerFont.setBold(true);
            headerFont.setColor(IndexedColors.WHITE.getIndex());

            headerStyle = wb.createCellStyle();
            headerStyle.setFont(headerFont);
            headerStyle.setFillForegroundColor(IndexedColors.DARK_BLUE.getIndex());
            headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            headerStyle.setAlignment(HorizontalAlignment.CENTER);
            headerStyle.setVerticalAlignment(VerticalAlignment.CENTER);
            applyThinBorders(headerStyle);

            textStyle = wb.createCellStyle();
            applyThinBorders(textStyle);

            intStyle = wb.createCellStyle();
            intStyle.setDataFormat(fmt.getFormat("#,##0"));
            intStyle.setAlignment(HorizontalAlignment.RIGHT);
            applyThinBorders(intStyle);

            decimalStyle = wb.createCellStyle();
            decimalStyle.setDataFormat(fmt.getFormat("#,##0.00"));
            decimalStyle.setAlignment(HorizontalAlignment.RIGHT);
            applyThinBorders(decimalStyle);

            totalTextStyle = wb.createCellStyle();
            totalTextStyle.setFont(boldFont);
            totalTextStyle.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
            totalTextStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            applyThinBorders(totalTextStyle);

            totalIntStyle = wb.createCellStyle();
            totalIntStyle.setFont(boldFont);
            totalIntStyle.setDataFormat(fmt.getFormat("#,##0"));
            totalIntStyle.setAlignment(HorizontalAlignment.RIGHT);
            totalIntStyle.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
            totalIntStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            applyThinBorders(totalIntStyle);

            totalDecimalStyle = wb.createCellStyle();
            totalDecimalStyle.setFont(boldFont);
            totalDecimalStyle.setDataFormat(fmt.getFormat("#,##0.00"));
            totalDecimalStyle.setAlignment(HorizontalAlignment.RIGHT);
            totalDecimalStyle.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
            totalDecimalStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            applyThinBorders(totalDecimalStyle);
        }

        private void applyThinBorders(CellStyle style) {
            style.setBorderTop(BorderStyle.THIN);
            style.setBorderBottom(BorderStyle.THIN);
            style.setBorderLeft(BorderStyle.THIN);
            style.setBorderRight(BorderStyle.THIN);
        }
    }
}
