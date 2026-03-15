package com.example.demo.repository;

import com.example.demo.model.Product;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface ProductRepository extends JpaRepository<Product, Long> {

    // p is Alias or an Identification Variable.

    // Since we are writing JPQL (Java Persistence Query Language) rather than raw SQL,
    // we aren't just selecting rows from a table; we are selecting objects from our Java application's domain.

    // Keyset pagination relies on a consistent tie-breaker.
    // If we don't use ORDER BY p.id ASC, the database might give you ID 500, then ID 10, then ID 100.
    // When we take the "last ID" from that list to fetch the next page, your pagination will skip data or show
    // duplicates because the sequence isn't guaranteed.

    // When Spring Data JPA sees the Pageable parameter, it modifies your JPQL on the fly before sending it to the database.
    // If your Pageable is set to a size of 20, the SQL sent to the database will look like this:

    //    SELECT * FROM products
    //    WHERE category = ? AND id > ?
    //    ORDER BY id ASC
    //    LIMIT 20; -- This is added automatically!

    @Query("SELECT p FROM Product p WHERE p.category = :category AND p.id > :lastId ORDER BY p.id ASC")
    List<Product> findByCategoryWithKeyset(String category, Long lastId, Pageable pageable);

    // When you return Page<Product>, Spring Data assumes you want to build a pagination UI that looks like this:
    // "Page 1 of 500 | Total Items: 10,000".
    // To provide that "Total Items" number, Hibernate has to execute two SQL queries every time you ask for a page:
    // The Data Query: SELECT * FROM products WHERE category = ? LIMIT 20 OFFSET 0
    // The Count Query: SELECT COUNT(*) FROM products WHERE category = ?

    // The Problem: In a large table, COUNT(*) is a "blocking" operation. The database has to walk through the index and
    // count every single entry that matches the category. If you have 50 million products in "Electronics," your "fast"
    // keyset query is suddenly held hostage by a slow count.


    // When you return Slice<Product>, Spring Data assumes you are building a "Load More" or "Infinite Scroll" UI.
    // You don't need to know the total; you just need to know if there is a next page.

    // To do this, Spring uses a clever trick. If your Pageable says the page size is 20, Spring actually sends this to the database:

    // SELECT * FROM products WHERE category = ? LIMIT 21 (Notice the +1)

    // How it decides hasNext():

    //If the database returns 21 rows: Spring gives you the 20 you asked for and sets hasNext = true.

    //If the database returns 20 rows (or fewer): Spring knows you've hit the end and sets hasNext = false.
    Slice<Product> findByCategory(String category, Pageable pageable);

}
