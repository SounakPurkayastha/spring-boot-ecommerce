package com.example.demo.service;

import com.example.demo.dto.ProductDTO;
import com.example.demo.dto.ProductResponse;
import com.example.demo.model.Product;
import com.example.demo.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;


import java.util.List;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;

    public ProductResponse getProductsByCategory(String category, Long lastId, int size ) {
        Pageable limit = PageRequest.of(0,size);

        List<Product> productList = productRepository.findByCategoryWithKeyset(category, lastId, limit);

        List<ProductDTO> dtos = productList.stream().map(p -> new ProductDTO(p.getId(), p.getName(), p.getPrice(), p.getCategory())).toList(); // returns Stream without toList()

        Long nextId = productList.isEmpty() ? null : productList.get(productList.size() - 1).getId();   // p.id > :lastId (strictly greater than)

        return new ProductResponse(dtos, nextId);
    }

    public ProductDTO saveProduct(ProductDTO productDTO) {
        Product product = new Product();
        product.setPrice(productDTO.price());
        product.setName(productDTO.name());
        product.setCategory(productDTO.category());

        Product savedProduct = productRepository.save(product);

        return mapToDto(savedProduct);
    }

    public ProductDTO mapToDto(Product product) {
        return new ProductDTO(product.getId(), product.getName(), product.getPrice(), product.getCategory());
    }

}
