package cl.duoc.evento_tickets.messaging.dto;

import java.math.BigDecimal;

public record TicketStatistics(
        String eventId,
        long totalTickets,
        BigDecimal totalSales) {
}
