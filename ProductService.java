package com.example1.InventoryManagementProject.service;

import java.util.List;

import com.example1.InventoryManagementProject.ProductEntity;

public interface ProductService {

	List<ProductEntity> findLowStockProducts();

	Integer getTotalStock();
	ProductEntity updateProduct(Integer productId, ProductEntity product);

	ProductEntity getProductById(Integer productId);
	void deleteProduct(Integer productId);

	ProductEntity createProduct(ProductEntity product);
	List<ProductEntity> getAllProducts();

	
}
