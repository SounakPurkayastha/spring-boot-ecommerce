package com.example.demo.dto;

import com.example.demo.model.Product;

import java.math.BigDecimal;
import java.util.List;


// records are IMMUTABLE

//  List<Product> exposes Database Entities directly to the outside world.
//  Imagine you need to track how much profit you make on a product. You add wholesalePrice to your Product entity.
//  Without a DTO: The moment you save that field to the database, it is automatically serialized into JSON and sent to the customer’s browser.
//  Your competitors now know your profit margins.
//  With a DTO: You simply don't include wholesalePrice in the ProductDTO. The data stays safe in the database and the service layer, but never crosses the network.
public record ProductResponse(List<ProductDTO> products, Long nextId) {

}
