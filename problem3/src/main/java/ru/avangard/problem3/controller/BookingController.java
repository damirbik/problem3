package ru.avangard.problem3.controller;

import ru.avangard.problem3.entity.Booking;
import ru.avangard.problem3.service.BookingConflictException;
import ru.avangard.problem3.service.BookingService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/")
public class BookingController {

    private final BookingService bookingService;

    public BookingController(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    @GetMapping("/ping")
    public ResponseEntity<Map<String, String>> ping() {
        Map<String, String> response = new HashMap<>();
        response.put("status", "ok");
        return ResponseEntity.ok(response);
    }

    @PostMapping("/book")
    public ResponseEntity<?> createBooking(
            @RequestParam Long place_id,
            @RequestParam Long user_id,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) String from,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) String to) {

        try {
            Instant fromInstant = Instant.parse(from);
            Instant toInstant = Instant.parse(to);

            Booking booking = bookingService.createBooking(user_id, place_id, fromInstant, toInstant);

            Map<String, Object> response = new HashMap<>();
            response.put("id", booking.getId());
            response.put("user_id", booking.getUserId());
            response.put("place_id", booking.getPlaceId());
            response.put("from", booking.getTimeFrom().toString());
            response.put("to", booking.getTimeTo().toString());

            return ResponseEntity.ok(response);
        } catch (BookingConflictException e) {
            return ResponseEntity.status(409).body(Map.of("error", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(400).body(Map.of("error", "Invalid request"));
        }
    }

    @GetMapping("/booklist")
    public ResponseEntity<Map<String, List<Map<String, Object>>>> getBooklist(
            @RequestParam(required = false) Long user_id,
            @RequestParam(required = false) Long place_id) {

        List<Booking> bookings;

        if (user_id != null) {
            bookings = bookingService.getBookingsByUser(user_id);
        } else if (place_id != null) {
            bookings = bookingService.getBookingsByPlace(place_id);
        } else {
            return ResponseEntity.badRequest().body(Map.of("bookings", List.of()));
        }

        List<Map<String, Object>> bookingList = bookings.stream().map(booking -> {
            Map<String, Object> bookingMap = new HashMap<>();
            bookingMap.put("id", booking.getId());
            bookingMap.put("user_id", booking.getUserId());
            bookingMap.put("place_id", booking.getPlaceId());
            bookingMap.put("from", booking.getTimeFrom().toString());
            bookingMap.put("to", booking.getTimeTo().toString());
            return bookingMap;
        }).toList();

        Map<String, List<Map<String, Object>>> response = new HashMap<>();
        response.put("bookings", bookingList);

        return ResponseEntity.ok(response);
    }
}