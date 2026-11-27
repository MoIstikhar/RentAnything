package com.rentanything.repository;

import com.rentanything.entity.Payment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
public interface PaymentRepository extends JpaRepository<Payment, Long> {

    // Delete all payments associated with bookings of a specific product ID
    @Modifying
    @Transactional
    @Query("DELETE FROM Payment p WHERE p.booking.id IN (SELECT b.id FROM Booking b WHERE b.product.id = :productId)")
    void deletePaymentsByProductId(@Param("productId") Long productId);
}