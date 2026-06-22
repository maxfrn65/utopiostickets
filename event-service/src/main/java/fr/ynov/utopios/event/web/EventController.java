package fr.ynov.utopios.event.web;

import fr.ynov.utopios.event.application.EventService;
import fr.ynov.utopios.event.application.exception.NotEnoughSeatsException;
import fr.ynov.utopios.event.domain.Event;
import lombok.Data;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.Collection;
import java.util.UUID;

@RestController
@RequestMapping("/api/events")
public class EventController {

    private final EventService eventService;

    public EventController(EventService eventService) {
        this.eventService = eventService;
    }

    @GetMapping
    public Collection<Event> getAllEvents() {
        return eventService.getEvents();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Event createEvent(@RequestBody Event event) {
        if (event.getId() == null) {
            event.setId(UUID.randomUUID().toString());
        }
        return eventService.createEvent(event);
    }

    @GetMapping("/{id}")
    public Event getEventById(@PathVariable String id) {
        return eventService.getEvent(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Événement non trouvé"));
    }

    @PostMapping("/{id}/seats/reserve")
    public ResponseEntity<Void> reserveSeats(@PathVariable String id, @RequestBody ReservationRequest request) {
        try {
            eventService.reserveSeats(id, request.getQuantity());
            return ResponseEntity.ok().build();
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, e.getMessage());
        } catch (NotEnoughSeatsException e) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, e.getMessage());
        }
    }

    @Data
    public static class ReservationRequest {
        private Integer quantity;
    }
}