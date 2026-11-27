package com.rentanything.service;

import com.rentanything.entity.Booking;
import com.rentanything.entity.Product;
import com.rentanything.entity.User;
import com.rentanything.repository.BookingRepository;
import com.rentanything.repository.ProductRepository;
import com.rentanything.repository.UserRepository;
import org.springframework.stereotype.Service;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
public class BookingService {

    private final BookingRepository bookingRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;

    public BookingService(BookingRepository bookingRepository, ProductRepository productRepository, UserRepository userRepository) {
        this.bookingRepository = bookingRepository;
        this.productRepository = productRepository;
        this.userRepository = userRepository;
    }

    public Booking createBooking(Long productId, Long userId, LocalDate startDate, LocalDate endDate) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Product not found"));
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // Validate date order
        if (endDate.isBefore(startDate)) {
            throw new RuntimeException("End date cannot be earlier than start date.");
        }

        // Fetch all existing bookings for this product to check date overlaps
        List<Booking> existingBookings = bookingRepository.findByProductId(productId);

        for (Booking b : existingBookings) {
            // Ignore cancelled bookings
            if ("CANCELLED".equals(b.getStatus())) {
                continue;
            }

            LocalDate existingStart = b.getStartDate();
            LocalDate existingEnd = b.getEndDate();

            // Check overlap condition: (StartA <= EndB) and (EndA >= StartB)
            boolean isOverlap = !startDate.isAfter(existingEnd) && !endDate.isBefore(existingStart);

            if (isOverlap) {
                throw new RuntimeException("This product is already booked from " + existingStart + " to " + existingEnd + ". Please choose different dates.");
            }
        }

        long days = ChronoUnit.DAYS.between(startDate, endDate) + 1; // inclusive of start day
        if (days <= 0) days = 1;

        double baseAmount = product.getPricePerDay() * days;
        // Adding 2% platform commission
        double totalWithCommission = baseAmount * 1.02;

        Booking booking = new Booking();
        booking.setProduct(product);
        booking.setUser(user);
        booking.setStartDate(startDate);
        booking.setEndDate(endDate);
        booking.setTotalAmount(totalWithCommission);
        booking.setStatus("CONFIRMED");

        return bookingRepository.save(booking);
    }

    public List<Booking> getBookingsByUser(Long userId) {
        return bookingRepository.findByUserId(userId);
    }

    public List<Booking> getBookingsByProduct(Long productId) {
        return bookingRepository.findByProductId(productId);
    }

    public List<Booking> getAllBookings() {
        return bookingRepository.findAll();
    }

    public Booking cancelBooking(Long bookingId) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new RuntimeException("Booking not found"));
        booking.setStatus("CANCELLED");
        return bookingRepository.save(booking);
    }
}