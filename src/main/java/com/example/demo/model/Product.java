package com.example.demo.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name="products", indexes={
        @Index(name="idx_product_category_price", columnList = "category, price")
})
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Floating-point numbers (like Double in Java) use binary approximations to represent decimal fractions.
    // This leads to the infamous "vanishing cent" problem.
    //
    //  Type            How it stores 0.10+0.20                 Result
    //  ----            -----------------------                 ------
    //  DOUBLE          0.100000001 + 0.200000004               0.300000005
    //  DECIMAL         Exactly 0.10 + Exactly 0.20             0.30

    @Column(nullable = false, precision = 12, scale = 2)    // can have total 12 digits, 2 after decimal point
    BigDecimal price;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(nullable = false)
    private String category;

    @Column(name="created_at", updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();


    // @Version is the primary defense against Lost Updates in a multi-user environment

    //    How it works (The Step-by-Step)
    //    Imagine two admins, Alice and Bob, are updating the price of a "Laptop."
    //
    //    Read: Alice reads the Product record. The version is currently 1.
    //
    //    Read: Bob reads the same Product record. The version he sees is also 1.
    //
    //    Update (Alice): Alice changes the price and clicks "Save."
    //
    //    Hibernate executes: UPDATE products SET price = 999, version = 2 WHERE id = 101 AND version = 1;
    //
    //    The database finds the row (because version is 1), updates it, and the version becomes 2.
    //
    //    Update (Bob): Bob changes the price to something else and clicks "Save."
    //
    //    Hibernate executes: UPDATE products SET price = 888, version = 2 WHERE id = 101 AND version = 1;
    //
    //    The Conflict: The database looks for a row with id=101 and version=1. It finds nothing because Alice already changed the version to 2.
    //
    //    The Result: The update fails. Hibernate throws an OptimisticLockException.

    @Version
    private Long version;
}
