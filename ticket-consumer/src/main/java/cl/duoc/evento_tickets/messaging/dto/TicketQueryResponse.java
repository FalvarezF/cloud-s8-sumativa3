package cl.duoc.evento_tickets.messaging.dto;

import java.util.List;

public record TicketQueryResponse(
        String status,
        TicketView ticket,
        List<TicketView> tickets,
        TicketStatistics statistics,
        String downloadUrl) {
}
