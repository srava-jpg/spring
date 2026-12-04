package com.example1.InventoryManagementProject.service;

import java.util.List;

import com.example1.InventoryManagementProject.ProductEntity;
import com.example1.InventoryManagementProject.StockEntity;

// The service interface defines the operations that the Stock module supports.

public interface StockService {

	// Add stock
    void stockIn(Integer productId, Integer quantity);

    // Remove stock
    void stockOut(Integer productId, Integer quantity);

    // View all stock movements
    List<StockEntity> getAllStockMovements();

    // View movements of a particular product
    List<StockEntity> getStockByProduct(Integer productId);

    // View only stock IN transactions
    List<StockEntity> getStockInMovements();

    // View only stock OUT transactions
    List<StockEntity> getStockOutMovements();

    List<ProductEntity> findLowStockProducts();
}
