package com.rentanything.controller;

import com.rentanything.entity.Booking;
import com.rentanything.repository.BookingRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/bookings")
@CrossOrigin(origins = "*")
public class BookingController {

    @Autowired
    private BookingRepository bookingRepository;

    // Create a new booking with strict date overlap validation and 2% platform fee markup
    @PostMapping
    public ResponseEntity<?> createBooking(@RequestBody Booking booking) {
        try {
            if (booking.getProduct() == null || booking.getProduct().getId() == null) {
                return ResponseEntity.badRequest().body("Product ID is missing");
            }
            if (booking.getUser() == null || booking.getUser().getId() == null) {
                return ResponseEntity.badRequest().body("User ID is missing");
            }
            if (booking.getStartDate() == null || booking.getEndDate() == null) {
                return ResponseEntity.badRequest().body("Start date and end date are required");
            }

            LocalDate newStart = booking.getStartDate();
            LocalDate newEnd = booking.getEndDate();

            if (newEnd.isBefore(newStart)) {
                return ResponseEntity.badRequest().body("End date cannot be earlier than start date");
            }

            // Fetch existing bookings for this product to prevent duplicate/overlapping bookings
            List<Booking> existingBookings = bookingRepository.findByProductId(booking.getProduct().getId());

            for (Booking b : existingBookings) {
                // Ignore cancelled bookings
                if ("CANCELLED".equals(b.getStatus())) {
                    continue;
                }

                LocalDate existingStart = b.getStartDate();
                LocalDate existingEnd = b.getEndDate();

                // Check overlap condition: (StartA <= EndB) and (EndA >= StartB)
                boolean isOverlap = !newStart.isAfter(existingEnd) && !newEnd.isBefore(existingStart);

                if (isOverlap) {
                    return ResponseEntity.badRequest().body("Conflict Error: This product is already booked from " + existingStart + " to " + existingEnd + ". Please choose different dates.");
                }
            }

            // Apply 2% platform charge markup to the total rental amount
            if (booking.getTotalAmount() != null) {
                double baseAmount = booking.getTotalAmount();
                double finalAmount = baseAmount + (baseAmount * 0.02); // 2% fee markup
                booking.setTotalAmount(Math.round(finalAmount * 100.0) / 100.0);
            }

            booking.setStatus("CONFIRMED");
            Booking savedBooking = bookingRepository.save(booking);
            return ResponseEntity.ok(savedBooking);

        } catch (Exception e) {
            return ResponseEntity.internalServerError().body("Booking error: " + e.getMessage());
        }
    }

    // Get all bookings for a specific user
    @GetMapping("/user/{userId}")
    public List<Booking> getBookingsByUser(@PathVariable Long userId) {
        return bookingRepository.findByUserId(userId);
    }

    // Get all incoming bookings for items owned by a specific user
    @GetMapping("/owner/{ownerId}")
    public List<Booking> getBookingsByOwner(@PathVariable Long ownerId) {
        return bookingRepository.findByProduct_Owner_Id(ownerId);
    }

    // Get all bookings for a specific product (useful for checking date ranges)
    @GetMapping("/product/{productId}")
    public List<Booking> getBookingsByProduct(@PathVariable Long productId) {
        return bookingRepository.findByProductId(productId);
    }

    // Cancel a booking supporting all possible URL patterns and HTTP methods
    @RequestMapping(value = {"/cancel/{id}", "/{id}/cancel", "/cancel", "/{id}"}, method = {RequestMethod.GET, RequestMethod.POST, RequestMethod.PUT, RequestMethod.DELETE})
    public ResponseEntity<?> cancelBooking(@PathVariable(required = false) Long id) {
        try {
            if (id == null) {
                return ResponseEntity.badRequest().body("Booking ID is missing");
            }

            Booking booking = bookingRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("Booking not found with ID: " + id));

            booking.setStatus("CANCELLED");
            Booking updatedBooking = bookingRepository.save(booking);
            return ResponseEntity.ok(updatedBooking);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body("Error cancelling booking: " + e.getMessage());
        }
    }
}