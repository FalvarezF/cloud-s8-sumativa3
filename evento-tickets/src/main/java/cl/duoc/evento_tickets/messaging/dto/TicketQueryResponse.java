package cl.duoc.evento_tickets.messaging.dto;

import cl.duoc.evento_tickets.model.Ticket;

import java.util.List;
import java.util.Map;


//resultado o respuesta de la consulta
public record TicketQueryResponse(
        String status,
        Ticket ticket,
        List<Ticket> tickets,
        Map<String, Object> statistics,
        String downloadUrl
) {}