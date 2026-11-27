package com.rentanything.repository;

import com.rentanything.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ProductRepository extends JpaRepository<Product, Long> {
    // Fetch all products listed by a specific owner
    List<Product> findByOwnerId(Long ownerId);
}