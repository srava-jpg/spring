package com.example1.InventoryManagementProject;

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

//Stock IN - Supplier delivers 20 laptops
//
//Product Module - Update available quantity: 50 → 70
//
//Stock Movements Table - Save IN transaction: 20 laptops
//
//Sales Module - Customer purchases 10 laptops
//
//Product Module - Update available quantity: 70 → 60
//
//Stock Movements Table - Save OUT transaction: 10 laptops 

@Entity
@Setter
@Getter
@Table(name = "stock_movements")
public class StockEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    
    @Column(name = "movement_id")
    private int movementId;

    @ManyToOne
    @JoinColumn(name = "product_id")
    private ProductEntity product;

    @Column(name = "movement_type")
    private String movementType;

    @Column(nullable = false)
    private int quantity;

    @Column(name = "movement_date")
    private LocalDateTime movementDate;
    
    private String remarks;

    public StockEntity() {
    }
}