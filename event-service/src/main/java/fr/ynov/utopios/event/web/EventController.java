package fr.ynov.utopios.event.web;

import fr.ynov.utopios.event.domain.Event;
import fr.ynov.utopios.event.infrastructure.EventRepository;
import lombok.Data;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/events")
public class EventController {

    private final EventRepository eventRepository;

    public EventController(EventRepository eventRepository) {
        this.eventRepository = eventRepository;
    }

    @GetMapping
    public List<Event> getAllEvents() {
        return eventRepository.findAll();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Event createEvent(@RequestBody Event event) {
        if (event.getId() == null) {
            event.setId(UUID.randomUUID().toString());
        }
        // À la création, toutes les places sont disponibles
        event.setAvailableSeats(event.getCapacity());
        eventRepository.save(event);
        return event;
    }

    @GetMapping("/{id}")
    public Event getEventById(@PathVariable String id) {
        return eventRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Événement non trouvé"));
    }

    @PostMapping("/{id}/reserve")
    public ResponseEntity<Void> reserveSeats(@PathVariable String id, @RequestBody ReservationRequest request) {
        Event event = eventRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Événement non trouvé"));

        if (event.getAvailableSeats() < request.getQuantity()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Plus assez de places disponibles");
        }

        event.setAvailableSeats(event.getAvailableSeats() - request.getQuantity());
        eventRepository.save(event);

        return ResponseEntity.ok().build();
    }

    @Data
    public static class ReservationRequest {
        private Integer quantity;
    }
}
