
package excel;

import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

/**
 * Excel reader for stations.
 * File: src/test/resources/testdata/read.xlsx
 * Sheet: stations
 * Columns (row 0 headers):
 *   FromQuery | FromOption | ToQuery | ToOption
 * Data row at index 1.
 */
public class Excelvals {

    private static final String RESOURCE_PATH = "testdata/read.xlsx";
    private static final String SHEET = "stations";

    public static Map<String, String> getStations() throws IOException {
        try (InputStream is = Excelvals.class.getClassLoader().getResourceAsStream(RESOURCE_PATH)) {
            if (is == null) {
                throw new IllegalStateException("Excel resource not found on classpath: " + RESOURCE_PATH);
            }
            try (Workbook wb = new XSSFWorkbook(is)) {
                Sheet sh = wb.getSheet(SHEET);
                if (sh == null) {
                    throw new IllegalArgumentException("Sheet '" + SHEET + "' not found in " + RESOURCE_PATH);
                }
                Row row = sh.getRow(1); // row 0 is header
                if (row == null) {
                    throw new IllegalArgumentException("Row 1 is empty in sheet '" + SHEET + "'");
                }
                Map<String, String> m = new HashMap<>();
                m.put("fromQuery",  cellString(row.getCell(0)));
                m.put("fromOption", cellString(row.getCell(1)));
                m.put("toQuery",    cellString(row.getCell(2)));
                m.put("toOption",   cellString(row.getCell(3)));
                return m;
            }
        }
    }

    private static String cellString(Cell c) {
        if (c == null) return "";
        switch (c.getCellType()) {
            case STRING:  return c.getStringCellValue().trim();
            case NUMERIC: return String.valueOf(c.getNumericCellValue());
            case BOOLEAN: return String.valueOf(c.getBooleanCellValue());
            case FORMULA: return c.getRichStringCellValue().getString().trim();
            default:      return "";
        }
    }
}
