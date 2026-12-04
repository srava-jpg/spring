package com.example1.InventoryManagementProject.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example1.InventoryManagementProject.ProductEntity;
import com.example1.InventoryManagementProject.service.ProductService;

@CrossOrigin(origins = "http://localhost:3000")
@RestController
@RequestMapping("/products")
public class ProductController{
	
	@Autowired
	ProductService  productImpl;
	 private ProductService productService;
	 
	 @GetMapping("/findLowStock")
	    public List<ProductEntity> findLowStockProducts() {
	        return productService.findLowStockProducts();
	    }

//	@RequestBody 		  – Converts the JSON data sent from React into a ProductEntity object.
//	ProductEntity product – Receives the product details.
//	productImpl.createProduct(product) – Calls the service method to save the product into MySQL.
//	return 				  – Returns the saved product details to React.
	@PostMapping("/create")
	public ProductEntity createProduct(@RequestBody ProductEntity product) {
	    return productImpl.createProduct(product);
	}
	
// @PathVariable int id  	-  Extracts the product ID from the URL.
// @RequestBody ProductEntity product		- Receives the updated JSON data like {"productName": "Laptop"} from React and java converts it into a Java object.
// productImpl.updateProduct(id, product);  By using it passes through the impl which contains business logic and passes through repository.  The Repository searches the database for the product whose ID is 1.
	@PutMapping("/update/{productId}")
	public ProductEntity updateProduct(@PathVariable Integer productId, @RequestBody ProductEntity product) {
		return productImpl.updateProduct(productId, product);
	}
	
	@GetMapping("/all")
	public List<ProductEntity> getAllProducts() {
	    return productImpl.getAllProducts();
	}
	
	@GetMapping("/retrieve/{productId}")
	public ProductEntity getProductById(@PathVariable Integer productId) {
		return productImpl.getProductById(productId);
	}
	
	@DeleteMapping("/delete/{productId}")
	public String deleteProduct(@PathVariable Integer productId) {
		 productImpl.deleteProduct(productId);
		 return "Product deleted successfully";
	}
	
	
	
	@GetMapping("/totalStock")
	 public Integer getTotalStock() {		// It finds count of total stock
		 return productImpl.getTotalStock();
	 }
}
