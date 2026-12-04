package com.example1.InventoryManagementProject;

import java.time.LocalDate;
import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
@Entity
@Table(name = "sales")

//saleId: Automatically generated unique sale ID.
//productId: Identifies which product was sold.
//productName: Stores the product name at the time of sale.
//quantitySold: Number of units sold.
//unitPrice: Price of one unit.
//totalAmount: Total amount of the sale.
//saleDate: Date when the sale happened.

public class SalesEntity {

	 @Id
	    @GeneratedValue(strategy = GenerationType.IDENTITY)
	    @Column(name = "sale_id")
	    private int saleId;

	    @Column(name = "product_id", nullable = false)
	    private int productId;

	    @Column(name = "product_name", nullable = false)
	    private String productName;

	    @Column(name = "quantity_sold", nullable = false)
	    private int quantitySold;

	    @Column(name = "unit_price", nullable = false)
	    private double unitPrice;

	    @Column(name = "total_amount", nullable = false)
	    private double totalAmount;

	    @Column(name = "sale_date", nullable = false)
	    private LocalDate saleDate;

	    public SalesEntity() {
	    }

	

	
	
}
