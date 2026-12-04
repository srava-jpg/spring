package com.example1.InventoryManagementProject.service.impl;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example1.InventoryManagementProject.ProductEntity;
import com.example1.InventoryManagementProject.Repository.ProductRepository;
import com.example1.InventoryManagementProject.service.ProductService;

@Service
public class ProductServiceImpl implements ProductService {

	@Autowired
    private ProductRepository productRepository;  // We don't want other classes to directly modify this repository reference. So we use "private"
	
	 // Create Product
	@Override
	public ProductEntity createProduct(ProductEntity product) {
		return productRepository.save(product);
	}
	
	// Get Product By ID
	@Override
    public ProductEntity getProductById(Integer productId) {

        return productRepository.findById(productId)
                .orElseThrow(() ->
                    new RuntimeException("Product not found with ID: " + productId));
    }
	
	// Update Product
	@Override
	public ProductEntity updateProduct(Integer productId, ProductEntity product) {
		ProductEntity existingProduct = getProductById(productId);
        existingProduct.setProductName(product.getProductName());
        existingProduct.setCategory(product.getCategory());
        existingProduct.setPrice(product.getPrice());
        existingProduct.setQuantity(product.getQuantity());
        existingProduct.setMinStock(product.getMinStock());

        return productRepository.save(existingProduct);
	}
	
//  Delete product
	@Override
	public void deleteProduct(Integer productId) {
	    ProductEntity product = productRepository.findById(productId)
	            .orElseThrow(() -> new RuntimeException("Product not found with ID: " + productId));

	    productRepository.delete(product);
	}
    
	

    
    
 // productRepository.findAll().stream().mapToInt(ProductEntity::getQuantity).sum();  Here we need to calaulate the total quantity of all the products. So we use "findAll()" which Retrieves all products from MySQL. And "sum()" it calculates total sum of Quantity
 // "stream()" Converts the List into a Stream. "mapToInt()" converts each ProductEntity object into an integer representing its quantity.
    @Override
    public Integer getTotalStock() {
        return productRepository.findAll().stream().mapToInt(p -> p.getQuantity()).sum();
    }

 // Get All Products
    @Override
    public List<ProductEntity> getAllProducts() {
        return productRepository.findAll();
    }

	
    @Override
    public List<ProductEntity> findLowStockProducts() {
        return productRepository.findLowStockProducts();
    }
	
}

// p -> p.getQuantity() <= p.getMinStock(). This condition tells that it checks "if a product p and check whether its quantity is less than or equal to its minimum stock"
// Ex if Quantity of product - 10 and Minimum stock -50.  i.e; product<Minimum stock. SO it is selected by using "filter()". We need to find all such products so we use "findAll()" by using Repository reference. And "toList() collects those elements into a List."

