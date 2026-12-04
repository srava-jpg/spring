
package com.example1.InventoryManagementProject.controller;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example1.InventoryManagementProject.SalesEntity;
import com.example1.InventoryManagementProject.service.BestSellingProduct;
import com.example1.InventoryManagementProject.service.SalesService;

@CrossOrigin(origins = "http://localhost:3000")
@RestController
@RequestMapping("/sales")
public class SalesController {

	@Autowired
    	SalesService salesService;

    // Create Sale
    @PostMapping("/create")
    public SalesEntity createSale(@RequestBody SalesEntity sale) {

        return salesService.createSale(sale);
    }

    // Get All Sales
    @GetMapping("/all")
    public List<SalesEntity> getAllSales() {

        return salesService.getAllSales();
    }

    // Get Sale By ID
    @GetMapping("/{saleId}")
    public SalesEntity getSaleById(
            @PathVariable Integer saleId) {

        return salesService.getSaleById(saleId);
    }

    // Get Total Sales
    @GetMapping("/totalSales")
    public Double getTotalSales() {

        return salesService.getTotalSales();
    }
   
    // ResponseEntity - It is a predefined class provided by Spring boot
    @GetMapping("/daily-comparison")
    public Map<String, Object> getDailyComparison() {
    	return salesService.getDailyComparison();
    }
   
 // GET http://localhost:9998/sales/bestSellingProducts. After testing this url then the Spring Boot application returns JSON data like [ {"productId": 1, "productName": "Laptop",  "totalQuantitySold": 45 } ]
    @GetMapping("/bestSellingProducts")
    public List<BestSellingProduct> getBestSellingProducts() {
        return salesService.getBestSellingProducts();
    }
}
