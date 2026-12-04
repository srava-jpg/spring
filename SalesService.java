package com.example1.InventoryManagementProject.service;

import java.util.List;
import java.util.Map;


import com.example1.InventoryManagementProject.SalesEntity;

//createSale() – Record a new sale.
//getAllSales() – Retrieve all sales.
//getSaleById() – Find a particular sale.
//getTotalSales() – Calculate total revenue.

public interface SalesService {

	 SalesEntity createSale(SalesEntity sale);

	    List<SalesEntity> getAllSales();

	    SalesEntity getSaleById(Integer saleId);

	    Double getTotalSales();

	        // New method for daily sales comparison
	        Map<String, Object> getDailyComparison();
	    
	        List<BestSellingProduct> getBestSellingProducts();

}
