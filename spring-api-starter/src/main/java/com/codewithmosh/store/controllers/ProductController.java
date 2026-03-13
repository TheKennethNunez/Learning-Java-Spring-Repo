package com.codewithmosh.store.controllers;

import com.codewithmosh.store.dtos.CreateProductDto;
import com.codewithmosh.store.dtos.ProductDto;
import com.codewithmosh.store.entities.Category;
import com.codewithmosh.store.entities.Product;
import com.codewithmosh.store.mappers.ProductMapper;
import com.codewithmosh.store.mappers.UserMapper;
import com.codewithmosh.store.repositories.CategoryRepository;
import com.codewithmosh.store.repositories.ProductRepository;
import lombok.AllArgsConstructor;
import org.apache.coyote.Response;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.List;

@RestController
@RequestMapping("/products")
@AllArgsConstructor
public class ProductController {
    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final UserMapper userMapper;
    private final ProductMapper productMapper;

    @GetMapping("")
    public List<Product> getProducts(
            @RequestParam(name = "categoryId", required = false) Byte categoryIdParam
    ){
        List<Product> products;
        if (categoryIdParam != null){
            products = productRepository.findAllByCategoryId(categoryIdParam);
            return products;
        }
        products = productRepository.findAll();
        return products;
    }

    @RequestMapping("/{id}")
    public ResponseEntity<Product> getProduct(
            @PathVariable Long id
    ){
        Product product = productRepository.findById(id).orElse(null);
        if (product == null){
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(product);
    }

    @PostMapping("")
    public ResponseEntity<Void> createProduct(
            @RequestBody ProductDto request,
            UriComponentsBuilder uriBuilder
    ){
        Category category = categoryRepository.findById(request.getCategoryId()).orElse(null);
        if (category == null){
            return ResponseEntity.badRequest().build();
        }
        Product product = productMapper.toEntity(request);
        product.setCategory(category);
        productRepository.save(product);
        return ResponseEntity.created(uriBuilder.path("/products/{id}").buildAndExpand(product.getId()).toUri()).build();
    }

    @PutMapping("/{id}")
    public ResponseEntity<ProductDto> updateProduct(
            @PathVariable Long id,
            @RequestBody ProductDto productDto
    ){
        Product product = productRepository.findById(id).orElse(null);
        Category category = categoryRepository.findById(productDto.getCategoryId()).orElse(null);
        if (product == null || category == null){
            return ResponseEntity.notFound().build();
        }
        // Both product and category are valid
        product = productMapper.UpdateProduct(productDto, product);
        product.setCategory(category);
        productRepository.save(product);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProduct(
            @PathVariable Long id
    ){
        Product product = productRepository.findById(id).orElse(null);
        if (product == null){
            return ResponseEntity.notFound().build();
        }
        productRepository.delete(product);
        return ResponseEntity.noContent().build();
    }
}
