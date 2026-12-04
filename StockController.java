
package com.example1.InventoryManagementProject.controller;

import java.util.List;

import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example1.InventoryManagementProject.ProductEntity;
import com.example1.InventoryManagementProject.StockEntity;
import com.example1.InventoryManagementProject.service.StockService;

@RestController
@RequestMapping("/stock")
@CrossOrigin(origins = "http://localhost:3000")
public class StockController {

    private final StockService stockService;

    public StockController(StockService stockService) {
        this.stockService = stockService;
    }

    // Add stock
    @PostMapping("/in/{productId}/{quantity}")
    public String stockIn(
            @PathVariable Integer productId,
            @PathVariable Integer quantity) {

        stockService.stockIn(productId, quantity);

        return "Stock added successfully";
    }

    // Remove stock
    @PostMapping("/out/{productId}/{quantity}")
    public String stockOut(
            @PathVariable Integer productId,
            @PathVariable Integer quantity) {

        stockService.stockOut(productId, quantity);

        return "Stock removed successfully";
    }

    // Get all movements
    @GetMapping("/all")
    public List<StockEntity> getAllMovements() {
        return stockService.getAllStockMovements();
    }

    // Get movements for one product
    @GetMapping("/product/{productId}")
    public List<StockEntity> getByProduct(
            @PathVariable Integer productId) {

        return stockService.getStockByProduct(productId);
    }

    // Get stock IN history
    @GetMapping("/in")
    public List<StockEntity> getStockIn() {
        return stockService.getStockInMovements();
    }

    // Get stock OUT history
    @GetMapping("/out")
    public List<StockEntity> getStockOut() {
        return stockService.getStockOutMovements();
    }
    
    @GetMapping("/findLowStock")
    public List<ProductEntity> findLowStockProducts() {
        return stockService.findLowStockProducts();
    }
}
