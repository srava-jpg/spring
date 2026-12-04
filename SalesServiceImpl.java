package com.example1.InventoryManagementProject.service.impl;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;

import com.example1.InventoryManagementProject.ProductEntity;
import com.example1.InventoryManagementProject.SalesEntity;
import com.example1.InventoryManagementProject.Repository.ProductRepository;
import com.example1.InventoryManagementProject.Repository.SalesRepository;
import com.example1.InventoryManagementProject.service.BestSellingProduct;
import com.example1.InventoryManagementProject.service.SalesService;
import com.example1.InventoryManagementProject.service.StockService;


//Import				Purpose
//LocalDate			-	To store the date of the sale
//@Service			-	Identifies this class as a Service component
//@Transactional	-	Manages database transactions
//@Service 	-  Spring Boot identifies this class as a Service component and manages its object.

@Service
public class SalesServiceImpl implements SalesService{
	 private final SalesRepository salesRepository;

	    private final ProductRepository productRepository;
	    private final StockService stockService;

	    public SalesServiceImpl(
	            SalesRepository salesRepository,
	            ProductRepository productRepository,  StockService stockService) {

	        this.salesRepository = salesRepository;
	        this.productRepository = productRepository;
	        this.stockService = stockService;
	    }
		
// Ex: React - Customer purchases 3 earphones. Then salesController : Recieves sale details. Then salseServiceImpl - Check stock and calculates amount, updates quantity. Repository - Save changes in mysql	
		public SalesEntity createSale(SalesEntity sale) {
			
// Find product using Product ID. Here 'sale.getProductId()' get product like '10'. If it is not exist it throws error message
	        ProductEntity product = productRepository.findById(
	                sale.getProductId())
	                .orElseThrow(() ->
	                    new RuntimeException("Product not found"));

// Check quantity. sale.getQuantitySold() it checks quantity must be greater than zero
	        if (sale.getQuantitySold() <= 0) {
	            throw new RuntimeException(
	                    "Quantity sold must be greater than zero");
	        }

	        
	     
// Check available stock. Products must be > sales
	        if (product.getQuantity() < sale.getQuantitySold()) {
	            throw new RuntimeException(
	                    "Insufficient stock available");
	        }

	        // Get product details. sale.setProductName() stores the details in its object
	        sale.setProductName(product.getProductName());

	        // Get price from Product table
	        sale.setUnitPrice(product.getPrice());

	        // Calculate total amount.  {Total Amount} = Unit Price * Quantity Sold
	        
	        double total = product.getPrice()
	                * sale.getQuantitySold();

	        sale.setTotalAmount(total);

	        // Set current date
	        sale.setSaleDate(LocalDate.now());

	        // Reduce product quantity
	        product.setQuantity(
	                product.getQuantity() - sale.getQuantitySold());

	        // Update product table
	        productRepository.save(product);

	        // Save sales details
	        return salesRepository.save(sale);
	    }

	// Get All Sales
	@Override
	public List<SalesEntity> getAllSales() {
		
		return salesRepository.findAll();
	}

	// Get Sale By ID
	@Override
	public SalesEntity getSaleById(Integer saleId) {
		
		return salesRepository.findById(saleId).orElseThrow(() ->
                    new RuntimeException("Sale not found"));
	}

	 // Calculate Total Sales
	@Override
	public Double getTotalSales() {
		// TODO Auto-generated method stub
		return salesRepository.findAll().stream().mapToDouble(s -> s.getTotalAmount()).sum();
	}
	
	@Override
	public Map<String, Object> getDailyComparison() {

	    Map<String, Object> result = new HashMap<>();

	    // Today's revenue
	    Double todayRevenue =
	            salesRepository.getTodayRevenue();

	    // Yesterday's revenue
	    Double yesterdayRevenue =
	            salesRepository.getYesterdayRevenue();

	    // Handle null values
	    if (todayRevenue == null) {
	        todayRevenue = 0.0;
	    }

	    if (yesterdayRevenue == null) {
	        yesterdayRevenue = 0.0;
	    }

	    // Calculate percentage change
	    double percentageChange = 0;

	    if (yesterdayRevenue > 0) {

	        percentageChange =
	                ((todayRevenue - yesterdayRevenue)
	                / yesterdayRevenue) * 100;

	    } else if (todayRevenue > 0) {

	        percentageChange = 100;
	    }

	    // Retrieve last 7 days sales
	    List<Object[]> dailySales =
	            salesRepository.getLastSevenDaysSales();

	    List<Map<String, Object>> salesList =
	            new ArrayList<>();

	    for (Object[] row : dailySales) {

	        Map<String, Object> dailyData =
	                new HashMap<>();

	        dailyData.put("date", row[0].toString());
	        dailyData.put("revenue", row[1]);

	        salesList.add(dailyData);
	    }

	    // Prepare response
	    result.put("todayRevenue", todayRevenue);
	    result.put("yesterdayRevenue", yesterdayRevenue);
	    result.put("percentageChange", percentageChange);
	    result.put("dailySales", salesList);

	    return result;
	}

	@Override
	public List<BestSellingProduct> getBestSellingProducts() {
		return salesRepository.findBestSellingProducts();
	}
}

