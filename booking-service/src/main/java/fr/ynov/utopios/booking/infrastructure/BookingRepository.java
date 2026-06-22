package fr.ynov.utopios.booking.infrastructure;

import fr.ynov.utopios.booking.domain.Booking;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Repository;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbEnhancedClient;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbIndex;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbTable;
import software.amazon.awssdk.enhanced.dynamodb.TableSchema;
import software.amazon.awssdk.enhanced.dynamodb.model.QueryConditional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Repository
public class BookingRepository {

    private final DynamoDbTable<Booking> bookingTable;
    private final DynamoDbIndex<Booking> customerIndex;

    public BookingRepository(DynamoDbEnhancedClient enhancedClient, @Value("${aws.dynamodb.table-bookings:utopios-bookings}") String tableName) {
        this.bookingTable = enhancedClient.table(tableName, TableSchema.fromBean(Booking.class));
        this.customerIndex = bookingTable.index("customer-index");
    }

    public void save(Booking booking) {
        bookingTable.putItem(booking);
    }

    public Optional<Booking> findById(String id) {
        return Optional.ofNullable(bookingTable.getItem(r -> r.key(k -> k.partitionValue(id))));
    }

    public List<Booking> findByCustomerName(String customerName) {
        return customerIndex.query(QueryConditional.keyEqualTo(k -> k.partitionValue(customerName)))
                .stream()
                .flatMap(page -> page.items().stream())
                .collect(Collectors.toList());
    }

    public List<Booking> findAll() {
        return bookingTable.scan().items().stream().collect(Collectors.toList());
    }
}
