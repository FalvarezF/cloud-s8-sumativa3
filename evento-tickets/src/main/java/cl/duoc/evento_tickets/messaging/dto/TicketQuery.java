package cl.duoc.evento_tickets.messaging.dto;

import java.util.UUID;


// contiene los datos de la consulta que se van a enviar en el mensaje

public record TicketQuery(
        TicketQueryType type,
        UUID ticketId,
        String userId,
        String eventId
) {}
