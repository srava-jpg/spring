package com.example1.InventoryManagementProject;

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
@Table(name = "products")
public class ProductEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    
    @Column(name = "product_id")
    private int productId;

    @Column(name = "product_name", nullable = false)
    private String productName;

    private String category;

    private double price;

    private int quantity;

    @Column(name = "min_stock")
    private int minStock;

   

    public ProductEntity() {
    }
}

//@Column		- Configures a database column
//@ManyToOne	- Many products can belong to one supplier
//@JoinColumn	- Specifies the foreign key column


//@Entity
//- Tells Spring Data JPA/Hibernate that this class represents a database entity.
//- Hibernate can map objects of this class to database records.
//@Table(name = "products")
//- Specifies the database table name.
//- Here, the Java class is InventoryEntity, but the database table is products.