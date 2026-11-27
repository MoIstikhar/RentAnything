package com.rentanything.repository;

import com.rentanything.entity.Booking;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Repository
public interface BookingRepository extends JpaRepository<Booking, Long> {

    // Fetch bookings made by a specific user
    List<Booking> findByUserId(Long userId);

    // Fetch bookings for a specific product
    List<Booking> findByProductId(Long productId);

    // Fetch incoming bookings for all products owned by a specific user
    List<Booking> findByProduct_Owner_Id(Long ownerId);

    // Delete all bookings associated with a product ID
    @Modifying
    @Transactional
    @Query("DELETE FROM Booking b WHERE b.product.id = :productId")
    void deleteByProductId(@Param("productId") Long productId);
}