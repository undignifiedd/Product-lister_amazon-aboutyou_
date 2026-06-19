import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.xssf.usermodel.XSSFCell;
import org.apache.poi.xssf.usermodel.XSSFRow;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.apache.poi.xssf.usermodel.XSSFSheet;

import java.lang.reflect.Modifier;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.*;
import java.io.*;

public class Main {
    public static Scanner input = new Scanner(System.in);
    static ArrayList<Category> categories = new ArrayList<>();

    public static void main(String[] args) throws IOException {
        File jsonFile = new File("categories.json");

        Gson gson = new GsonBuilder().excludeFieldsWithModifiers(Modifier.STATIC).create();

        if (jsonFile.exists()) {
            BufferedReader reader = new BufferedReader(new FileReader("categories.json"));
            Category[] arr = gson.fromJson(reader, Category[].class);
            if (arr != null) {
                for (Category c : arr) {
                    c.setName(c.getName().trim());
                    categories.add(c);
                }
            }
        }


        Category targetCategory;
        System.out.println("AVAILABLE CATEGORIES:");
        for (int i = 0; i < categories.size(); i++) {
            System.out.println(categories.get(i).getName());
        }

        boolean isNew = false;
        while (true) {
            System.out.println("Enter category name: (platform + category)");
            String name = input.nextLine();
            Category result = getTargetCategory(name.toLowerCase().trim());

            if (result == null) {
                System.out.println("Please Enter Valid Category");
                continue;
            }

            targetCategory = result;
            if (name.contains("new")) {
                isNew = true;
            }
            break;
        }
        System.out.println("Enter Information path: ");
        String path = input.nextLine().replace("\"", "");
        HashMap<String, Integer> columnMap = targetCategory.buildColumnMap();
        ArrayList<Product> products = parseInfo(path.trim(), targetCategory, columnMap);


        if (targetCategory.getPlatform() == null || targetCategory.getPlatform().equalsIgnoreCase("aboutyou")) {
            writeToExcelAboutYou(products, targetCategory, columnMap);
        } else {
            writeToExcelAmazon(products, targetCategory, columnMap);
        }

        if (isNew) {

            try {
                FileWriter writer = new FileWriter(jsonFile);
                writer.write(gson.toJson(categories));
                writer.close();
            } catch (IOException e) {
                System.out.println("Tehee :3");
            }
        }
    }

    public static Category getTargetCategory(String name) throws IOException {

        String[] parts = name.split("\\s+");
        Category targetCategory;
        if (name.contains("new")) {
            String categoryName = "";
            for (int i = 0; i < parts.length; i++) {
                categoryName += parts[i] + " ";
            }
            categoryName = categoryName.replace(parts[0], "");
            if (checkForNew(parts)) {
                categories.add(new Category(categoryName));
                if (categoryName.contains("aboutyou")) {
                    categories.getLast().setPlatform("aboutyou");
                } else {
                    categories.getLast().setPlatform("amazon");
                }
                takeNewInfo(categories.getLast());
                input.nextLine();
                targetCategory = categories.getLast();
                return targetCategory;
            } else {
                System.out.println("New category already exists");
            }
        } else {
            targetCategory = findTargetCategory(name);
            if (targetCategory == null) {
                System.out.println("Target category does not exist");
            } else {
                return targetCategory;
            }
        }
        return null;
    }

    public static boolean checkForNew(String[] parts) {
        if (parts[0].equalsIgnoreCase("new")) {
            for (int i = 0; i < categories.size(); i++) {
                if (categories.get(i).getName().equalsIgnoreCase(parts[1])) {
                    System.out.println("New category is already present");
                    return false;
                }
            }
            return true;
        }
        return false;
    }

    public static void takeNewInfo(Category category) throws IOException {

        System.out.println("Enter template path: ");
        String templatePath = input.nextLine().replace("\"", "");
        category.setTemplate(templatePath);

        if (category.getPlatform().equalsIgnoreCase("amazon")) {
            XSSFWorkbook workbook = new XSSFWorkbook(templatePath);
            XSSFSheet sheet = workbook.getSheet("Template");
            XSSFRow headers = sheet.getRow(3);
            System.out.println("ENTER RELEVANT INFORMATION (PRESS 0 TO REWIND)");
            for (int i = 0; i < headers.getLastCellNum(); i++) {
                Cell cell = headers.getCell(i);
                System.out.println(cell.getStringCellValue() + ":");
                String value = input.nextLine();
                if (value.equals("0")) {
                    i -= 2;
                } else {
                    category.setCategoryInfo(cell.getStringCellValue(), value);
                }
            }
        } else if (category.getPlatform().equalsIgnoreCase("aboutyou")) {

            XSSFWorkbook workbook = new XSSFWorkbook(templatePath);
            XSSFSheet sheet = workbook.getSheet("List Your Products Here");
            XSSFRow headers = sheet.getRow(1);
            System.out.println("ENTER RELEVANT INFORMATION: ");
            for (Cell cell : headers) {
                System.out.println(cell.getStringCellValue() + ":");
                category.setCategoryInfo(cell.getStringCellValue(), input.nextLine());
            }
        }
        System.out.println("How many weight variants are there: ");
        int[] weights = new int[input.nextInt()];
        System.out.println("Enter weights in grams in order: ");
        for (int i = 0; i < weights.length; i++) {
            weights[i] = input.nextInt();
        }
        category.setWeights(weights);
        input.nextLine();

    }

    public static Category findTargetCategory(String name) {
        for (int i = 0; i < categories.size(); i++) {
            if (categories.get(i) == null) {
                break;
            }
            if (categories.get(i).getName().equalsIgnoreCase(name)) {
                return categories.get(i);
            }
        }
        return null;
    }


    public static ArrayList<Product> parseInfo(String info, Category
            targetCategory, HashMap<String, Integer> columnMap) {
        ArrayList<String> defaultSizes = new ArrayList<>();
        String[] defaultPrices = new String[2];
        ArrayList<Product> products = new ArrayList<>();
        ArrayList<String> currentColors = new ArrayList<>();
        ArrayList<String> currentSKUs = new ArrayList<>();
        ArrayList<String> currentSizes = new ArrayList<>();
        ArrayList<Long> currentEANs = new ArrayList<>();
        HashMap<String, String> batchInfo = new HashMap<>();
        Product currentProduct = null;
        boolean pricesAreBatch = false;
        boolean sizesAreBatch = false;
        String state = "Batch";
        int productCount = 0;
        try {
            File file = new File(info);
            BufferedReader br = new BufferedReader(new FileReader(file));
            String line;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (line.matches("^\\d+\\.$")) continue; // skip "1.", "2.", "3." lines
                if (line.isEmpty())
                    continue;
                if (state.equals("Batch")) {
                    if (line.toLowerCase().startsWith("batch")) {
                        continue;
                    }
                    if (line.startsWith("Item No:")) {
                        state = "Products";
                    } else if (line.toLowerCase().startsWith("size")) {
                        sizesAreBatch = true;
                        // expand sizes into defaultSizes
                        if (line.contains("XS-6XL")) {
                            defaultSizes.addAll(Arrays.asList("XS", "S", "M", "L", "XL", "XXL", "3XL", "4XL", "5XL", "6XL"));
                        } else if (line.contains("XS-3XL")) {
                            defaultSizes.addAll(Arrays.asList("XS", "S", "M", "L", "XL", "XXL", "3XL"));
                        }
                        continue;
                    } else if (line.toLowerCase().startsWith("price")) {
                        pricesAreBatch = true;
                        defaultPrices = line.split(":")[1].trim().split(",");
                        continue;
                    } else {
                        String[] parts = line.split(":");
                        batchInfo.put(parts[0].trim(), parts[1].trim());
                        continue;
                    }
                }
                if (line.startsWith("Item No:")) {
                    productCount++;
                    if (currentProduct != null) {
                        // save previous product data before starting new one
                        currentProduct.setColors(new ArrayList<>(currentColors));
                        currentProduct.setSKUPatterns(new ArrayList<>(currentSKUs));
                        currentProduct.setSizes(new ArrayList<>(currentSizes));
                        currentProduct.setEan(new ArrayList<>(currentEANs));
                        // reset lists
                        currentColors.clear();
                        currentSKUs.clear();
                        currentSizes.clear();
                        currentEANs.clear();
                    }
                    currentProduct = new Product(line.replace("Item No:", "").trim(), targetCategory);
                    if (pricesAreBatch) currentProduct.setPrices(defaultPrices);
                    if (sizesAreBatch) currentProduct.setSizes(new ArrayList<>(defaultSizes));
                    products.add(currentProduct);
                    state = "Products";
                    continue;

                } else if (line.startsWith("Name")) {
                    currentProduct.setName(line.replace("Name:", "").trim());
                    continue;
                } else if (line.startsWith("Color")) {
                    state = "Colors";
                    continue;
                } else if (line.startsWith("Size")) {
                    state = "Sizes";
                    continue;
                } else if (line.contains("SKU")) {
                    state = "SKUS";
                    continue;
                } else if (line.startsWith("EAN")) {
                    state = "EAN";
                    continue;
                } else if (line.startsWith("Sleeve")) {
                    state = "Sleeve length";
                    continue;
                } else if (line.startsWith("Neckline")) {
                    state = "Neckline";
                    continue;
                } else if (line.startsWith("Price")) {
                    state = "Price";
                    continue;
                } else if (line.startsWith("Pattern")) {
                    state = "Pattern";
                    continue;
                }
                if (state.equalsIgnoreCase("Colors")) {
                    currentColors.add(line);
                } else if (state.equalsIgnoreCase("Sizes")) {
                    if (line.contains("XS-6XL")) {
                        currentSizes.add("XS");
                        currentSizes.add("S");
                        currentSizes.add("M");
                        currentSizes.add("L");
                        currentSizes.add("XL");
                        currentSizes.add("XXL");
                        currentSizes.add("3XL");
                        currentSizes.add("4XL");
                        currentSizes.add("5XL");
                        currentSizes.add("6XL");
                    } else if (line.contains("XS-3XL")) {
                        currentSizes.add("XS");
                        currentSizes.add("S");
                        currentSizes.add("M");
                        currentSizes.add("L");
                        currentSizes.add("XL");
                        currentSizes.add("XXL");
                        currentSizes.add("3XL");
                    } else {
                        currentSizes.add(line);
                    }
                } else if (state.equalsIgnoreCase("SKUS")) {
                    currentSKUs.add(line);
                } else if (state.equalsIgnoreCase("EAN")) {
                    currentEANs.add(Long.parseLong(line));
                } else if (state.equalsIgnoreCase("Price")) {
                    String[] stringPrice = line.split(",");
                    currentProduct.setPrices(stringPrice);
                } else if (state.equalsIgnoreCase("Sleeve length")) {
                    currentProduct.setProductInfo("Sleeve length (1432)", line);
                } else if (state.equalsIgnoreCase("Neckline")) {
                    currentProduct.setProductInfo("Neckline (1435)", line);
                } else if (state.equalsIgnoreCase("Pattern")) {
                    currentProduct.setProductInfo("Pattern (1429)", line);
                }
            }

            //set for final product :333
            if (sizesAreBatch) {
                for (Product product : products) {
                    product.setSizes(new ArrayList<>(defaultSizes));
                }
            }
            currentProduct.setColors(currentColors);
            currentProduct.setEan(currentEANs);
            currentProduct.setSKUPatterns(currentSKUs);
            if (!sizesAreBatch) currentProduct.setSizes(currentSizes);
            for (Product product : products) {
                for (Map.Entry<String, String> entry : batchInfo.entrySet()) {
                    String realKey = entry.getKey();
                    for (String fullName : columnMap.keySet()) {
                        if (fullName.toLowerCase().contains(entry.getKey().toLowerCase())) {
                            realKey = fullName;
                            break;
                        }
                    }
                    if (product.getInfo(realKey) == null) {
                        product.setProductInfo(realKey, entry.getValue());
                    }
                }
            }
        } catch (
                IOException e) {
            System.out.println("Error :3");
        }
        return products;
    }

    public static void writeToExcelAboutYou(ArrayList<Product> products, Category
            category, HashMap<String, Integer> columnMap) throws IOException {
        File templateFile = new File(category.getTemplate());
        File outputFile = new File("output.xlsx");
        Files.copy(templateFile.toPath(), outputFile.toPath(), StandardCopyOption.REPLACE_EXISTING);
        XSSFWorkbook workbook = new XSSFWorkbook(new FileInputStream(outputFile));
        XSSFSheet sheet = workbook.getSheet("List Your Products Here");
        HashMap<String, HashMap<String, String>> valueMap = category.getCompleteHashMap();
        int rowIndex = 2;
        System.out.println("Products count: " + products.size());
        for (Product product : products) {
            String[] colors = product.getColors();
            String[] skuPatterns = product.getSKUPatterns();
            String[] sizes = product.getSizes();
            long[] ean = product.getEan();
            int[] weights = category.getWeights();

            int eanIndex = 0;

            for (int c = 0; c < colors.length; c++) {
                String color = colors[c];
                for (int s = 0; s < sizes.length; s++) {

                    String size = sizes[s];
                    XSSFRow row = sheet.createRow(rowIndex++);
                    for (String colName : columnMap.keySet()) {
                        String value = "";
                        if (product.getInfo(colName) != null) {
                            value = product.getInfo(colName);
                        } else if (category.getInfo(colName) != null) {
                            value = category.getInfo(colName);
                        }
                        writeCell(row, columnMap, colName, resolveValue(valueMap, colName, value));
                    }
                    writeCell(row, columnMap, "Style Key", product.getStyleKey());
                    writeCell(row, columnMap, "Product Name", product.getName());
                    writeCell(row, columnMap, "Brand", "RMK");
                    writeCell(row, columnMap, "Color", resolveValue(valueMap, "Color", color));
                    writeCell(row, columnMap, "Size", resolveValue(valueMap, "Size", size));
                    writeCell(row, columnMap, "SKU", skuPatterns[c].replace("Size", size)); // adjust format as needed
                    writeCell(row, columnMap, "EAN", String.valueOf(ean[eanIndex++]));
                    writeCell(row, columnMap, "Weight (in grams)", String.valueOf(weights[s]));
                    writeCell(row, columnMap, "Country Of Origin", "Pakistan (PK)");
                    writeCell(row, columnMap, "Contains non-textile parts of animal origin (1469)", resolveValue(valueMap, "Contains non-textile parts of animal origin (1469)", category.getAnimalTextileComposition()));
                    writeCell(row, columnMap, "Stock", "1110");
                    writeCell(row, columnMap, "Image 1", product.getImageLink());
                    writeCell(row, columnMap, "Country", "DE (EUR)");
                    writeCell(row, columnMap, "Sale Price (Including VAT)", product.getPrices()[0]);
                    writeCell(row, columnMap, "Retail Price (Including VAT)", product.getPrices()[1]);
                }
            }
        }
        FileOutputStream out = new FileOutputStream("output.xlsx");
        workbook.write(out);
        out.close();
        workbook.close();
    }

    public static void writeToExcelAmazon(ArrayList<Product> products, Category
            category, HashMap<String, Integer> columnMap) throws IOException {
        String bullet1 = "Package includes: 1 x T-shirt";
        String bullet2 = "100% semi-combed cotton";
        String bullet3 = "Fine round neckline, jersey collar, neck tape";
        String bullet4 = "The cut is tighter at the chest, looser around the bottom / Comfortable fit";
        String bullet5 = "30 degree machine wash";

        File templateFile = new File(category.getTemplate());
        XSSFWorkbook workbook = new XSSFWorkbook(new FileInputStream(templateFile));
        XSSFSheet sheet = workbook.getSheet("Template");
        int rowIndex = 5;
        System.out.println("Products Count: " + products.size());
        for (Product product : products) {
            String[] colors = product.getColors();
            String[] skuPatterns = product.getSKUPatterns();
            String[] sizes = product.getSizes();
            long[] ean = product.getEan();
            int[] weights = category.getWeights();

            int eanIndex = 0;

            XSSFRow parentRow = sheet.createRow(rowIndex++);
            // Bullet Points
            parentRow.createCell(40).setCellValue(bullet1);
            parentRow.createCell(41).setCellValue(bullet2);
            parentRow.createCell(42).setCellValue(bullet3);
            parentRow.createCell(43).setCellValue(bullet4);
            parentRow.createCell(44).setCellValue(bullet5);

// Special Features
            parentRow.createCell(46).setCellValue("light");
            parentRow.createCell(47).setCellValue("breathable");
            parentRow.createCell(48).setCellValue("100 % Cotton");

            writeCell(parentRow, columnMap, "Fabric Type", category.getInfo("Fabric Type"));
            writeCell(parentRow, columnMap, "SKU", product.getStyleKey());
            writeCell(parentRow, columnMap, "Product Type", category.getInfo("Product Type"));
            writeCell(parentRow, columnMap, "Parentage Level", "Parent");
            writeCell(parentRow, columnMap, "Variation Theme Name", category.getInfo("Variation Theme Name"));
            writeCell(parentRow, columnMap, "Item Name", product.getName());
            writeCell(parentRow, columnMap, "Brand Name", category.getInfo("Brand Name"));

            for (int c = 0; c < colors.length; c++) {
                String color = colors[c];
                for (int s = 0; s < sizes.length; s++) {
                    String size = sizes[s];
                    XSSFRow childRow = sheet.createRow(rowIndex++);


                    childRow.createCell(40).setCellValue(bullet1);
                    childRow.createCell(41).setCellValue(bullet2);
                    childRow.createCell(42).setCellValue(bullet3);
                    childRow.createCell(43).setCellValue(bullet4);
                    childRow.createCell(44).setCellValue(bullet5);

                    for (String colName : columnMap.keySet()) {
                        String value;
                        if (product.getInfo(colName) != null) {
                            value = product.getInfo(colName);
                        } else {
                            value = category.getInfo(colName);
                        }
                        writeCell(childRow, columnMap, colName, resolveValue(category.getCompleteHashMap(), colName, value != null ? value : ""));

                    }
                    writeCell(childRow, columnMap, "SKU", skuPatterns[c].replace("Size", size));
                    writeCell(childRow, columnMap, "Product Type", category.getInfo("Product Type"));
                    writeCell(childRow, columnMap, "Parentage Level", "Child");
                    writeCell(childRow, columnMap, "Parent SKU", product.getStyleKey());
                    writeCell(childRow, columnMap, "Item Name", product.getName());
                    writeCell(childRow, columnMap, "Product Id", String.valueOf(ean[eanIndex++]));
                    writeCell(childRow, columnMap, "Colour", color);
                    writeCell(childRow, columnMap, "Apparel Size Value", resolveValue(category.getCompleteHashMap(), "Apparel Size Value", size));
                    writeCell(childRow, columnMap, "Your Price EUR (Sell on Amazon, DE)", product.getPrices()[0]);
                    writeCell(childRow, columnMap, "List Price with Tax", product.getPrices()[1]);
                    writeCell(childRow, columnMap, "Item Condition", "New");
                    writeCell(childRow, columnMap, "Model Name", product.getName());
                    writeCell(childRow, columnMap, "Item Weight", Integer.toString(weights[s]));
                }
            }
        }
        FileOutputStream out = new FileOutputStream("output.xlsm");
        workbook.write(out);
        out.close();
        workbook.close();

    }

    private static void writeCell(XSSFRow row, HashMap<String, Integer> columnMap, String colName, String
            value) {
        Integer colIndex = columnMap.get(colName);
        if (colIndex == null) {
            System.out.println("MISSING IN COLUMNMAP: " + colName);
            return;
        }
        XSSFCell cell = row.createCell(colIndex);
        cell.setCellValue(value != null ? value : "");
    }

    private static String resolveValue(HashMap<String, HashMap<String, String>> valueMap, String
            column, String key) {
        HashMap<String, String> colMap = valueMap.get(column);
        if (colMap == null) return key; // no mapping found, use raw value
        String resolved = colMap.get((key).toLowerCase());
        return resolved != null ? resolved : key; // fallback to raw if key missing
    }
}

