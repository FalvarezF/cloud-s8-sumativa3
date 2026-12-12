package cl.duoc.evento_tickets.messaging.dto;

import java.math.BigDecimal;


// contiene datos del negocio que se van a enviar en el mensaje

public record TicketPayload(
        String userId,
        String eventId,
        String eventName,
        String holderName,
        BigDecimal price
) {}