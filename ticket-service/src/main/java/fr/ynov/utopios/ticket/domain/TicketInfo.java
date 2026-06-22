package fr.ynov.utopios.ticket.domain;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class TicketInfo {
    private String bookingId;
    private String customerName;
    private String eventName;
    private String eventDate;
    private String eventLocation;
    private Integer quantity;
    private BigDecimal totalAmount;
}
