package com.example1.InventoryManagementProject.service.impl;

import java.util.List;

import org.springframework.stereotype.Service;

import com.example1.InventoryManagementProject.ProductEntity;
import com.example1.InventoryManagementProject.StockEntity;
import com.example1.InventoryManagementProject.Repository.ProductRepository;
import com.example1.InventoryManagementProject.Repository.StockRepository;
import com.example1.InventoryManagementProject.service.StockService;

import jakarta.transaction.Transactional;

@Service
public class StockServiceImpl implements StockService{

	private final StockRepository stockRepository;
    private final ProductRepository productRepository;

    public StockServiceImpl(
            StockRepository stockRepository,
            ProductRepository productRepository) {

        this.stockRepository = stockRepository;
        this.productRepository = productRepository;
    }

    // STOCK IN
    @Override
    @Transactional
    public void stockIn(Integer productId, Integer quantity) {

        if (quantity == null || quantity <= 0) {
            throw new RuntimeException(
                    "Quantity must be greater than zero");
        }

        ProductEntity product = productRepository.findById(productId)
                .orElseThrow(() ->
                    new RuntimeException("Product not found"));

        // Increase product quantity
        product.setQuantity(product.getQuantity() + quantity);

        productRepository.save(product);

        // Create stock movement record
        StockEntity stock = new StockEntity();

        stock.setProduct(product);
        stock.setMovementType("IN");
        stock.setQuantity(quantity);
        stock.setRemarks("Stock received");

        stockRepository.save(stock);
    }

    // STOCK OUT
    @Override
    @Transactional
    public void stockOut(Integer productId, Integer quantity) {

        if (quantity == null || quantity <= 0) {
            throw new RuntimeException(
                    "Quantity must be greater than zero");
        }

        ProductEntity product = productRepository.findById(productId)
                .orElseThrow(() ->
                    new RuntimeException("Product not found"));

        // Check available stock
        if (product.getQuantity() < quantity) {
            throw new RuntimeException(
                    "Insufficient stock available");
        }

        // Decrease product quantity
        product.setQuantity(product.getQuantity() - quantity);

        productRepository.save(product);

        // Create stock movement record
        StockEntity stock = new StockEntity();

        stock.setProduct(product);
        stock.setMovementType("OUT");
        stock.setQuantity(quantity);
        stock.setRemarks("Stock removed");

        stockRepository.save(stock);
    }

    // GET ALL MOVEMENTS
    @Override
    public List<StockEntity> getAllStockMovements() {
        return stockRepository.findAllByOrderByMovementDateDesc();
    }

    // GET MOVEMENTS BY PRODUCT
    @Override
    public List<StockEntity> getStockByProduct(Integer productId) {

        return stockRepository
                .findByProduct_ProductIdOrderByMovementDateDesc(productId);
    }

    // GET STOCK IN
    @Override
    public List<StockEntity> getStockInMovements() {
        return stockRepository.findByMovementType("IN");
    }

    // GET STOCK OUT
    @Override
    public List<StockEntity> getStockOutMovements() {
        return stockRepository.findByMovementType("OUT");
    }
    
    @Override
    public List<ProductEntity> findLowStockProducts() {
        return productRepository.findLowStockProducts();
    }
    


}
