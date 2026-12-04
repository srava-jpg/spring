package com.example1.InventoryManagementProject.service;

// React Sales Page - Displays the top five products
// Spring Boot REST API - sales/bestSellingProducts
// SalesService and SalesRepository - Groups products and calculates SUM(quantitySold)
// MySQL Sales Table - Stores the sales of table

public interface BestSellingProduct {

	Integer getProductId();

    String getProductName();

    Long getTotalQuantitySold();
}
