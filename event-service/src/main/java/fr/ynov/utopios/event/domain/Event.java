package fr.ynov.utopios.event.domain;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbBean;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbPartitionKey;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@DynamoDbBean
public class Event {
    private String id;
    private String name;
    private String location;
    private String date;
    private Integer capacity;
    private Integer availableSeats;
    private BigDecimal price;

    @DynamoDbPartitionKey
    public String getId() {
        return id;
    }
}
