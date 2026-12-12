package cl.duoc.evento_tickets.messaging.dto;

import java.util.List;
import java.util.Map;


//resultado o respuesta de la consulta
public record TicketQueryResponse(
        String status,
        TicketView ticket,
        List<TicketView> tickets,
        Map<String, Object> statistics,
        String downloadUrl
) {}