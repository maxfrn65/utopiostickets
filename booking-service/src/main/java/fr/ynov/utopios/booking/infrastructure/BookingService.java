package fr.ynov.utopios.booking.infrastructure;

import fr.ynov.utopios.booking.domain.Booking;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class BookingService {

    private final BookingRepository bookingRepository;
    private final RestClient eventRestClient;
    private final RestClient ticketRestClient;

    public BookingService(BookingRepository bookingRepository, RestClient eventRestClient, RestClient ticketRestClient) {
        this.bookingRepository = bookingRepository;
        this.eventRestClient = eventRestClient;
        this.ticketRestClient = ticketRestClient;
    }

    public Booking createBooking(String customerName, String eventId, Integer quantity) {
        String bookingId = UUID.randomUUID().toString();

        // 1. Appeler event-service pour avoir les détails (prix, nom)
        EventResponse event = eventRestClient.get()
                .uri("/api/events/{id}", eventId)
                .retrieve()
                .onStatus(status -> status == HttpStatus.NOT_FOUND, (request, response) -> {
                    throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Événement non trouvé");
                })
                .body(EventResponse.class);

        // 2. Calculer le montant
        BigDecimal totalAmount = event.getPrice().multiply(new BigDecimal(quantity));

        // 3. Réserver les places (Appel POST /reserve)
        eventRestClient.post()
                .uri("/api/events/{id}/seats/reserve", eventId)
                .contentType(MediaType.APPLICATION_JSON)
                .body(new ReserveRequest(quantity))
                .retrieve()
                .onStatus(status -> status == HttpStatus.CONFLICT, (request, response) -> {
                    throw new ResponseStatusException(HttpStatus.CONFLICT, "Plus assez de places");
                })
                .toBodilessEntity();

        // 4. Faire générer le billet
        TicketResponse ticket = ticketRestClient.post()
                .uri("/api/tickets")
                .contentType(MediaType.APPLICATION_JSON)
                .body(TicketRequest.builder()
                        .bookingId(bookingId)
                        .customerName(customerName)
                        .eventName(event.getName())
                        .eventDate(event.getDate())
                        .eventLocation(event.getLocation())
                        .quantity(quantity)
                        .totalAmount(totalAmount)
                        .build())
                .retrieve()
                .body(TicketResponse.class);

        // 5. Persister la réservation
        Booking booking = Booking.builder()
                .id(bookingId)
                .customerName(customerName)
                .eventId(eventId)
                .eventName(event.getName())
                .quantity(quantity)
                .totalAmount(totalAmount)
                .ticketUrl(ticket.getDownloadUrl())
                .bookingDate(LocalDateTime.now().toString())
                .build();

        bookingRepository.save(booking);

        return booking;
    }

    // DTOs pour les appels inter-services
    @Data @NoArgsConstructor @AllArgsConstructor static class EventResponse {
        private String name;
        private String date;
        private String location;
        private BigDecimal price;
    }

    @Data @AllArgsConstructor static class ReserveRequest {
        private Integer quantity;
    }

    @Data @Builder @NoArgsConstructor @AllArgsConstructor static class TicketRequest {
        private String bookingId;
        private String customerName;
        private String eventName;
        private String eventDate;
        private String eventLocation;
        private Integer quantity;
        private BigDecimal totalAmount;
    }

    @Data @NoArgsConstructor @AllArgsConstructor static class TicketResponse {
        private String downloadUrl;
    }
}
