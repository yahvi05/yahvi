package com.xeno.crm.service;

import com.xeno.crm.model.Customer;
import com.xeno.crm.repository.CustomerRepository;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.util.*;

@Service
public class CustomerService {

    private static final Logger log = LoggerFactory.getLogger(CustomerService.class);

    @Autowired
    private CustomerRepository customerRepository;

    public List<Customer> getAllCustomers() {
        return customerRepository.findAll();
    }

    public Optional<Customer> getCustomerById(Integer id) {
        return customerRepository.findById(id);
    }

    public long getCustomerCount() {
        return customerRepository.count();
    }

    public List<Customer> getCustomersByFilters(String gender, String style, String color,
                                                 String size, String activity,
                                                 Integer minAge, Integer maxAge) {
        return customerRepository.findByFilters(gender, style, color, size, activity, minAge, maxAge);
    }

    public Map<String, List<String>> getFilterOptions() {
        Map<String, List<String>> options = new HashMap<>();
        options.put("genders", customerRepository.findDistinctGenders());
        options.put("styles", customerRepository.findDistinctStyles());
        options.put("colors", customerRepository.findDistinctColors());
        options.put("sizes", customerRepository.findDistinctSizes());
        options.put("activityLevels", customerRepository.findDistinctActivityLevels());
        return options;
    }

    public int uploadCustomers(MultipartFile file) throws Exception {
        List<Customer> customers = new ArrayList<>();

        try (InputStream is = file.getInputStream();
             Workbook workbook = new XSSFWorkbook(is)) {

            Sheet sheet = workbook.getSheetAt(0);
            Iterator<Row> rows = sheet.iterator();

            if (!rows.hasNext()) {
                throw new IllegalArgumentException("File is empty");
            }

            Row headerRow = rows.next();
            Map<String, Integer> colMap = new HashMap<>();
            for (Cell cell : headerRow) {
                if (cell.getCellType() == CellType.STRING) {
                    colMap.put(cell.getStringCellValue().trim().toLowerCase(), cell.getColumnIndex());
                }
            }

            // Validation: ensure it's a customer dataset
            if (!colMap.containsKey("userid") && !colMap.containsKey("name") && !colMap.containsKey("name ")) {
                throw new IllegalArgumentException("Invalid dataset uploaded. Please upload the customer dataset, not products/styles.");
            }

            int totalUploaded = 0;
            while (rows.hasNext()) {
                Row row = rows.next();
                try {
                    Customer c = new Customer();
                    c.setUserId(getIntCell(row, colMap.getOrDefault("userid", -1)));
                    
                    Integer nameCol = colMap.containsKey("name ") ? colMap.get("name ") : colMap.getOrDefault("name", -1);
                    c.setName(getStringCell(row, nameCol));
                    
                    c.setAge(getIntCell(row, colMap.getOrDefault("age", -1)));
                    c.setGender(getStringCell(row, colMap.getOrDefault("gender", -1)));
                    c.setPhone(getStringCell(row, colMap.getOrDefault("phone", -1)));
                    c.setHeightCm(getIntCell(row, colMap.getOrDefault("height_cm", -1)));
                    c.setWeightKg(getIntCell(row, colMap.getOrDefault("weight_kg", -1)));
                    c.setChestCm(getIntCell(row, colMap.getOrDefault("chest_cm", -1)));
                    c.setWaistCm(getIntCell(row, colMap.getOrDefault("waist_cm", -1)));
                    c.setHipCm(getIntCell(row, colMap.getOrDefault("hip_cm", -1)));
                    c.setShoulderWidthCm(getIntCell(row, colMap.getOrDefault("shoulderwidth_cm", -1)));
                    c.setArmLengthCm(getIntCell(row, colMap.getOrDefault("armlength_cm", -1)));
                    c.setLegLengthCm(getIntCell(row, colMap.getOrDefault("leglength_cm", -1)));
                    c.setActivityLevel(getStringCell(row, colMap.getOrDefault("activitylevel", -1)));
                    c.setStylePreference(getStringCell(row, colMap.getOrDefault("stylepreference", -1)));
                    c.setColorPreference(getStringCell(row, colMap.getOrDefault("colorpreference", -1)));
                    c.setRecommendedSize(getStringCell(row, colMap.getOrDefault("recommendedsize", -1)));
                    c.setRecommendedStyle(getStringCell(row, colMap.getOrDefault("recommendedstyle", -1)));

                    if (c.getUserId() != null) {
                        customers.add(c);
                        totalUploaded++;

                        if (customers.size() >= 1000) {
                            customerRepository.saveAll(customers);
                            customers.clear();
                        }
                    }
                } catch (Exception e) {
                    log.warn("Skipping row {}: {}", row.getRowNum(), e.getMessage());
                }
            }

            if (!customers.isEmpty()) {
                customerRepository.saveAll(customers);
            }
            log.info("Uploaded {} customers", totalUploaded);
            return totalUploaded;
        }
    }

    private String getStringCell(Row row, int col) {
        if (col < 0) return null;
        Cell cell = row.getCell(col);
        if (cell == null) return null;
        if (cell.getCellType() == CellType.STRING) return cell.getStringCellValue().trim();
        if (cell.getCellType() == CellType.NUMERIC) return String.valueOf((int) cell.getNumericCellValue());
        return null;
    }

    private Integer getIntCell(Row row, int col) {
        if (col < 0) return null;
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
