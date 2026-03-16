package com.example.demo.controller;


import com.example.demo.dto.ProductDTO;
import com.example.demo.dto.ProductResponse;
import com.example.demo.exception.ProductNotFoundException;
import com.example.demo.service.ProductService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;

@RestController
@RequestMapping("/api/v1/products")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;

    @GetMapping("/{category}")
    public ResponseEntity<ProductResponse> getProducts(
        @PathVariable String category,
        @RequestParam(defaultValue = "0") Long lastId,
        @RequestParam(defaultValue = "1") int size
    ) {
        return ResponseEntity.ok().body(productService.getProductsByCategory(category, lastId, size));
//        throw new ProductNotFoundException("Product not found");
    }

    @PostMapping
    public ResponseEntity<ProductDTO> createProduct(@Valid @RequestBody ProductDTO productDTO) {
        ProductDTO savedProduct = productService.saveProduct(productDTO);

        URI location = ServletUriComponentsBuilder.fromCurrentRequest()    // extracts URL to reach current method
                .path("/{id}")                                             // adds placeholder to base URL
                .buildAndExpand(savedProduct.id())                         // replace placeholder with actual value
                .toUri();

        return ResponseEntity.created(location).body(savedProduct);
    }

}
