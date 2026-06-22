package fr.ynov.utopios.event.infrastructure;

import fr.ynov.utopios.event.domain.Event;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Repository;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbEnhancedClient;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbTable;
import software.amazon.awssdk.enhanced.dynamodb.TableSchema;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Repository
public class EventRepository {

    private final DynamoDbTable<Event> eventTable;

    public EventRepository(DynamoDbEnhancedClient enhancedClient, @Value("${aws.dynamodb.table-events:utopios-events}") String tableName) {
        this.eventTable = enhancedClient.table(tableName, TableSchema.fromBean(Event.class));
    }

    public void save(Event event) {
        eventTable.putItem(event);
    }

    public Optional<Event> findById(String id) {
        return Optional.ofNullable(eventTable.getItem(r -> r.key(k -> k.partitionValue(id))));
    }

    public List<Event> findAll() {
        return eventTable.scan().items().stream().collect(Collectors.toList());
    }
}
