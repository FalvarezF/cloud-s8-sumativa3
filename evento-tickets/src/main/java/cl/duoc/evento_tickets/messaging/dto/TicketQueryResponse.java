package cl.duoc.evento_tickets.messaging.dto;

import java.util.List;


//resultado o respuesta de la consulta
public record TicketQueryResponse(
        String status,
        TicketView ticket,
        List<TicketView> tickets,
        TicketStatistics statistics,
        String downloadUrl
) {}