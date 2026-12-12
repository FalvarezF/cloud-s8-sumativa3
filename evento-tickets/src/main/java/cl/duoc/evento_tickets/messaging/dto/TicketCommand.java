package cl.duoc.evento_tickets.messaging.dto;

import java.time.Instant;
import java.util.UUID;


//es el sobre de la operacion 

public record TicketCommand(
        UUID messageId,
        UUID ticketId,
        TicketOperation operation,
        Instant occurredAt,
        TicketPayload ticket
) {}
