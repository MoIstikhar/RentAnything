package com.rentanything.controller;

import com.rentanything.entity.Product;
import com.rentanything.repository.BookingRepository;
import com.rentanything.repository.PaymentRepository;
import com.rentanything.repository.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/products")
@CrossOrigin(origins = "*")
public class ProductController {

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private BookingRepository bookingRepository;

    @Autowired
    private PaymentRepository paymentRepository;

    // Retrieve all listed products
    @GetMapping
    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }

    // Retrieve products listed by a specific owner
    @GetMapping("/owner/{ownerId}")
    public List<Product> getProductsByOwner(@PathVariable Long ownerId) {
        return productRepository.findByOwnerId(ownerId);
    }

    // Retrieve a specific product by its ID
    @GetMapping("/{id}")
    public ResponseEntity<Product> getProductById(@PathVariable Long id) {
        return productRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // Create a new product listing with the exact base price entered by the user
    @PostMapping
    public ResponseEntity<?> createProduct(@RequestBody Product product) {
        try {
            if (product.getOwner() == null || product.getOwner().getId() == null) {
                return ResponseEntity.badRequest().body("Owner ID is missing");
            }

            // Save the exact base price directly without adding any markup fee
            Product savedProduct = productRepository.save(product);
            return ResponseEntity.ok(savedProduct);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body("Error: " + e.getMessage());
        }
    }

    // Delete a product, its payments, and associated bookings safely
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteProduct(@PathVariable Long id) {
        try {
            if (productRepository.existsById(id)) {
                // Delete linked payments first to avoid foreign key constraint violations
                paymentRepository.deletePaymentsByProductId(id);
                // Remove linked bookings next
                bookingRepository.deleteByProductId(id);
                // Finally, delete the product
                productRepository.deleteById(id);

                return ResponseEntity.ok().body("Product deleted successfully");
            }
            return ResponseEntity.notFound().build();
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body("Error deleting product: " + e.getMessage());
        }
    }
}