package api.utils;

import api.exceptions.TestDataException;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.WorkbookFactory;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class ExcelUtility {

    private ExcelUtility() {
    }

    public static List<Map<String, String>> readSheetFromClasspath(String resourcePath,
                                                                   String sheetName) {
        try (InputStream inputStream = Thread.currentThread()
                .getContextClassLoader()
                .getResourceAsStream(resourcePath)) {

            if (inputStream == null) {
                throw new TestDataException("Excel file not found: " + resourcePath);
            }

            try (var workbook = WorkbookFactory.create(inputStream)) {
                var sheet = workbook.getSheet(sheetName);

                if (sheet == null) {
                    throw new TestDataException(
                            "Excel sheet not found. file=" + resourcePath + ", sheet=" + sheetName
                    );
                }

                DataFormatter formatter = new DataFormatter();
                Row headerRow = sheet.getRow(0);

                if (headerRow == null) {
                    throw new TestDataException("Excel sheet has no header row: " + sheetName);
                }

                List<String> headers = new ArrayList<>();

                for (int cellIndex = 0; cellIndex < headerRow.getLastCellNum(); cellIndex++) {
                    headers.add(formatter.formatCellValue(headerRow.getCell(cellIndex)).trim());
                }

                List<Map<String, String>> rows = new ArrayList<>();

                for (int rowIndex = 1; rowIndex <= sheet.getLastRowNum(); rowIndex++) {
                    Row row = sheet.getRow(rowIndex);

                    if (row == null) {
                        continue;
                    }

                    Map<String, String> rowData = new LinkedHashMap<>();

                    for (int cellIndex = 0; cellIndex < headers.size(); cellIndex++) {
                        rowData.put(
                                headers.get(cellIndex),
                                formatter.formatCellValue(row.getCell(cellIndex)).trim()
                        );
                    }

                    rows.add(rowData);
                }

                return rows;
            }

        } catch (Exception exception) {
            if (exception instanceof TestDataException) {
                throw (TestDataException) exception;
            }

            throw new TestDataException(
                    "Failed to read Excel file: " + resourcePath,
                    exception
            );
        }
    }
}