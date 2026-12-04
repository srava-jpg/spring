package com.example1.InventoryManagementProject.Repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.example1.InventoryManagementProject.SalesEntity;
import com.example1.InventoryManagementProject.service.BestSellingProduct;

@Repository
public interface SalesRepository extends JpaRepository<SalesEntity, Integer>{

	 // Today's Revenue
    @Query(value = """
        SELECT COALESCE(SUM(total_amount), 0)
        FROM sales
        WHERE sale_date = CURDATE()
        """, nativeQuery = true)
    Double getTodayRevenue();


    // Yesterday's Revenue
    @Query(value = """
        SELECT COALESCE(SUM(total_amount), 0)
        FROM sales
        WHERE sale_date = DATE_SUB(CURDATE(), INTERVAL 1 DAY)
        """, nativeQuery = true)
    Double getYesterdayRevenue();


    // Last 7 Days Sales
    @Query(value = """
        SELECT sale_date, SUM(total_amount)
        FROM sales
        WHERE sale_date >= DATE_SUB(CURDATE(), INTERVAL 6 DAY)
        AND sale_date <= CURDATE()
        GROUP BY sale_date
        ORDER BY sale_date
        """, nativeQuery = true)
    List<Object[]> getLastSevenDaysSales();

    @Query("SELECT s.productId AS productId, " +
    	       "s.productName AS productName, " +
    	       "SUM(s.quantitySold) AS totalQuantitySold " +
    	       "FROM SalesEntity s " +
    	       "GROUP BY s.productId, s.productName " +
    	       "ORDER BY SUM(s.quantitySold) DESC")
    	List<BestSellingProduct> findBestSellingProducts();
	

}
