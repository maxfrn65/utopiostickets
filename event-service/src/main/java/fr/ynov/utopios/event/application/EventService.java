package fr.ynov.utopios.event.application;

import fr.ynov.utopios.event.application.exception.NotEnoughSeatsException;
import fr.ynov.utopios.event.domain.Event;
import fr.ynov.utopios.event.infrastructure.EventRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.Optional;

@Service
@AllArgsConstructor
public class EventService {

    private final EventRepository eventRepository;

    public Event createEvent(Event event) {
        // La capacité initiale définit le nombre de places disponibles
        event.setAvailableSeats(event.getCapacity());
        eventRepository.save(event);
        return event;
    }

    public Collection<Event> getEvents() {
        return eventRepository.findAll();
    }

    public Optional<Event> getEvent(String id) {
        return eventRepository.findById(id);
    }

    public void reserveSeats(String id, int seatsToReserve) {
        Optional<Event> eventOptional = eventRepository.findById(id);

        if (eventOptional.isEmpty()) {
            throw new IllegalArgumentException("Event not found");
        }

        Event event = eventOptional.get();

        if (event.getAvailableSeats() < seatsToReserve) {
            throw new NotEnoughSeatsException("Not enough seats available for this event");
        }

        event.setAvailableSeats(event.getAvailableSeats() - seatsToReserve);
        eventRepository.save(event);
    }

}