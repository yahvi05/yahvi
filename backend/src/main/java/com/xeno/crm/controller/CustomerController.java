package com.xeno.crm.controller;

import com.xeno.crm.model.Customer;
import com.xeno.crm.service.CustomerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/customers")
public class CustomerController {

    @Autowired
    private CustomerService customerService;

    @GetMapping
    public ResponseEntity<List<Customer>> getAllCustomers(
            @RequestParam(required = false) String gender,
            @RequestParam(required = false) String style,
            @RequestParam(required = false) String color,
            @RequestParam(required = false) String size,
            @RequestParam(required = false) String activity,
            @RequestParam(required = false) Integer minAge,
            @RequestParam(required = false) Integer maxAge) {

        if (gender != null || style != null || color != null || size != null ||
            activity != null || minAge != null || maxAge != null) {
            return ResponseEntity.ok(customerService.getCustomersByFilters(
                    gender, style, color, size, activity, minAge, maxAge));
        }
        return ResponseEntity.ok(customerService.getAllCustomers());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Customer> getCustomer(@PathVariable Integer id) {
        return customerService.getCustomerById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/count")
    public ResponseEntity<Map<String, Long>> getCount() {
        return ResponseEntity.ok(Map.of("count", customerService.getCustomerCount()));
    }

    @GetMapping("/filters")
    public ResponseEntity<Map<String, List<String>>> getFilterOptions() {
        return ResponseEntity.ok(customerService.getFilterOptions());
    }

    @PostMapping("/upload")
    public ResponseEntity<Map<String, Object>> uploadCustomers(@RequestParam("file") MultipartFile file) {
        try {
            int count = customerService.uploadCustomers(file);
            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "message", "Uploaded " + count + " customers successfully",
                    "count", count
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                    "success", false,
                    "message", "Upload failed: " + e.getMessage()
            ));
        }
    }
}
