package fr.ynov.utopios.booking.web;

import fr.ynov.utopios.booking.domain.Booking;
import fr.ynov.utopios.booking.infrastructure.BookingReportJob;
import fr.ynov.utopios.booking.infrastructure.BookingRepository;
import fr.ynov.utopios.booking.infrastructure.BookingService;
import lombok.Data;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/bookings")
public class BookingController {

    private final BookingService bookingService;
    private final BookingRepository bookingRepository;
    private final BookingReportJob bookingReportJob;

    public BookingController(BookingService bookingService, BookingRepository bookingRepository, BookingReportJob bookingReportJob) {
        this.bookingService = bookingService;
        this.bookingRepository = bookingRepository;
        this.bookingReportJob = bookingReportJob;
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

    @PostMapping("/export")
    public ResponseEntity<Void> exportBookings() {
        try {
            bookingReportJob.exportBookings();
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @Data
    public static class BookingRequest {
        private String customerName;
        private String eventId;
        private Integer quantity;
    }
}