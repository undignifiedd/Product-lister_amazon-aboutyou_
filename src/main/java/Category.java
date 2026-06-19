import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.xssf.usermodel.XSSFCell;
import org.apache.poi.xssf.usermodel.XSSFRow;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;

public class Category {
    private String gender;
    private String platform;
    static int count = 0;
    private String name;
    private String template;
    private int[] weights;
    private HashMap<String, String> categoryInfo;
    private HashMap<String, Integer> columnMap;
    private HashMap<String, HashMap<String, String>> valueMapHashmap;

    public Category(String name) {
        this.name = name;
        valueMapHashmap = new HashMap<>();
        categoryInfo = new HashMap<>();
        columnMap = new HashMap<>();
        count++;
    }

    public void setGender(String gender) {
        this.gender = gender;
    }

    public String getGender() {
        return gender;
    }

    public void buildValueMapAmazon() throws IOException {
        XSSFSheet valuesSheet = new XSSFWorkbook(template).getSheet("Valid Values");
        if (valuesSheet == null) return;
        int numRows = valuesSheet.getLastRowNum();

        for (int row = 0; row <= numRows; row++) {
            XSSFRow currentRow = valuesSheet.getRow(row);
            if (currentRow == null) continue;

            XSSFCell headerCell = currentRow.getCell(1);
            if (headerCell == null || headerCell.toString().trim().isEmpty()) continue;

            String rawHeader = headerCell.toString().trim();
            String columnName = rawHeader.contains(" - [")
                    ? rawHeader.substring(0, rawHeader.indexOf(" - [")).trim()
                    : rawHeader;

            HashMap<String, String> currentHashMap = new HashMap<>();
            for (int col = 2; col < currentRow.getLastCellNum(); col++) {
                XSSFCell cell = currentRow.getCell(col);
                if (cell == null) continue;
                String value = cell.toString().trim();
                if (!value.isEmpty()) {
                    String key = value.contains("(")
                            ? value.substring(0, value.indexOf("(")).trim().toLowerCase()
                            : value.toLowerCase();
                    currentHashMap.put(key, value);
                }
            }
            valueMapHashmap.put(columnName, currentHashMap);
        }

    }

    public void buildValueMapAboutYou() throws IOException {
        XSSFSheet valuesSheet = new XSSFWorkbook(template).getSheet("Product Feature Information");
        ArrayList<String> headers = new ArrayList<>();
        XSSFRow topRow = valuesSheet.getRow(0);
        for (Cell cell : topRow) {
            headers.add(cell.getStringCellValue());
        }
        int numCols = topRow.getLastCellNum();
        int numRows = valuesSheet.getLastRowNum();

        for (int col = 0; col < numCols; col++) {
            HashMap<String, String> currentHashMap = new HashMap<>();
            for (int row = 1; row <= numRows; row++) {

                XSSFRow currentRow = valuesSheet.getRow(row);
                if (currentRow == null) continue;

                XSSFCell cell = currentRow.getCell(col);
                if (cell == null) {
                    continue;
                }
                String line = cell.toString();
                String[] parts = line.split("\\(");
                String key = parts[0].trim().toLowerCase();
                String value = line.trim();
                currentHashMap.put(key, value);
            }
            valueMapHashmap.put(headers.get(col), currentHashMap);
        }
    }

    public void setWeights(int[] weights) {
        this.weights = weights;
    }

    public int[] getWeights() {
        int[] returning = new int[weights.length];
        for (int i = 0; i < returning.length; i++) {
            returning[i] = weights[i];
        }
        return returning;
    }

    public HashMap<String, Integer> buildColumnMap() throws IOException {


        XSSFWorkbook workbook = new XSSFWorkbook(template);
        XSSFSheet sheet;
        if (platform.equalsIgnoreCase("aboutyou")) {
            sheet = workbook.getSheet("List Your Products Here");
            buildValueMapAboutYou();
        } else {
            sheet = workbook.getSheet("Template");
            buildValueMapAmazon();
        }
        HashMap<String, Integer> columnMap = new HashMap<>();
        int correctRowIndex;

        if (platform.equalsIgnoreCase("aboutyou")) {
            correctRowIndex = 1;
        } else {
            correctRowIndex = 3;
        }
        XSSFRow headerRow = sheet.getRow(correctRowIndex);
        for (int i = 0; i < headerRow.getLastCellNum(); i++) {
            XSSFCell cell = headerRow.getCell(i);
            if (cell != null) {
                String header = cell.getStringCellValue();
                if (!columnMap.containsKey(header)) {
                    columnMap.put(cell.getStringCellValue(), i);
                }
            }
        }
        return columnMap;
    }


    public void setName(String name) {
        this.name = name;
    }

    public void setTemplate(String template) {
        this.template = template;
    }

    public String getAnimalTextileComposition() {
        return "No";
    }

    public String getName() {
        return name;
    }

    public String toString() {
        return name;
    }

    public HashMap<String, HashMap<String, String>> getCompleteHashMap() {
        return valueMapHashmap;
    }

    public void setCategoryInfo(String key, String value) {
        categoryInfo.put(key, value);
    }

    public String getInfo(String key) {
        return categoryInfo.get(key);
    }

    public String getTemplate() {
        return template;
    }

    public String getPlatform() {
        return platform;
    }

    public void setPlatform(String platform) {
        this.platform = platform;
    }
}