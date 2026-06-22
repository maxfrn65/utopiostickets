package fr.ynov.utopios.booking.web;

import fr.ynov.utopios.booking.domain.Booking;
import fr.ynov.utopios.booking.infrastructure.BookingRepository;
import fr.ynov.utopios.booking.infrastructure.BookingService;
import lombok.Data;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/bookings")
public class BookingController {

    private final BookingService bookingService;
    private final BookingRepository bookingRepository;

    public BookingController(BookingService bookingService, BookingRepository bookingRepository) {
        this.bookingService = bookingService;
        this.bookingRepository = bookingRepository;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Booking createBooking(@RequestBody BookingRequest request) {
        return bookingService.createBooking(request.getCustomerName(), request.getEventId(), request.getQuantity());
    }

    @GetMapping("/{id}")
    public Booking getBooking(@PathVariable String id) {
        return bookingRepository.findById(id).orElseThrow();
    }

    @GetMapping("/customer/{name}")
    public List<Booking> getBookingsByCustomer(@PathVariable String name) {
        return bookingRepository.findByCustomerName(name);
    }

    @Data
    public static class BookingRequest {
        private String customerName;
        private String eventId;
        private Integer quantity;
    }
}
