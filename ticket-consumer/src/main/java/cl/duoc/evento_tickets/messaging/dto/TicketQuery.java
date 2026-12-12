package cl.duoc.evento_tickets.messaging.dto;

import java.util.UUID;

public record TicketQuery(
        TicketQueryType type,
        UUID ticketId,
        String userId,
        String eventId) {
}
