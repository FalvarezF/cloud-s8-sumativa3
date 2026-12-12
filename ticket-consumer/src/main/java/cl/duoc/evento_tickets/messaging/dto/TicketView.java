package cl.duoc.evento_tickets.messaging.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public record TicketView(
        UUID id,
        String userId,
        String eventId,
        String eventName,
        String holderName,
        BigDecimal price,
        LocalDateTime createdAt) {
}
