package com.example1.InventoryManagementProject.Repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.example1.InventoryManagementProject.ProductEntity;

// Because JpaRepository already provides methods such as:
//- save() – Add or update products.
//- findAll() – Retrieve all products.
//- findById() – Find a product.
//- delete() – Delete a product.
//- deleteById() – Delete using product ID.

public interface ProductRepository extends JpaRepository<ProductEntity, Integer>{

	 List<ProductEntity> findByQuantityLessThanEqual(int minStock);	    
	    @Query("SELECT p FROM ProductEntity p WHERE p.quantity <= p.minStock")
	    List<ProductEntity> findLowStockProducts();
}
