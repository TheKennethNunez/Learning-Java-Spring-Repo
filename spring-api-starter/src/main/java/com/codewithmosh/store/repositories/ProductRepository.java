package com.codewithmosh.store.repositories;

import com.codewithmosh.store.entities.Category;
import com.codewithmosh.store.entities.Product;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ProductRepository extends JpaRepository<Product, Long> {
    Object findProductsByCategory(Category category);

    Object findAllByCategory(Category category);

    List<Product> findAllByCategoryId(Byte categoryIdParam);
}