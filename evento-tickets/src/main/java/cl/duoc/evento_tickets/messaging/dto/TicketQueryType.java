package cl.duoc.evento_tickets.messaging.dto;


//tipos de consultas o lecturas 

public enum TicketQueryType {
    FIND_ALL,
    FIND_BY_ID,
    FIND_BY_USER,
    FIND_BY_EVENT,
    STATISTICS_BY_EVENT,
    GET_PDF_URL
}
