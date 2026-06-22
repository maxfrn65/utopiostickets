package fr.ynov.utopios.ticket.web;

import fr.ynov.utopios.ticket.domain.TicketInfo;
import fr.ynov.utopios.ticket.infrastructure.TicketService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/tickets")
public class TicketController {

    private final TicketService ticketService;

    public TicketController(TicketService ticketService) {
        this.ticketService = ticketService;
    }

    @PostMapping
    public ResponseEntity<Map<String, String>> createTicket(@RequestBody TicketInfo ticketInfo) {
        String ticketUrl = ticketService.generateAndUploadTicket(ticketInfo);
        return ResponseEntity.ok(Map.of("downloadUrl", ticketUrl));
    }
}