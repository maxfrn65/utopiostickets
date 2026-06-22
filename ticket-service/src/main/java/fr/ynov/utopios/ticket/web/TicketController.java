package fr.ynov.utopios.ticket.web;

import fr.ynov.utopios.ticket.domain.TicketInfo;
import fr.ynov.utopios.ticket.infrastructure.TicketService;
import lombok.Data;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/tickets")
public class TicketController {

    private final TicketService ticketService;

    public TicketController(TicketService ticketService) {
        this.ticketService = ticketService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TicketResponse generateTicket(@RequestBody TicketInfo ticketInfo) {
        String url = ticketService.generateAndUploadTicket(ticketInfo);
        return new TicketResponse(url);
    }

    @Data
    public static class TicketResponse {
        private final String downloadUrl;
    }
}
