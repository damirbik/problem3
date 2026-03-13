package ru.avangard.problem3.service;

import ru.avangard.problem3.entity.Booking;
import ru.avangard.problem3.repository.BookingRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Service
public class BookingService {

    private final BookingRepository bookingRepository;

    public BookingService(BookingRepository bookingRepository) {
        this.bookingRepository = bookingRepository;
    }

    @Transactional
    public Booking createBooking(Long userId, Long placeId, Instant from, Instant to) {
        if (bookingRepository.findOverlappingBooking(placeId, from, to).isPresent()) {
            throw new BookingConflictException("Booking conflicts with existing reservation");
        }

        Booking booking = new Booking(userId, placeId, from, to);
        return bookingRepository.save(booking);
    }

    @Transactional(readOnly = true)
    public List<Booking> getBookingsByUser(Long userId) {
        return bookingRepository.findByUserIdOrderByTimeFromAscIdAsc(userId);
    }

    @Transactional(readOnly = true)
    public List<Booking> getBookingsByPlace(Long placeId) {
        return bookingRepository.findByPlaceIdOrderByTimeFromAscIdAsc(placeId);
    }
}