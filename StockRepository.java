package com.example1.InventoryManagementProject.Repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import com.example1.InventoryManagementProject.StockEntity;

// This repository will communicate with the stock_movements table.
public interface StockRepository extends JpaRepository<StockEntity, Integer>{


	 List<StockEntity> findByProduct_ProductIdOrderByMovementDateDesc(
	            Integer productId);

	    List<StockEntity> findAllByOrderByMovementDateDesc();

	    List<StockEntity> findByMovementType(String movementType);
	    
	   
}
