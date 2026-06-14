package com.xeno.crm.config;

import com.xeno.crm.model.Product;
import com.xeno.crm.repository.ProductRepository;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.io.File;
import java.io.FileInputStream;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * Loads the product dataset (styles.xlsx) into PostgreSQL on application startup.
 * Only loads if the products table is empty.
 */
@Component
public class DataLoader implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataLoader.class);

    @Autowired
    private ProductRepository productRepository;

    @Override
    public void run(String... args) throws Exception {
        if (productRepository.count() > 0) {
            log.info("Products already loaded ({} records). Skipping.", productRepository.count());
            return;
        }

        // Try to find styles.xlsx relative to working directory
        File file = new File("styles.xlsx");
        if (!file.exists()) {
            // Try parent directory
            file = new File("../styles.xlsx");
        }
        if (!file.exists()) {
            log.warn("styles.xlsx not found. Product dataset not loaded.");
            return;
        }

        log.info("Loading product dataset from {}...", file.getAbsolutePath());
        List<Product> products = new ArrayList<>();

        try (FileInputStream fis = new FileInputStream(file);
             Workbook workbook = new XSSFWorkbook(fis)) {

            Sheet sheet = workbook.getSheetAt(0);
            Iterator<Row> rows = sheet.iterator();

            // Skip header
            if (rows.hasNext()) rows.next();

            int count = 0;
            while (rows.hasNext()) {
                Row row = rows.next();
                try {
                    Product p = new Product();
                    p.setProductId(getIntCell(row, 0));
                    p.setGender(getStringCell(row, 1));
                    p.setMasterCategory(getStringCell(row, 2));
                    p.setSubCategory(getStringCell(row, 3));
                    p.setArticleType(getStringCell(row, 4));
                    p.setBaseColour(getStringCell(row, 5));
                    p.setSeason(getStringCell(row, 6));
                    p.setYear(getIntCell(row, 7));
                    p.setUsage(getStringCell(row, 8));
                    p.setProductDisplayName(getStringCell(row, 9));

                    if (p.getProductId() != null) {
                        products.add(p);
                        count++;

                        // Batch save every 1000
                        if (products.size() >= 1000) {
                            productRepository.saveAll(products);
                            products.clear();
                            log.info("Loaded {} products...", count);
                        }
                    }
                } catch (Exception e) {
                    // Skip invalid rows
                }
            }

            // Save remaining
            if (!products.isEmpty()) {
                productRepository.saveAll(products);
            }
            log.info("Product dataset loaded: {} total products", count);
        }
    }

    private String getStringCell(Row row, int col) {
        Cell cell = row.getCell(col);
        if (cell == null) return null;
        if (cell.getCellType() == CellType.STRING) return cell.getStringCellValue().trim();
        if (cell.getCellType() == CellType.NUMERIC) return String.valueOf((int) cell.getNumericCellValue());
        return null;
    }

    private Integer getIntCell(Row row, int col) {
        Cell cell = row.getCell(col);
        if (cell == null) return null;
        if (cell.getCellType() == CellType.NUMERIC) return (int) cell.getNumericCellValue();
        if (cell.getCellType() == CellType.STRING) {
            try { return Integer.parseInt(cell.getStringCellValue().trim()); }
            catch (NumberFormatException e) { return null; }
        }
        return null;
    }
}
