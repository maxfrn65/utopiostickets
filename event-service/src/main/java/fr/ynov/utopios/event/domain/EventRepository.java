package fr.ynov.utopios.event.domain;

import java.util.Collection;
import java.util.Optional;

public interface EventRepository {

    Event save(Event event);

    Collection<Event> findAll();

    Optional<Event> findById(String id);
}